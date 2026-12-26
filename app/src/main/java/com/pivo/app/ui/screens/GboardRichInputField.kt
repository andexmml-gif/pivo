package com.pivo.app.ui.screens

import android.content.ClipDescription
import android.net.Uri
import android.os.Build
import android.text.Editable
import android.text.TextWatcher
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.appcompat.widget.AppCompatEditText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.ViewCompat
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat

@Composable
fun GboardRichInputField(
    value: String,
    onValueChange: (String) -> Unit,
    textColor: Color,
    hint: String = "Message...",
    onMediaCommit: (Uri, mimeType: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val mimeTypes = remember {
        arrayOf("image/gif", "image/webp", "image/png", "image/jpeg", "image/*")
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val editText = AppCompatEditText(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                background = null
                this.hint = hint
                setHintTextColor(android.graphics.Color.parseColor("#9CA3AF"))
                setTextColor(textColor.toArgb())
                textSize = 14.5f
                maxLines = 4
                setPadding(0, 8, 0, 8)
                addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                        val current = s?.toString().orEmpty()
                        if (tag != "SYNC") onValueChange(current)
                    }
                    override fun afterTextChanged(s: Editable?) = Unit
                })
            }

            ViewCompat.setOnReceiveContentListener(editText, mimeTypes) { _, payload ->
                val clip = payload.clip
                val itemCount = clip.itemCount
                var handled = false
                for (i in 0 until itemCount) {
                    val uri = clip.getItemAt(i).uri ?: continue
                    val mime = (0 until clip.description.mimeTypeCount)
                        .mapNotNull { idx -> clip.description.getMimeType(idx) }
                        .firstOrNull { m -> mimeTypes.any { ClipDescription.compareMimeTypes(m, it) } }
                        ?: "image/*"
                    onMediaCommit(uri, mime)
                    handled = true
                }
                if (handled) null else payload
            }

            editText
        },
        update = { editText ->
            editText.setTextColor(textColor.toArgb())
            val current = editText.text?.toString().orEmpty()
            if (current != value) {
                editText.tag = "SYNC"
                editText.setText(value)
                editText.setSelection(value.length.coerceAtMost(editText.text?.length ?: 0))
                editText.tag = null
            }
        }
    )
}
