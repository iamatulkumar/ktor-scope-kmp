package io.ktorscope.plugin

import io.ktorscope.inspect.impl.KtorScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import io.ktorscope.model.plugin.decoder.DefaultInspektBodyDecoder
import io.ktorscope.model.plugin.decoder.InspektBodyDecoder

data class KtorScopeConfig(
    val ktorScope: KtorScope,
    val scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
    val requestBodyDecoder: InspektBodyDecoder = DefaultInspektBodyDecoder,
    val responseBodyDecoder: InspektBodyDecoder = DefaultInspektBodyDecoder
)
