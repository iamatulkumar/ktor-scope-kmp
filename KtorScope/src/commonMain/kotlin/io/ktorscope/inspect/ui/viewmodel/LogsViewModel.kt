package io.ktorscope.inspect.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.ktorscope.inspect.impl.GlobalKtorScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class LogsViewModel : ViewModel() {
    private val ktorScope = GlobalKtorScope.sharedInstance
    val logs = ktorScope.observeEntries().stateIn(
        scope = viewModelScope,
        initialValue = listOf(),
        started = SharingStarted.WhileSubscribed(5_000)
    )

    fun clearAll() {
        viewModelScope.launch {
            ktorScope.clearAll()
        }
    }
}