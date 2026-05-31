package com.ido.todo.ui.theme

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    fun next(): AppThemeMode {
        return when (this) {
            SYSTEM -> LIGHT
            LIGHT -> DARK
            DARK -> SYSTEM
        }
    }
}
