package com.g58810.project_1.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.g58810.project_1.firebase.FirebaseManager
import com.g58810.project_1.model.UserManager
import com.g58810.project_1.model.dataBaseModel.FilenameAndUrl
import com.g58810.project_1.model.dataBaseModel.Repository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * ViewModel class responsible for managing data for the HomeScreen.
 */
class HomeViewModel : ViewModel() {

    var directoryToUrls =
        mutableMapOf<String, MutableMap<String, FilenameAndUrl>>() // MutableMap to store directory names and their corresponding filenames and URLs
    var messageIndicatorAddFavorite by mutableStateOf("") // State representing the message indicator for adding favorites
    var isAdded by mutableStateOf(false) // State representing whether an item is added to favorites
    var isLoading by mutableStateOf(true) // State representing the index of the selected item

    /**
     * Retrieves all files from Firestore.
     * Updates the [directoryToUrls] map with the retrieved data.
     * Updates user information if retrieval is successful.
     */
    fun getAllFileFromFireStore() {
        viewModelScope.launch(Dispatchers.IO) {
            isLoading = true
            FirebaseManager.getAllLesson { success ->
                isLoading = false
                if (success) {
                    directoryToUrls = FirebaseManager.directoryToUrls
                    UserManager.lastName = FirebaseManager.lastName.uppercase()
                    UserManager.firstName = FirebaseManager.firstName.lowercase()
                    UserManager.mail = FirebaseManager.mail
                }
            }
        }
    }

    /**
     * Retrieves lessons of a specific directory.
     * Updates the repository with the lessons of the specified directory.
     *
     * @param directory The name of the directory.
     */
    fun getLessonOfDirectory(directory: String) {
        Repository.getLessonOfDirectory(directory)
    }
    
}
