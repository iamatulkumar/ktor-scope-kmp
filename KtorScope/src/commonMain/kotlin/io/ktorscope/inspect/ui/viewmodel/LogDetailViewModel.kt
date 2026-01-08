package io.ktorscope.inspect.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import io.ktorscope.inspect.ui.components.LogTab
import io.ktorscope.inspect.ui.navigation.KtorScopeJson
import io.ktorscope.inspect.ui.navigation.LogDetailRoute
import io.ktorscope.model.HttpLogEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class LogDetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val route = savedStateHandle.toRoute<LogDetailRoute>()
    val log = route.logJson.let { KtorScopeJson.decodeFromString<HttpLogEntry>(it) }

    private val _state = MutableStateFlow(LogDetailState())
    val state = _state.asStateFlow()


    fun tabChanged(tab: LogTab) = _state.update { it.copy(selectedTab = tab) }
}