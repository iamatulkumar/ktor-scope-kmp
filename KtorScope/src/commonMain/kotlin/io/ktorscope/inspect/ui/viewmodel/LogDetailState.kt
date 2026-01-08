package io.ktorscope.inspect.ui.viewmodel

import io.ktorscope.inspect.ui.components.LogTab

data class LogDetailState(

    val selectedTab: LogTab = LogTab.Overview
)
