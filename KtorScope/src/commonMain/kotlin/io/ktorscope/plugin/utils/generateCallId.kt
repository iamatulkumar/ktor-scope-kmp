package io.ktorscope.plugin.utils

import io.ktor.util.AttributeKey
import io.ktorscope.model.HttpLogEntry

internal val CallIdKey = AttributeKey<String>("KtorScopePluginCallId")
internal val CallStartMillisKey = AttributeKey<Long>("KtorScopePluginCallStart")
internal val EntryKey = AttributeKey<HttpLogEntry>("KtorScopeEntry")

internal const val NAME = "KtorScope"
internal fun generateCallId(
    time: Long,
    value: Any,
): String = "${time}-${value}"