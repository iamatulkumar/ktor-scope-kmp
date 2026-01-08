package io.ktorscope.inspect.ui

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf

/**
 * State holder for KtorScope Floating Button visibility and bottom sheet.
 * This object can be accessed from shortcut handlers and notification handlers to control the FAB.
 */
object KtorScopeFloatingButtonState {
    var isVisible: MutableState<Boolean> = mutableStateOf(true)
    var shouldOpenBottomSheet: Boolean = false
    
    /**
     * Callback to be called when a notification is clicked.
     * The boolean parameter indicates whether the FAB should be visible (true) or hidden (false).
     */
    var onNotificationClicked: ((Boolean) -> Unit)? = null
    
    /**
     * Trigger notification click event.
     * Updates the FAB visibility state and invokes the callback if set.
     * @param showFab true to show the FAB, false to hide it
     */
    fun triggerNotificationClick(showFab: Boolean) {
        isVisible.value = showFab
        onNotificationClicked?.invoke(showFab)
    }
}
