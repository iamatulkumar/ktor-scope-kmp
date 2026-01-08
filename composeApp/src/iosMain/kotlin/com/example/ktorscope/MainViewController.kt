package com.example.ktorscope

import androidx.compose.ui.window.ComposeUIViewController
import io.ktorscope.inspect.impl.GlobalKtorScope
import io.ktorscope.inspect.config.KtorScopeConfig
import io.ktorscope.inspect.config.KtorScopeConfigStrategy

fun MainViewController() = ComposeUIViewController(
    configure = {
        GlobalKtorScope.configure(
            strategy = KtorScopeConfigStrategy.Actual(
                config = KtorScopeConfig(),
                maxPersistenceEntry = 50
            )
        )
    }
) {
    App()
}