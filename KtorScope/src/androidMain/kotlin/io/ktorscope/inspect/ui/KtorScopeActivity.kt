package io.ktorscope.inspect.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.ktorscope.inspect.ui.navigation.KtorScopeNavGraph

internal class KtorScopeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val intentLauncherName = intent.getStringExtra("root_launcher") ?: ""
        setContent { KtorScopeNavGraph(rootAppName = intentLauncherName) }
    }
}