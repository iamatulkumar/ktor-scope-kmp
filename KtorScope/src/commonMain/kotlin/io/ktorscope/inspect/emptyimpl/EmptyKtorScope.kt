package io.ktorscope.inspect.emptyimpl

import io.ktorscope.inspect.impl.KtorScope
import io.ktorscope.model.HttpLogEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

object EmptyKtorScope : KtorScope {
    override suspend fun logCall(entry: HttpLogEntry) {}
    override fun observeEntries(): Flow<List<HttpLogEntry>> = flowOf()
    override suspend fun clearAll() {}
}