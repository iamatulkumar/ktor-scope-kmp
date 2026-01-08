package io.ktorscope.notification

import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService

class AndroidInspektNotificationManager(
    private val context: Context
) : KtorScopeNotificationManager {
    companion object {
        const val CHANNEL_ID = "KtorScope"
    }


    private val notificationManager by lazy { requireNotNull(context.getSystemService<NotificationManager>()); }
    override fun showLocalNotification(
        title: String,
        body: String,
        id: Int,
        config: NotificationConfig
    ) {

        val builder = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
        val notification = builder
            .setContentTitle(title)
            .setContentText(body)
            .setChannelId(CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_overlay)
            .setContentIntent(config.contentPendingIntent)
            .build()
        notificationManager.notify(id, notification)
    }

    fun initChannel() {
        if (Build.VERSION.SDK_INT >= 33) {
            runCatching {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_ID,
                    NotificationManager.IMPORTANCE_DEFAULT
                )
                notificationManager.createNotificationChannel(channel)
            }
        }

    }
}