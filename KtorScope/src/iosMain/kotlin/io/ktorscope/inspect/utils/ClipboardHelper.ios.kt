package io.ktorscope.inspect.utils

import platform.UIKit.UIPasteboard
import androidx.compose.runtime.Composable

@Composable
actual fun getCopyCallbackComposable(): CopyCallback? {
    return { text ->
        val pasteboard = UIPasteboard.generalPasteboard
        pasteboard.setString(text)
    }
}
