package io.ktorscope.inspect.utils

import android.content.ClipData
import android.content.ClipboardManager as AndroidClipboardManager
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable

@Composable
actual fun getCopyCallbackComposable(): CopyCallback? {
    val context = LocalContext.current
    return { text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as AndroidClipboardManager
        val clip = ClipData.newPlainText("KtorScope", text)
        clipboard.setPrimaryClip(clip)
    }
}
