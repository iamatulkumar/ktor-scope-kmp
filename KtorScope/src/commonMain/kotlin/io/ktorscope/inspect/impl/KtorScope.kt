package io.ktorscope.inspect.impl

import io.ktorscope.model.HttpLogEntry
import kotlinx.coroutines.flow.Flow

interface KtorScope {

    suspend fun logCall(entry: HttpLogEntry)

    fun observeEntries(): Flow<List<HttpLogEntry>>

    suspend fun clearAll()
}