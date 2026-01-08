package io.ktorscope.inspect.providers

import io.ktorscope.shortcut.AppShortcutConfig

internal expect class ShortcutConfigProvider {

    fun provideInspektShortcutConfig(): AppShortcutConfig
}