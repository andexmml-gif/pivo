package com.pivo.app.data.remote

import android.content.Context
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class CloudinaryUploader(
    private val cloudName: String = "demo",
    private val uploadPreset: String = "ml_default"
) {
    suspend fun uploadMedia(
        context: Context,
        uri: Uri,
        isVideo: Boolean
    ): String = withContext(Dispatchers.IO) {
        val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
            input.readBytes()
        } ?: throw IOException("Selected file open nahi ho paayi")

        if (bytes.isEmpty()) {
            throw IOException("Selected file empty hai")
        }

        val resourceType = if (isVideo) "video" else "image"
        val endpoint = "https://api.cloudinary.com/v1_1/$cloudName/$resourceType/upload"
        val boundary = "----PivoBoundary${UUID.randomUUID()}"
        val lineEnd = "\r\n"
        val twoHyphens = "--"

        val bodyStream = ByteArrayOutputStream().apply {
            writeBytes("$twoHyphens$boundary$lineEnd")
            writeBytes("Content-Disposition: form-data; name=\"upload_preset\"$lineEnd$lineEnd")
            writeBytes("$uploadPreset$lineEnd")

            val fileName = if (isVideo) "reel_${System.currentTimeMillis()}.mp4" else "post_${System.currentTimeMillis()}.jpg"
            writeBytes("$twoHyphens$boundary$lineEnd")
            writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"$fileName\"$lineEnd")
            writeBytes("Content-Type: application/octet-stream$lineEnd$lineEnd")
            write(bytes)
            writeBytes(lineEnd)

            writeBytes("$twoHyphens$boundary$twoHyphens$lineEnd")
        }

        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 30_000
            readTimeout = 30_000
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            setRequestProperty("Content-Length", bodyStream.size().toString())
        }

        try {
            connection.outputStream.use { out ->
                out.write(bodyStream.toByteArray())
                out.flush()
            }

            val code = connection.responseCode
            val responseBody = if (code in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                val errText = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IOException("Cloudinary upload failed ($code): $errText")
            }

            val json = JSONObject(responseBody)
            val secureUrl = json.optString("secure_url")
            if (secureUrl.isBlank()) {
                throw IOException("Upload response mein media URL nahi mila")
            }
            secureUrl
        } finally {
            connection.disconnect()
        }
    }
}
