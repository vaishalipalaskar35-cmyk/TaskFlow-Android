package com.example.data.local

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserPreferencesState(
    val userName: String = "Lily",
    val isDarkTheme: Boolean = true
)

class UserPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(
        UserPreferencesState(
            userName = prefs.getString(KEY_USER_NAME, DEFAULT_USER_NAME)?.ifBlank { DEFAULT_USER_NAME }
                ?: DEFAULT_USER_NAME,
            isDarkTheme = prefs.getBoolean(KEY_IS_DARK_THEME, true)
        )
    )
    val state: StateFlow<UserPreferencesState> = _state.asStateFlow()

    fun setUserName(name: String) {
        val cleaned = name.trim().ifBlank { DEFAULT_USER_NAME }
        prefs.edit { putString(KEY_USER_NAME, cleaned) }
        _state.value = _state.value.copy(userName = cleaned)
    }

    fun setDarkTheme(isDark: Boolean) {
        prefs.edit { putBoolean(KEY_IS_DARK_THEME, isDark) }
        _state.value = _state.value.copy(isDarkTheme = isDark)
    }

    fun toggleDarkTheme() {
        setDarkTheme(!_state.value.isDarkTheme)
    }

    companion object {
        private const val PREFS_NAME = "taskflow_prefs"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_IS_DARK_THEME = "is_dark_theme"
        const val DEFAULT_USER_NAME = "Lily"
    }
}
