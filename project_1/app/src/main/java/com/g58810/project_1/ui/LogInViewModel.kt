package com.g58810.project_1.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_1.R
import com.g58810.project_1.firebase.FirebaseManager
import com.g58810.project_1.model.dataBaseModel.Repository
import kotlinx.coroutines.launch

/**
 * ViewModel for managing the state related to email functionality in the application.
 * It holds the state of email validation, text value, and error message for invalid email.
 */
class LogInViewModel : ViewModel() {
    var textValueMail by mutableStateOf("") // State representing the text value entered in the email field
    var textValuePassword by mutableStateOf("") // State representing the text value entered in the password field
    var messageIndicator by mutableStateOf("") // Represents the error message to be displayed in the UI.
    var isValidInServer by mutableStateOf(false) // Represents whether the authentication is valid on the server.
    var isLoadingAccount by mutableStateOf(false) // Represents whether the user is loading their account.

    /**
     * Validates user authentication information on the server.
     * If successful, sets [isValidInServer] to true; otherwise, sets it to false and
     * stores an error message in [messageIndicator].
     *
     * @param context The application context.
     */
    fun isValidToServer(context: Context) {
        isLoadingAccount = true
        val email = textValueMail.trim()
        val password = textValuePassword.trim()
        messageIndicator = "" // if we reclick after error

        if (email.isEmpty() || password.isEmpty()) {
            messageIndicator = context.getString(R.string.please_fill_all_the_fields)
            isLoadingAccount = false
            return
        }
        viewModelScope.launch {
            FirebaseManager.signIn(
                email,
                password,
                onSuccess = {
                    isValidInServer = true
                    Repository.initDataBase(context)
                    messageIndicator = context.getString(R.string.login_successful)
                },
                onError = { error ->
                    isValidInServer = false
                    isLoadingAccount = false
                    messageIndicator = error
                })
        }
    }
}






