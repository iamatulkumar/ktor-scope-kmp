package io.ktorscope.plugin.intercept

import io.ktorscope.plugin.KtorScopeConfig
import io.ktorscope.plugin.utils.CallIdKey
import io.ktorscope.plugin.utils.CallStartMillisKey
import io.ktorscope.plugin.utils.EntryKey
import io.ktorscope.plugin.utils.generateCallId
import io.ktorscope.model.plugin.utils.toLogEntry
import io.ktor.client.plugins.api.ClientPluginBuilder
import io.ktor.http.content.OutgoingContent
import io.ktor.util.date.getTimeMillis
import kotlinx.coroutines.launch
import io.ktorscope.model.plugin.contentmapper.decodeReadable
import io.ktorscope.model.plugin.utils.extractContentType


internal fun ClientPluginBuilder<KtorScopeConfig>.onInspektRequest() {
    val inspekt = pluginConfig.ktorScope
    val scope = pluginConfig.scope
    val requestDecoder = pluginConfig.requestBodyDecoder
    onRequest { request, _ ->
        val time = getTimeMillis()
        val callId = generateCallId(time = time, value = request.hashCode())
        val entry = request.toLogEntry(callId = callId, millis = time)
        val rawBytes = request.body.extractRawContent()
        val decodedBody: String = requestDecoder
            .decode(entry, rawBytes)
            ?: rawBytes.decodeReadable(request.headers.extractContentType())
        val newEntry = entry.copy(requestBody = decodedBody)
        request.attributes.put(CallIdKey, callId)
        request.attributes.put(CallStartMillisKey, time)
        request.attributes.put(EntryKey, newEntry)
        scope.launch { inspekt.logCall(newEntry) }
    }
}

internal fun Any?.extractRawContent() = when (this) {
    null -> byteArrayOf()
    is String -> encodeToByteArray()
    is ByteArray -> this
    is OutgoingContent.ByteArrayContent -> this.bytes()
    is OutgoingContent.ReadChannelContent ->
        "<streaming body>".encodeToByteArray()

    else -> this.toString().encodeToByteArray()
}