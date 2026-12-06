package com.pivo.app.data.remote

import android.content.Context
import android.net.Uri
import com.pivo.app.core.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

data class UploadResult(
    val secureUrl: String,
    val publicId: String,
    val resourceType: String,
    val thumbnailUrl: String?
)

object CloudinaryUploader {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    suspend fun uploadMedia(
        context: Context,
        uri: Uri,
        folder: String
    ): Result<UploadResult> = withContext(Dispatchers.IO) {
        var tempFile: File? = null
        runCatching {
            val rawMime = context.contentResolver.getType(uri)
            val uriStr = uri.toString().lowercase()

            val (extension, mimeType) = when {
                rawMime?.contains("jpeg") == true || rawMime?.contains("jpg") == true || uriStr.endsWith(".jpg") || uriStr.endsWith(".jpeg") ->
                    "jpg" to (rawMime ?: "image/jpeg")
                rawMime?.contains("png") == true || uriStr.endsWith(".png") ->
                    "png" to (rawMime ?: "image/png")
                rawMime?.contains("mp4") == true || rawMime?.contains("video") == true || uriStr.endsWith(".mp4") ->
                    "mp4" to (rawMime ?: "video/mp4")
                rawMime?.contains("m4a") == true || rawMime?.contains("audio") == true || uriStr.endsWith(".m4a") ->
                    "m4a" to (rawMime ?: "audio/mp4")
                rawMime?.contains("webm") == true || uriStr.endsWith(".webm") ->
                    "webm" to (rawMime ?: "video/webm")
                else ->
                    "bin" to (rawMime ?: "application/octet-stream")
            }

            tempFile = File(context.cacheDir, "pivo_upload_${System.currentTimeMillis()}.$extension")
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Cannot open file stream for URI: $uri")

            inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }

            val fileToSend = tempFile!!
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("upload_preset", Constants.CLOUDINARY_PRESET)
                .addFormDataPart("folder", folder)
                .addFormDataPart(
                    "file",
                    fileToSend.name,
                    fileToSend.asRequestBody(mimeType.toMediaTypeOrNull())
                )
                .build()

            val request = Request.Builder()
                .url(Constants.CLOUDINARY_URL)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException("Cloudinary Upload Failed: ${response.code} - $responseBody")
                }

                val json = JSONObject(responseBody)
                val secureUrl = json.getString("secure_url")
                val publicId = json.optString("public_id", "")
                val resourceType = json.optString("resource_type", "image")

                val thumbnailUrl = if (resourceType == "video") {
                    generateVideoThumbnail(secureUrl)
                } else {
                    null
                }

                UploadResult(
                    secureUrl = secureUrl,
                    publicId = publicId,
                    resourceType = resourceType,
                    thumbnailUrl = thumbnailUrl
                )
            }
        }.also {
            runCatching { tempFile?.delete() }
        }
    }

    private fun generateVideoThumbnail(videoUrl: String): String? {
        if (videoUrl.isBlank() || !videoUrl.contains("/video/upload/")) return null

        val withoutQuery = videoUrl.substringBefore("?")
        val transformed = withoutQuery.replaceFirst("/video/upload/", "/video/upload/so_0/")
        val lastDotIndex = transformed.lastIndexOf('.')
        val lastSlashIndex = transformed.lastIndexOf('/')

        return if (lastDotIndex > lastSlashIndex) {
            transformed.substring(0, lastDotIndex) + ".jpg"
        } else {
            "$transformed.jpg"
        }
    }
}
