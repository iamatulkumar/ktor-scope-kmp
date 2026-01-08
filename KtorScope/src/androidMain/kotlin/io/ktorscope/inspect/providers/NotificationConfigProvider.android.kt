package io.ktorscope.inspect.providers

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import io.ktorscope.notification.NotificationConfig

internal actual class NotificationConfigProvider(
    private val context: Context
) {
    actual fun provideInspektNotificationConfig(): NotificationConfig {
        // Create intent to open main launcher activity with notification click flag
        val packageManager = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setPackage(context.packageName)
        }
        
        val resolveInfoList = packageManager.queryIntentActivities(mainIntent, 0)
        val intent = if (resolveInfoList.isNotEmpty()) {
            val resolveInfo = resolveInfoList[0]
            Intent().apply {
                setClassName(context.packageName, resolveInfo.activityInfo.name)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("ktorscope_notification_clicked", true) // Flag to trigger listener in MainActivity
            }
        } else {
            // Fallback: use main intent if we can't find the activity
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                setPackage(context.packageName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("ktorscope_notification_clicked", true)
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            201098,
            Intent(),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationConfig(contentPendingIntent = pendingIntent)
    }
}