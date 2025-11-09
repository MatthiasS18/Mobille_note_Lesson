package com.g58810.project_1.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.g58810.project_1.firebase.FirebaseManager
import com.g58810.project_1.model.Language
import com.g58810.project_1.model.PreferencesManager

/**
 * ViewModel for the About Screen. Manages user session and language settings.
 */
class AboutScreenViewModel : ViewModel() {
    var isSignOutValid by mutableStateOf(false) // Boolean state to track whether sign out was successful
    val languages by mutableStateOf(Language.entries) // List of available languages from an enum, loaded as a mutable state
    var expanded by mutableStateOf(false) // State to manage the visibility of the dropdown menu in the UI
    var selectedLanguage by mutableStateOf(PreferencesManager.language) // Currently selected language, stored and retrieved from preferences


    /**
     * Initiates the sign-out process using Firebase authentication.
     *
     * Updates the isSignOutValid state upon successful sign-out. If the sign-out
     * process fails, it retains the initial state, assuming Firebase Manager handles the error.
     */
    suspend fun signOut() {
        FirebaseManager.signOut(
            onSuccess = {
                isSignOutValid = true
            },
        )
    }
}