package io.ktorscope.plugin.intercept

import io.ktorscope.inspect.impl.KtorScope
import io.ktorscope.plugin.utils.CallStartMillisKey
import io.ktorscope.plugin.utils.EntryKey
import io.ktor.client.HttpClient
import io.ktor.client.call.replaceResponse
import io.ktor.client.statement.HttpReceivePipeline
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.request
import io.ktor.util.date.getTimeMillis
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readRemaining
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.io.readByteArray
import io.ktorscope.model.plugin.contentmapper.decodeReadable
import io.ktorscope.model.plugin.decoder.InspektBodyDecoder
import io.ktorscope.model.plugin.utils.extractContentType
import io.ktorscope.model.plugin.utils.toLogEntry

internal fun HttpClient.inspektReceive(
    ktorScope: KtorScope,
    scope: CoroutineScope,
    responseDecoder: InspektBodyDecoder,
) {
    receivePipeline.intercept(HttpReceivePipeline.After) { response ->
        val start = response.request.attributes.getOrNull(CallStartMillisKey) ?: getTimeMillis()
        val call = response.call
        val channel = response.bodyAsChannel()
        val bytes = channel.readRemaining().readByteArray()
        val newCall = call.replaceResponse { ByteReadChannel(bytes); }
        val now = getTimeMillis()
        val duration = now - start
        val entry = call.attributes.getOrNull(EntryKey) ?: return@intercept
        val completedEntry = response.toLogEntry(
            bytesSize = bytes.size.toLong(),
            duration = duration,
            requestedEntry = entry
        )
        val decodedBody = responseDecoder.decode(completedEntry, bytes)
            ?: bytes.decodeReadable(response.headers.extractContentType())

        val newEntry = completedEntry.copy(responseBody = decodedBody)
        scope.launch { ktorScope.logCall(newEntry) }
        proceedWith(newCall.response)
    }
}
