package com.pivo.app

import android.content.Context
import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object CloudinaryHelper {

    private var isInitialized = false

    fun init(context: Context) {
        if (!isInitialized) {
            val config = mapOf(
                "cloud_name" to "ucynvovvt",
                "secure" to true
            )
            MediaManager.init(context.applicationContext, config)
            isInitialized = true
        }
    }

    fun uploadMediaAndSaveToFirebase(
        context: Context,
        fileUri: Uri,
        caption: String,
        isVideo: Boolean = true,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        init(context)

        val resourceType = if (isVideo) "video" else "image"

        MediaManager.get().upload(fileUri)
            .unsigned("pivo_preset")
            .option("resource_type", resourceType)
            .callback(object : UploadCallback {
                override fun onStart(requestId: String) {}

                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}

                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    val mediaUrl = resultData["secure_url"]?.toString() ?: ""
                    if (mediaUrl.isNotEmpty()) {
                        savePostToFirestore(mediaUrl, caption, resourceType, onSuccess, onError)
                    } else {
                        onError("URL नहीं मिला")
                    }
                }

                override fun onError(requestId: String, error: ErrorInfo) {
                    onError(error.description ?: "अपलोड फेल हो गया")
                }

                override fun onReschedule(requestId: String, error: ErrorInfo) {}
            })
            .dispatch()
    }

    private fun savePostToFirestore(
        mediaUrl: String,
        caption: String,
        type: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "guest_user"
        val postData = hashMapOf(
            "userId" to uid,
            "mediaUrl" to mediaUrl,
            "caption" to caption,
            "type" to type,
            "likes" to 0,
            "timestamp" to System.currentTimeMillis()
        )

        FirebaseFirestore.getInstance()
            .collection("reels")
            .add(postData)
            .addOnSuccessListener {
                onSuccess(mediaUrl)
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Firebase सेव एरर")
            }
    }
}
