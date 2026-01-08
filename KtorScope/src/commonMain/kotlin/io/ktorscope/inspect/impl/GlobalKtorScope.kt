package io.ktorscope.inspect.impl

import io.ktorscope.inspect.config.KtorScopeConfigStrategy

internal const val KTOR_SCOPE = "ktor-scope"
internal const val SHORTCUT_TITLE = "Open Scope"
internal const val SHORTCUT_SUBTITLE = "to inspect and log your http calls"

internal const val DB_NAME = "${KTOR_SCOPE}.db"
internal fun ktorScopeNotInitializedError(): Nothing =
    error("Global Ktor Scope instance is not initialized u forgot to call configure or configureNonImpl")

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect class GlobalKtorScope {
    companion object Companion {
        val sharedInstance: KtorScope
        fun configure(strategy: KtorScopeConfigStrategy)

    }

}



