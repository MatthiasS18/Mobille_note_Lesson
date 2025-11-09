package com.g58810.project_1.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Manages user preferences related to the application settings, including the selected language.
 */
object PreferencesManager {

    var language by mutableStateOf(Language.ENGLISH) // Default language set to English

}