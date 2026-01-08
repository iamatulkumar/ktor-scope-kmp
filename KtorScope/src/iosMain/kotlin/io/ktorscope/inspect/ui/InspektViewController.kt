package io.ktorscope.inspect.ui

import androidx.compose.ui.window.ComposeUIViewController
import io.ktorscope.inspect.ui.navigation.KtorScopeNavGraph
import platform.Foundation.NSBundle


internal fun InspektViewController(
    onDismiss: () -> Unit = {},
) = ComposeUIViewController {
    KtorScopeNavGraph(
        onDismiss = onDismiss,
        rootAppName = getAppName()
    )
}

internal fun getAppName(): String {
    val infoDict = NSBundle.mainBundle.infoDictionary
    val displayName = infoDict?.get("CFBundleDisplayName") as? String
    val bundleName = infoDict?.get("CFBundleName") as? String
    return displayName ?: bundleName ?: ""
}