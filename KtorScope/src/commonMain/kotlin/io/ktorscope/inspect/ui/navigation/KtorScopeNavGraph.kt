package io.ktorscope.inspect.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.ktorscope.inspect.ui.screen.KtorScopeScreen
import io.ktorscope.inspect.ui.screen.LogDetailScreen
import kotlinx.serialization.json.Json

internal val KtorScopeJson = Json {
    encodeDefaults = true
    explicitNulls = false
    ignoreUnknownKeys = true
    prettyPrint = true
    prettyPrintIndent = "  "
}

@Composable
fun KtorScopeNavGraph(
    onDismiss: () -> Unit = {},
    rootAppName: String
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
    ) {
        composable<HomeRoute> {
            KtorScopeScreen(
                onDismiss = onDismiss,
                rootAppName = rootAppName,
                onGoDetail = {
                    val logJson = KtorScopeJson.encodeToString(it)
                    navController.navigate(LogDetailRoute(logJson))
                }
            )
        }
        composable<LogDetailRoute> {
            LogDetailScreen(
                savedStateHandle = it.savedStateHandle,
                onDismiss = navController::popBackStack
            )
        }
    }
}