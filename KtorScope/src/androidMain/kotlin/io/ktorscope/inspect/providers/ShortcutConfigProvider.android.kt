package io.ktorscope.inspect.providers

import android.R
import android.content.Context
import android.content.Intent
import androidx.core.graphics.drawable.IconCompat
import io.ktorscope.inspect.ui.KtorScopeActivity
import io.ktorscope.inspect.applyKtorScope
import io.ktorscope.inspect.getAppName
import io.ktorscope.inspect.ui.KtorScopeFloatingButtonState
import io.ktorscope.shortcut.AppShortcutConfig

internal actual class ShortcutConfigProvider(
    private val context: Context
) {
    actual fun provideInspektShortcutConfig(): AppShortcutConfig {
        val intent = Intent(context, KtorScopeActivity::class.java)
            .applyKtorScope(context.getAppName())
        KtorScopeFloatingButtonState.triggerNotificationClick(true)
        return AppShortcutConfig(
            intent = Intent(),
            icon = IconCompat.createWithResource(
                context,
                R.drawable.ic_notification_overlay
            )
        )
    }
}