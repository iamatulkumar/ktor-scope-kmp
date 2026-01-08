package io.ktorscope.inspect.providers

import io.ktorscope.inspect.impl.KTOR_SCOPE
import io.ktorscope.notification.NotificationConfig

internal actual class NotificationConfigProvider {
    actual fun provideInspektNotificationConfig(): NotificationConfig {
        return NotificationConfig(
            userInfo = mapOf(KTOR_SCOPE to true)
        )
    }
}