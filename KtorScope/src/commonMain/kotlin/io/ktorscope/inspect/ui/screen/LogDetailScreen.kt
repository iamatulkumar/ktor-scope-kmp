package io.ktorscope.inspect.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.ktorscope.inspect.ui.components.LogBodyBox
import io.ktorscope.inspect.ui.components.LogOverviewBox
import io.ktorscope.inspect.ui.components.LogTab
import io.ktorscope.inspect.ui.components.LogTabBar
import io.ktorscope.inspect.ui.viewmodel.LogDetailViewModel
import io.ktorscope.inspect.utils.generateCurlCommand
import io.ktorscope.inspect.utils.getCopyCallbackComposable


@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LogDetailScreen(
    onDismiss: () -> Unit,
    savedStateHandle: SavedStateHandle,
    viewmodel: LogDetailViewModel = viewModel { LogDetailViewModel(savedStateHandle) }
) {
    val log = viewmodel.log
    val state by viewmodel.state.collectAsStateWithLifecycle()
    val copyCallback = getCopyCallbackComposable()
    
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.AutoMirrored.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                title = {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(
                            "${log.method} ${log.endPoint ?: log.url}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        log.statusCode?.let { code ->
                            Text(
                                "Status: $code",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val curlCommand = log.generateCurlCommand()
                            copyCallback?.invoke(curlCommand)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Copy cURL command",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
            )
        }
    ) { paddingValues ->
        LogTabBar(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            selected = state.selectedTab,
            onClick = viewmodel::tabChanged,
        ) { tab ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                when (tab) {
                    LogTab.Overview -> LogOverviewBox(log = log)
                    LogTab.Request,
                    LogTab.Response -> LogBodyBox(tab = tab, log = log, onCopy = copyCallback)
                }
            }
        }
    }
}