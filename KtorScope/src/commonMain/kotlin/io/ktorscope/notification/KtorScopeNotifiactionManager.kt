package io.ktorscope.notification


interface KtorScopeNotificationManager {
    fun showLocalNotification(
        title: String,
        body: String,
        id: Int,
        config: NotificationConfig
    )

}
