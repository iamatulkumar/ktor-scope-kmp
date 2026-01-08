package io.ktorscope.inspect.providers

import io.ktorscope.notification.NotificationConfig

internal expect class NotificationConfigProvider {

    fun provideInspektNotificationConfig(): NotificationConfig
}