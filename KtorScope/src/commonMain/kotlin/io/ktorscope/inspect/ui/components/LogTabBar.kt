package io.ktorscope.inspect.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch


enum class LogTab {
    Overview,
    Request,
    Response
}

@Composable
internal fun LogTabBar(
    modifier: Modifier = Modifier,
    selected: LogTab,
    onClick: (LogTab) -> Unit,
    tabContent: @Composable (LogTab) -> Unit,
) {
    val tabs = LogTab.entries
    val selectedIndex = tabs.indexOf(selected)
    val pagerState = rememberPagerState(pageCount = { tabs.size }, initialPage = selectedIndex.coerceAtLeast(0))
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        TabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            tabs.forEachIndexed { index, tab ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                        onClick(tab)
                    },
                    text = {
                        Text(
                            tab.name,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                )
            }
        }
        
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val currentTab = tabs[page]
            coroutineScope.launch {
                if (pagerState.currentPage == page) {
                    onClick(currentTab)
                }
            }
            tabContent(currentTab)
        }
    }
}