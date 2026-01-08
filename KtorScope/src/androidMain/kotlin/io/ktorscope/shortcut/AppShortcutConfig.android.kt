package io.ktorscope.shortcut

import android.content.Intent
import androidx.core.graphics.drawable.IconCompat

actual class AppShortcutConfig(
    val intent: Intent,
    val icon: IconCompat
)