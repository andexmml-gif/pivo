package com.pivo.app.data.remote

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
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
    private var simpleCache: SimpleCache? = null
    private var cacheDataSourceFactory: CacheDataSource.Factory? = null
    private var fastImageLoader: ImageLoader? = null
    private val prefetchScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val prefetchedUrls = HashSet<String>()

    // 1. Cloudinary URL ko 65% chhota aur super-fast banane ke liye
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

    // 2. 250MB ExoPlayer Disk Cache Singleton
    @Synchronized
    fun getCacheDataSourceFactory(context: Context): CacheDataSource.Factory {
        cacheDataSourceFactory?.let { return it }

        val appCtx = context.applicationContext
        val cacheDir = File(appCtx.cacheDir, "pivo_video_cache")
        val evictor = LeastRecentlyUsedCacheEvictor(250L * 1024L * 1024L) // 250 MB
        val dbProvider = StandaloneDatabaseProvider(appCtx)

        val cache = simpleCache ?: SimpleCache(cacheDir, evictor, dbProvider).also {
            simpleCache = it
        }

        val httpFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(8_000)
            .setReadTimeoutMs(8_000)

        val factory = CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(httpFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

        cacheDataSourceFactory = factory
        return factory
    }

    // 3. Fast-Start ExoPlayer Builder (Sirf 500ms buffer hote hi video play shuru!)
    fun createFastExoPlayer(context: Context): ExoPlayer {
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                10_000, // minBufferMs
                30_000, // maxBufferMs
                450,    // bufferForPlaybackMs (0.45 sec mein instant start!)
                1_200   // bufferForPlaybackAfterRebufferMs
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val mediaSourceFactory = DefaultMediaSourceFactory(getCacheDataSourceFactory(context))

        return ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(loadControl)
            .build()
    }

    // 4. Agli Reel ya Video Story ko background mein pehle se cache karna (First 1.5 MB)
    fun prefetchVideo(context: Context, rawUrl: String) {
        val optimized = optimizeUrl(rawUrl, isVideo = true)
        if (!optimized.startsWith("http")) return
        synchronized(prefetchedUrls) {
            if (prefetchedUrls.contains(optimized)) return
            prefetchedUrls.add(optimized)
        }

        prefetchScope.launch {
            try {
                val dataSource = getCacheDataSourceFactory(context).createDataSource()
                val dataSpec = DataSpec.Builder()
                    .setUri(Uri.parse(optimized))
                    .setPosition(0L)
                    .setLength(1_500_000L) // First 1.5 MB pre-download for zero-lag start
                    .build()
                CacheWriter(dataSource, dataSpec, null, null).cache()
            } catch (_: Exception) {
            }
        }
    }

    // 5. Fast Coil ImageLoader + Image/Story Prefetcher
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
                    .maxSizeBytes(150L * 1024L * 1024L) // 150 MB image/story cache
                    .build()
            }
            .crossfade(120)
            .build()
        fastImageLoader = loader
        return loader
    }

    fun prefetchImage(context: Context, rawUrl: String) {
        val optimized = optimizeUrl(rawUrl, isVideo = false)
        if (!optimized.startsWith("http")) return
        val loader = getFastImageLoader(context)
        val req = ImageRequest.Builder(context.applicationContext)
            .data(optimized)
            .build()
        loader.enqueue(req)
    }

    fun buildMediaItem(rawUrl: String): MediaItem {
        return MediaItem.fromUri(optimizeUrl(rawUrl, isVideo = true))
    }
}
