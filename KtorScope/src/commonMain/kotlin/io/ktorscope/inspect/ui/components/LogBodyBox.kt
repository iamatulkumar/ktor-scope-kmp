package io.ktorscope.inspect.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.ktorscope.inspect.utils.CopyCallback
import io.ktorscope.model.HttpLogEntry


@Composable
internal fun ColumnScope.LogBodyBox(
    log: HttpLogEntry,
    tab: LogTab,
    onCopy: CopyCallback? = null
) {
    val headers = when (tab) {
        LogTab.Overview -> mapOf()
        LogTab.Request -> log.requestHeaders
        LogTab.Response -> log.responseHeaders
    }

    headers.forEach { (key, value) ->
        LogOverviewItem(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            leading = key,
            trailing = value,
        )
    }
    when (tab) {
        LogTab.Overview -> {}
        LogTab.Request -> RequestBodyBox(log = log, logTab = tab, onCopy = onCopy)
        LogTab.Response -> RequestBodyBox(log = log, logTab = tab, onCopy = onCopy)
    }
}

@Composable
private fun ColumnScope.RequestBodyBox(
    log: HttpLogEntry,
    logTab: LogTab,
    onCopy: CopyCallback? = null
) {

    val body = when (logTab) {
        LogTab.Overview -> null
        LogTab.Request -> log.requestBody
        LogTab.Response -> log.responseBody
    }

    if (logTab != LogTab.Overview && body?.isNotBlank() == true) {
        Spacer(modifier = Modifier.size(12.dp))
        // Copy button at the top
        TextButton(
            onClick = { onCopy?.invoke(body) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Copy",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.size(8.dp))
        // Response body with plain text
        SelectionContainer {
            Text(
                text = body,
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
