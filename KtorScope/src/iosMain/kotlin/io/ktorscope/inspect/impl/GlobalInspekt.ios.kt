package io.ktorscope.inspect.impl

import io.ktorscope.database.builder.RoomDatabaseBuilder
import io.ktorscope.database.dao.HttpLogDao
import io.ktorscope.database.database.KtorScopeDatabase
import io.ktorscope.inspect.ui.InspektViewController
import io.ktorscope.inspect.ui.InspektViewControllerPresenter
import io.ktorscope.inspect.config.KtorScopeConfigStrategy
import io.ktorscope.inspect.emptyimpl.EmptyKtorScope
import io.ktorscope.inspect.providers.NotificationConfigProvider
import io.ktorscope.inspect.providers.ShortcutConfigProvider
import io.ktorscope.inspect.ui.KtorScopeFloatingButtonState
import io.ktorscope.notification.IosNotificationManager
import io.ktorscope.shortcut.AppShortcut
import io.ktorscope.shortcut.IosShortcutManager
import platform.UIKit.UIApplicationShortcutItem
import platform.UserNotifications.UNNotification
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class GlobalKtorScope {
    actual companion object Companion {

        private var iosInstance: KtorScope? = null

        private val inspektViewController by lazy {
            InspektViewController(
                onDismiss = InspektViewControllerPresenter::dismiss,
            )
        }

        actual val sharedInstance: KtorScope
            get() = iosInstance ?: ktorScopeNotInitializedError()

        actual fun configure(
            strategy: KtorScopeConfigStrategy
        ) {
            when (strategy) {
                is KtorScopeConfigStrategy.Actual -> configureActual(strategy)
                KtorScopeConfigStrategy.NoOperation -> configureNoOperation()
            }
        }

        private fun configureActual(
            strategy: KtorScopeConfigStrategy.Actual,
        ) {
            if (iosInstance != null) return
            val dao = setupDatabase()
            val inspekt = KtorScopeImpl(
                notificationManager = IosNotificationManager(),
                dao = dao,
                notificationConfigProvider = NotificationConfigProvider(),
                strategy = strategy
            )
            setupShortcut(shortcutEnabled = strategy.shortcutEnabled)
            iosInstance = inspekt
        }

        private fun configureNoOperation() {
            iosInstance = EmptyKtorScope
        }

        private fun setupDatabase(): HttpLogDao {
            val builder = RoomDatabaseBuilder()
            val database = builder.create<KtorScopeDatabase>(DB_NAME).build()
            val dao = database.httpLodDao()
            return dao
        }

        private fun setupShortcut(
            shortcutEnabled: Boolean,
        ) {
            runCatching {
                val shortcutManager = IosShortcutManager()
                if (shortcutEnabled) {
                    val shortCutConfigProvider = ShortcutConfigProvider()
                    val shortCut = AppShortcut(
                        id = KTOR_SCOPE,
                        longName = SHORTCUT_SUBTITLE,
                        shortName = SHORTCUT_TITLE,
                        config = shortCutConfigProvider.provideInspektShortcutConfig()
                    )
                    shortcutManager.addShortcut(shortCut)
                } else {
                    shortcutManager.removeShortcutById(KTOR_SCOPE)
                }
            }

        }

        fun shortcutOpenedApp(item: UIApplicationShortcutItem) {
            if (item.type == KTOR_SCOPE) {
                // Set flag to show KtorScope screen in main app
//                openKtorScopeView()
                KtorScopeFloatingButtonState.triggerNotificationClick(true)
            }
        }


        fun notificationClicked(notification: UNNotification) {
            val data = notification.request.content.userInfo
            if (data[KTOR_SCOPE] != null) {
                // Trigger notification click event to show FAB
                KtorScopeFloatingButtonState.triggerNotificationClick(true)
            }
        }

        private fun openKtorScopeView() {
            InspektViewControllerPresenter.show(inspektViewController)
        }
    }


}