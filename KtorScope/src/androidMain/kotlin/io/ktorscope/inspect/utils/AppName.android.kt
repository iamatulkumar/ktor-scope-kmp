package io.ktorscope.inspect.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun getAppName(): String {
    val context = LocalContext.current
    val labelRes = context.applicationInfo.labelRes
    return if (labelRes != 0) {
        context.getString(labelRes)
    } else {
        context.applicationInfo.nonLocalizedLabel.toString()
    }
}
