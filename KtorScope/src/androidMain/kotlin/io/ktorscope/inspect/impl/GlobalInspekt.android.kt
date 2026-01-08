package io.ktorscope.inspect.impl

import android.content.Context import io.ktorscope.inspect.config.KtorScopeConfigStrategy
import io.ktorscope.inspect.emptyimpl.EmptyKtorScope
import io.ktorscope.inspect.providers.NotificationConfigProvider
import io.ktorscope.inspect.providers.ShortcutConfigProvider
import io.ktorscope.database.builder.RoomDatabaseBuilder
import io.ktorscope.database.database.KtorScopeDatabase
import io.ktorscope.shortcut.AppShortcut
import io.ktorscope.notification.AndroidInspektNotificationManager
import io.ktorscope.shortcut.AndroidShortcutManager

actual class GlobalKtorScope {
    actual companion object Companion {
        private var androidInstance: KtorScope? = null

        actual val sharedInstance: KtorScope
            get() = androidInstance ?: ktorScopeNotInitializedError()

        actual fun configure(
            strategy: KtorScopeConfigStrategy
        ) {
            when (strategy) {
                is KtorScopeConfigStrategy.Actual -> configureActualImpl(strategy)
                KtorScopeConfigStrategy.NoOperation -> configureNoOperation()
            }
        }

        private fun configureActualImpl(
            strategy: KtorScopeConfigStrategy.Actual,
        ) {
            if (androidInstance != null) return
            val config = strategy.config
            val context = config.context
            val notificationManager = AndroidInspektNotificationManager(context = context)
                .apply { initChannel() }
            val builder = RoomDatabaseBuilder(context)
            val database = builder.create<KtorScopeDatabase>(DB_NAME).build()
            val dao = database.httpLodDao()
            val notificationConfigProvider =
                NotificationConfigProvider(context)
            val inspekt = KtorScopeImpl(
                notificationManager = notificationManager,
                dao = dao,
                notificationConfigProvider = notificationConfigProvider,
                strategy = strategy
            )
            configureShortcut(
                context = context,
                shortcutEnabled = strategy.shortcutEnabled
            )
            androidInstance = inspekt
        }

        private fun configureShortcut(
            context: Context,
            shortcutEnabled: Boolean,
        ) {
            runCatching {
                val manager = AndroidShortcutManager(context)
                if (shortcutEnabled) {
                    val configProvider = ShortcutConfigProvider(context)
                    val config = configProvider.provideInspektShortcutConfig()
                    val shortcut = AppShortcut(
                        id = KTOR_SCOPE,
                        longName = SHORTCUT_TITLE,
                        shortName = SHORTCUT_SUBTITLE,
                        config = config
                    )
                    manager.addShortcut(shortcut)
                } else {
                    manager.removeShortcutById(KTOR_SCOPE)
                }

            }

        }

        private fun configureNoOperation() {
            androidInstance = EmptyKtorScope
        }
    }


}