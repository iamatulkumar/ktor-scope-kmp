package io.ktorscope.inspect.utils

import androidx.compose.runtime.Composable
import platform.Foundation.NSBundle

@Composable
actual fun getAppName(): String {
    val infoDict = NSBundle.mainBundle.infoDictionary
    val displayName = infoDict?.get("CFBundleDisplayName") as? String
    val bundleName = infoDict?.get("CFBundleName") as? String
    return displayName ?: bundleName ?: ""
}
