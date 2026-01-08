package io.ktorscope.plugin

import io.ktorscope.inspect.impl.GlobalKtorScope
import io.ktorscope.plugin.intercept.inspektReceive
import io.ktorscope.plugin.intercept.onInspektRequest
import io.ktorscope.plugin.utils.NAME
import io.ktor.client.plugins.api.createClientPlugin

fun KtorScopePlugin() = createClientPlugin(
    name = NAME,
    createConfiguration = {
        KtorScopeConfig(
            ktorScope = GlobalKtorScope.sharedInstance,
        )
    }
) {
    val ktorScope = pluginConfig.ktorScope
    val scope = pluginConfig.scope
    val responseDecoder = pluginConfig.responseBodyDecoder
    onInspektRequest()
    client.inspektReceive(scope = scope, ktorScope = ktorScope, responseDecoder = responseDecoder)
}



