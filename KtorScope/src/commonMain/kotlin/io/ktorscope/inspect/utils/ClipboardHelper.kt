package io.ktorscope.inspect.utils

import androidx.compose.runtime.Composable

// Callback type for copy operations - can be implemented with platform-specific clipboard code
typealias CopyCallback = (String) -> Unit

// Platform-specific composable function to get copy callback
@Composable
expect fun getCopyCallbackComposable(): CopyCallback?
