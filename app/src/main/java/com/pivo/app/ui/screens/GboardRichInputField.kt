package com.pivo.app.ui.screens

import android.content.ClipDescription
import android.net.Uri
import android.os.Build
import android.text.Editable
import android.text.TextWatcher
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.appcompat.widget.AppCompatEditText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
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
    val supportedMimes = remember {
        arrayOf("image/gif", "image/webp", "image/png", "image/jpeg", "image/*")
    }

    val editTextRef = remember { arrayOfNulls<AppCompatEditText>(1) }

    DisposableEffect(Unit) {
        onDispose {
            editTextRef[0] = null
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            object : AppCompatEditText(context) {
                override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection? {
                    val ic = super.onCreateInputConnection(outAttrs) ?: return null
                    EditorInfoCompat.setContentMimeTypes(outAttrs, supportedMimes)
                    val callback = InputConnectionCompat.OnCommitContentListener { inputContentInfo, flags, _ ->
                        val needsPermission =
                            (flags and InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION) != 0
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1 && needsPermission) {
                            runCatching { inputContentInfo.requestPermission() }
                        }
                        val desc = inputContentInfo.description
                        val matchedMime = (0 until desc.mimeTypeCount)
                            .mapNotNull { idx -> desc.getMimeType(idx) }
                            .firstOrNull { mime ->
                                supportedMimes.any { allowed -> ClipDescription.compareMimeTypes(mime, allowed) }
                            }
                        if (matchedMime != null) {
                            onMediaCommit(inputContentInfo.contentUri, matchedMime)
                            true
                        } else {
                            false
                        }
                    }
                    return InputConnectionCompat.createWrapper(this, ic, callback)
                }
            }.apply {
                editTextRef[0] = this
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
                        if (tag != "SYNCING") {
                            onValueChange(current)
                        }
                    }
                    override fun afterTextChanged(s: Editable?) = Unit
                })
            }
        },
        update = { editText ->
            if (editText.text?.toString() != value) {
                editText.tag = "SYNCING"
                editText.setText(value)
                editText.setSelection(value.length.coerceAtMost(editText.text?.length ?: 0))
                editText.tag = null
            }
        }
    )
}
