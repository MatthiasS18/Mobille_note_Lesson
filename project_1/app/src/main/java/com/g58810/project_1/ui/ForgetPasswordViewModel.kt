package com.g58810.project_1.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_1.R
import com.g58810.project_1.firebase.FirebaseManager
import kotlinx.coroutines.launch

/**
 * ViewModel class responsible for managing the forget password functionality.
 * It handles user input validation, communicates with the server for password reset requests,
 * and manages the UI state for displaying loading indicators and error messages.
 */
class ForgetPasswordViewModel : ViewModel() {
    var textValueMail by mutableStateOf("") // State representing the text value entered in the email field
    var messageIndicator by mutableStateOf("") // Represents the error message to be displayed in the UI.
    var isValidInServer by mutableStateOf(false) // Represents whether the authentication is valid on the server.
    var isLoadingAccount by mutableStateOf(false) // Represents whether the account reset operation is in progress


    /**
     * Validates the reset of the password and sends an email with information on the server.
     * If successful, sets [isValidInServer] to true; otherwise, sets it to false and
     * stores an error message in [messageIndicator].
     */
    fun resetPassword(context: Context) {
        isLoadingAccount = true
        val email = textValueMail.trim()
        messageIndicator = "" // if we reclick after error


        if (email.isEmpty()) {
            messageIndicator = context.getString(R.string.please_fill_the_field)
            isLoadingAccount = false
            return
        }
        viewModelScope.launch {
            FirebaseManager.resetPassword(
                email,
                onSuccess = {
                    isValidInServer = true
                    isLoadingAccount = false
                    messageIndicator = context.getString(R.string.reset_request_sent_successfully)
                },
                onError = { error ->
                    isValidInServer = false
                    isLoadingAccount = false
                    messageIndicator = error
                })
        }
    }
}