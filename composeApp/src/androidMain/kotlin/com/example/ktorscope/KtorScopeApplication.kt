package com.example.ktorscope

import android.app.Application
import io.ktorscope.inspect.config.KtorScopeConfig
import io.ktorscope.inspect.config.KtorScopeConfigStrategy
import io.ktorscope.inspect.impl.GlobalKtorScope

class KtorScopeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        GlobalKtorScope.configure(
            strategy = KtorScopeConfigStrategy.Actual(
                config = KtorScopeConfig(this),
                maxPersistenceEntry = 1000
            )
        )
    }
}