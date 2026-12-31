package com.example.data

import android.content.Context
import com.example.data.local.OndiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSettings(
    val userName: String = "Yaqoob",
    val selectedModel: OndiModel = OndiModel.ONDI_BALANCED,
    val isDarkTheme: Boolean = false
)

class UserPrefs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "ondi_user_prefs",
        Context.MODE_PRIVATE
    )

    private val _settings = MutableStateFlow(
        UserSettings(
            userName = prefs.getString(KEY_USER_NAME, "Yaqoob").orEmpty().ifBlank { "Yaqoob" },
            selectedModel = OndiModel.fromId(
                prefs.getString(KEY_MODEL_ID, OndiModel.ONDI_BALANCED.id).orEmpty()
            ),
            isDarkTheme = prefs.getBoolean(KEY_DARK_THEME, false)
        )
    )
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    fun setUserName(name: String) {
        val clean = name.trim().ifBlank { "Yaqoob" }.take(24)
        prefs.edit().putString(KEY_USER_NAME, clean).apply()
        _settings.value = _settings.value.copy(userName = clean)
    }

    fun setSelectedModel(model: OndiModel) {
        prefs.edit().putString(KEY_MODEL_ID, model.id).apply()
        _settings.value = _settings.value.copy(selectedModel = model)
    }

    fun setDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
        _settings.value = _settings.value.copy(isDarkTheme = enabled)
    }

    companion object {
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_MODEL_ID = "selected_model_id"
        private const val KEY_DARK_THEME = "dark_theme"
    }
}
