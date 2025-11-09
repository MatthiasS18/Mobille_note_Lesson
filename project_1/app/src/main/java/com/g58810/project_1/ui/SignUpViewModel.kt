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
 * ViewModel for managing the state related to user sign-up functionality in the application.
 * It holds the state of user input fields, validation messages, and account creation status.
 */
class SignUpViewModel : ViewModel() {
    var lastName by mutableStateOf("") // State representing the text value entered in the lastName field
    var firstName by mutableStateOf("") // State representing the text value entered in the FirstName field
    var mail by mutableStateOf("") // State representing the text value entered in the mail field
    var textValuePassword by mutableStateOf("") // State representing the text value entered in the password field
    var textValuePasswordConfirm by mutableStateOf("") // State representing the password for confirming
    var messageIndicatorSignUp by mutableStateOf("") // Represents the indicator message to be displayed in the UI
    var isValidAccount by mutableStateOf(false) // Represents whether the account creation is valid
    var isLoadingAccount by mutableStateOf(false) // Represents whether the account creation process is ongoing

    /**
     * Validates user input and creates an account.
     * If successful, sets [isValidAccount] to true; otherwise, sets it to false and
     * stores an error message in [messageIndicatorSignUp].
     *
     * @param context Context representing the current application context.
     */
    fun createAccount(context: Context) {
        val email = mail.trim()
        val lastName = lastName.trim()
        val firstName = firstName.trim()
        val password = textValuePassword
        val confirmPassword = textValuePasswordConfirm
        isLoadingAccount = true
        messageIndicatorSignUp = ""
        if (lastName.isEmpty() || firstName.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            messageIndicatorSignUp = context.getString(R.string.please_complete_all_fields)
            isValidAccount = false
            isLoadingAccount = false
            return
        }
        if (password != confirmPassword) {
            messageIndicatorSignUp = context.getString(R.string.passwords_do_not_match)
            isValidAccount = false
            isLoadingAccount = false
            return
        }

        viewModelScope.launch {
            FirebaseManager.createAccount(
                email,
                password,
                lastName,
                firstName,
                onSuccess = {
                    isValidAccount = true
                    Repository.initDataBase(context)
                },
                onError = { error ->
                    isValidAccount = false
                    messageIndicatorSignUp = error
                    isLoadingAccount = false
                })
        }
    }
}

