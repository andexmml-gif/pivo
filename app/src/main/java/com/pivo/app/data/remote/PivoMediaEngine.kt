package com.pivo.app.data.remote

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheWriter
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.ImageRequest
import java.io.File
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
object PivoMediaEngine {
    @Volatile
    private var simpleCache: SimpleCache? = null
    @Volatile
    private var cacheDataSourceFactory: DataSource.Factory? = null
    @Volatile
    private var fastImageLoader: ImageLoader? = null
    private val prefetchScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val prefetchedUrls = HashSet<String>()

    fun optimizeUrl(rawUrl: String, isVideo: Boolean = false): String {
        val clean = rawUrl.trim()
        if (!clean.contains("res.cloudinary.com")) return clean
        if (clean.contains("/q_auto")) return clean

        return if (isVideo || clean.lowercase(Locale.ROOT).contains("/video/upload/")) {
            clean.replace("/video/upload/", "/video/upload/q_auto:good,f_auto,w_720/")
        } else {
            clean.replace("/image/upload/", "/image/upload/q_auto:good,f_auto,w_1080/")
        }
    }

    @Synchronized
    fun getCacheDataSourceFactory(context: Context): DataSource.Factory {
        cacheDataSourceFactory?.let { return it }

        val httpFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(8_000)
            .setReadTimeoutMs(8_000)

        return try {
            val appCtx = context.applicationContext
            val cacheDir = File(appCtx.cacheDir, "pivo_video_cache")
            if (!cacheDir.exists()) {
                cacheDir.mkdirs()
            }
            val evictor = LeastRecentlyUsedCacheEvictor(200L * 1024L * 1024L)
            val dbProvider = StandaloneDatabaseProvider(appCtx)

            val cache = simpleCache ?: SimpleCache(cacheDir, evictor, dbProvider).also {
                simpleCache = it
            }

            val factory = CacheDataSource.Factory()
                .setCache(cache)
                .setUpstreamDataSourceFactory(httpFactory)
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

            cacheDataSourceFactory = factory
            factory
        } catch (_: Throwable) {
            cacheDataSourceFactory = httpFactory
            httpFactory
        }
    }

    fun createFastExoPlayer(context: Context): ExoPlayer {
        val appCtx = context.applicationContext
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                10_000,
                30_000,
                500,
                1_500
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        return try {
            val mediaSourceFactory = DefaultMediaSourceFactory(getCacheDataSourceFactory(appCtx))
            ExoPlayer.Builder(appCtx)
                .setMediaSourceFactory(mediaSourceFactory)
                .setLoadControl(loadControl)
                .build()
        } catch (_: Throwable) {
            ExoPlayer.Builder(appCtx).build()
        }
    }

    fun prefetchVideo(context: Context, rawUrl: String) {
        val optimized = optimizeUrl(rawUrl, isVideo = true)
        if (!optimized.startsWith("http")) return
        synchronized(prefetchedUrls) {
            if (prefetchedUrls.contains(optimized)) return
            prefetchedUrls.add(optimized)
        }

        val appCtx = context.applicationContext
        prefetchScope.launch {
            try {
                val dsFactory = getCacheDataSourceFactory(appCtx)
                if (dsFactory is CacheDataSource.Factory) {
                    val dataSource = dsFactory.createDataSource()
                    val dataSpec = DataSpec.Builder()
                        .setUri(Uri.parse(optimized))
                        .setPosition(0L)
                        .setLength(1_500_000L)
                        .build()
                    CacheWriter(dataSource, dataSpec, null, null).cache()
                }
            } catch (_: Throwable) {
            }
        }
    }

    @Synchronized
    fun getFastImageLoader(context: Context): ImageLoader {
        fastImageLoader?.let { return it }
        val appCtx = context.applicationContext
        val loader = ImageLoader.Builder(appCtx)
            .memoryCache {
                MemoryCache.Builder(appCtx)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(appCtx.cacheDir, "pivo_image_cache"))
                    .maxSizeBytes(150L * 1024L * 1024L)
                    .build()
            }
            .crossfade(120)
            .build()
        fastImageLoader = loader
        return loader
    }

    fun prefetchImage(context: Context, rawUrl: String) {
        try {
            val optimized = optimizeUrl(rawUrl, isVideo = false)
            if (!optimized.startsWith("http")) return
            val loader = getFastImageLoader(context)
            val req = ImageRequest.Builder(context.applicationContext)
                .data(optimized)
                .build()
            loader.enqueue(req)
        } catch (_: Throwable) {
        }
    }

    fun buildMediaItem(rawUrl: String): MediaItem {
        return MediaItem.fromUri(optimizeUrl(rawUrl, isVideo = true))
    }
}
