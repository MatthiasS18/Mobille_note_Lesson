package com.g58810.project_1.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Manages user information for the application, including name and email details.
 */
object UserManager {

    var lastName by mutableStateOf("") // Stores the user's last name
    var firstName by mutableStateOf("") // Stores the user's first name
    var mail by mutableStateOf("") // Stores the user's email address

}