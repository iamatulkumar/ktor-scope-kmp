package io.ktorscope.shortcut

interface AppShortcutManager {
    fun addShortcut(shortcut: AppShortcut)
    fun removeShortcutById(id: String)
}