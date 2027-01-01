package com.pivo.app.update

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

// YAHAN APNI WEBSITE KA version.json LINK DALO
private const val PIVO_VERSION_URL = "https://YOUR-WEBSITE.com/version.json"

data class PivoUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val notes: String = "",
    val mandatory: Boolean = false
)

object PivoUpdater {
    private val client = OkHttpClient()

    fun getCurrentVersionCode(context: Context): Int {
        return try {
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode
            }
        } catch (_: Exception) {
            1
        }
    }

    suspend fun checkForUpdate(versionJsonUrl: String): PivoUpdateInfo? = withContext(Dispatchers.IO) {
        try {
            val separator = if (versionJsonUrl.contains("?")) "&" else "?"
            val req = Request.Builder()
                .url("$versionJsonUrl${separator}t=${System.currentTimeMillis()}")
                .header("Cache-Control", "no-cache")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val body = resp.body?.string().orEmpty()
                val json = JSONObject(body)
                val code = json.optInt("versionCode", 0)
                val apkUrl = json.optString("apkUrl", "").trim()
                if (code <= 0 || apkUrl.isBlank()) return@withContext null
                PivoUpdateInfo(
                    versionCode = code,
                    versionName = json.optString("versionName", ""),
                    apkUrl = apkUrl,
                    notes = json.optString("notes", ""),
                    mandatory = json.optBoolean("mandatory", false)
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    fun canInstallApks(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openUnknownSourcesSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun downloadAndInstall(
        context: Context,
        info: PivoUpdateInfo,
        onDownloadStarted: (Long) -> Unit = {}
    ) {
        val fileName = "pivo-${info.versionName.ifBlank { info.versionCode.toString() }}.apk"
        val updatesDir = File(context.getExternalFilesDir(null), "updates").apply { mkdirs() }
        val outFile = File(updatesDir, fileName)
        if (outFile.exists()) outFile.delete()

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val request = DownloadManager.Request(Uri.parse(info.apkUrl))
            .setTitle("PIVO ${info.versionName}")
            .setDescription("Downloading update...")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(context, null, "updates/$fileName")
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)

        val downloadId = dm.enqueue(request)
        onDownloadStarted(downloadId)

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L) ?: -1L
                if (id != downloadId) return
                try {
                    ctx?.unregisterReceiver(this)
                } catch (_: Exception) {
                }
                val apkFile = File(File(context.getExternalFilesDir(null), "updates"), fileName)
                if (apkFile.exists() && apkFile.length() > 0L) {
                    runCatching { installApkFile(context, apkFile) }.onFailure {
                        runCatching {
                            dm.getUriForDownloadedFile(downloadId)?.let { installApkUri(context, it) }
                        }.onFailure {
                            Toast.makeText(context, "Install nahi khul paya", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }

        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    fun installApkFile(context: Context, apkFile: File) {
        // Android 6 aur usse purane phone ka installer content:// link nahi kholta
        val apkUri: Uri = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            Uri.fromFile(apkFile)
        } else {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        }
        installApkUri(context, apkUri)
    }

    private fun installApkUri(context: Context, apkUri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

/** App ke andar update popup. MainActivity mein ek baar call karo. */
@Composable
fun PivoUpdateDialog() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var update by remember { mutableStateOf<PivoUpdateInfo?>(null) }
    var dismissedCode by remember { mutableIntStateOf(0) }
    var downloadId by remember { mutableLongStateOf(-1L) }
    var progress by remember { mutableIntStateOf(0) }

    // App khulte hi, wapas aane par, aur har 1 minute mein check
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                val latest = PivoUpdater.checkForUpdate(PIVO_VERSION_URL)
                if (latest != null) {
                    update = latest.takeIf {
                        it.versionCode > PivoUpdater.getCurrentVersionCode(appContext)
                    }
                }
                delay(60_000L)
            }
        }
    }

    // Download ka progress
    LaunchedEffect(downloadId) {
        if (downloadId < 0L) return@LaunchedEffect
        val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        while (true) {
            var status = DownloadManager.STATUS_FAILED
            dm.query(DownloadManager.Query().setFilterById(downloadId))?.use { cursor ->
                if (cursor.moveToFirst()) {
                    status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                    val done = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                    val total = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                    if (total > 0L) progress = (done * 100 / total).toInt()
                }
            }
            if (status == DownloadManager.STATUS_SUCCESSFUL) break
            if (status == DownloadManager.STATUS_FAILED) {
                Toast.makeText(appContext, "Download fail ho gaya", Toast.LENGTH_LONG).show()
                break
            }
            delay(500L)
        }
        downloadId = -1L
    }

    val info = update ?: return
    if (!info.mandatory && info.versionCode == dismissedCode) return
    val downloading = downloadId >= 0L

    AlertDialog(
        onDismissRequest = { if (!info.mandatory) dismissedCode = info.versionCode },
        title = { Text("Naya update ${info.versionName}".trim()) },
        text = {
            Text(
                if (downloading) "Download ho raha hai... $progress%"
                else info.notes.ifBlank { "PIVO ka naya version aa gaya hai." }
            )
        },
        confirmButton = {
            TextButton(
                enabled = !downloading,
                onClick = {
                    if (!PivoUpdater.canInstallApks(context)) {
                        PivoUpdater.openUnknownSourcesSettings(context)
                    } else {
                        progress = 0
                        scope.launch {
                            runCatching {
                                PivoUpdater.downloadAndInstall(appContext, info) { downloadId = it }
                            }.onFailure {
                                Toast.makeText(appContext, it.message ?: "Update fail ho gaya", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            ) { Text("Update") }
        },
        dismissButton = {
            if (!info.mandatory) {
                TextButton(onClick = { dismissedCode = info.versionCode }) { Text("Baad mein") }
            }
        }
    )
}
