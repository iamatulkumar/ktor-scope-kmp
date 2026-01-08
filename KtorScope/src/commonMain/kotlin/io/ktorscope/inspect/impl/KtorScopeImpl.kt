package io.ktorscope.inspect.impl

import io.ktorscope.database.dao.HttpLogDao
import io.ktorscope.database.entity.HttpLogEntity
import io.ktorscope.inspect.config.KtorScopeConfigStrategy
import io.ktorscope.inspect.providers.NotificationConfigProvider
import io.ktorscope.model.HttpLogEntry
import io.ktorscope.notification.KtorScopeNotificationManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class KtorScopeImpl(
    private val strategy: KtorScopeConfigStrategy.Actual,
    private val notificationManager: KtorScopeNotificationManager,
    private val dao: HttpLogDao,
    private val notificationConfigProvider: NotificationConfigProvider
) : KtorScope {
    private val mutex = Mutex()
    override suspend fun logCall(
        entry: HttpLogEntry,
    ) = supervisorScope {
        mutex.withLock {
            val jobs = buildList {
                addIf(strategy.notificationEnabled) { sendNotification(entry) }
                add(upsert(entry))
            }
            jobs.joinAll()
        }
    }

    private fun CoroutineScope.upsert(
        entry: HttpLogEntry,
    ) = launch {
        val count = dao.count()
        if (count >= strategy.maxPersistenceEntry) {
            dao.clear()
        }
        dao.upsert(HttpLogEntity(entry))
    }

    private fun CoroutineScope.sendNotification(
        entry: HttpLogEntry,
    ) = launch {
        val status = entry.statusCode?.let { "$it" } ?: ""
        notificationManager.showLocalNotification(
            title = entry.url,
            body = "Logging the call $status",
            id = entry.id.hashCode(),
            config = notificationConfigProvider.provideInspektNotificationConfig()
        )
    }

    override fun observeEntries(): Flow<List<HttpLogEntry>> {
        return dao.getAll().map { list -> list.map { it.log } }
    }

    override suspend fun clearAll() {
        dao.clear()
    }

    private inline fun <reified T> MutableList<T>.addIf(
        predicate: Boolean,
        block: () -> T
    ) {
        if (predicate) {
            add(block())
        }
    }
}