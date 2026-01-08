package io.ktorscope.inspect.config

sealed interface KtorScopeConfigStrategy {
    data object NoOperation : KtorScopeConfigStrategy
    data class Actual(
        val config: KtorScopeConfig,
        val notificationEnabled: Boolean = false,
        val shortcutEnabled: Boolean = false,
        val maxPersistenceEntry: Long = 100L
    ) : KtorScopeConfigStrategy
}