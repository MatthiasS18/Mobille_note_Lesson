package com.g58810.project_1.ui.fromMainScreen.add

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_1.R
import com.g58810.project_1.firebase.FirebaseManager
import com.g58810.project_1.model.UserManager
import com.g58810.project_1.model.dataBaseModel.FilenameAndUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * ViewModel class for the Add screen.
 * Manages the state and business logic related to adding files and creating directories.
 */
class AddViewModel : ViewModel() {
    var directoryName by mutableStateOf("") // State representing the name of the directory
    private val listDirectory = mutableStateListOf<String>() // Represents the list of directories
    var messageIndicatorCreate by mutableStateOf("") // Represents the indicator message for creating
    var messageSuccessCreate by mutableStateOf(false) // Represents the success indicator for directory creation
    var isLoadingData by mutableStateOf(true) // Represents the loading state for data retrieval
    var directoryToUrls =
        mutableMapOf<String, MutableMap<String, FilenameAndUrl>>() // Represents the mapping of directories to their URLs
    var fileUri: Uri? by mutableStateOf(null) // Represents the URI of the selected file
    var isLoadingUpload by mutableStateOf(false) // Represents the loading state for file upload
    var isPopupVisible by mutableStateOf(false) // Represents the visibility state of the popup
    var cardSelected by mutableStateOf(null as String?) // Represents the selected directory or card
    var isCardSelected by mutableStateOf(false) // Represents the state indicating if a card is selected
    var id by mutableStateOf("") // Represents the user ID
    var mail by mutableStateOf("") // Represents the user email
    var messageIndicatorSelect by mutableStateOf("") // Represents the indicator message for selecting a file
    var isAddingSuccess by mutableStateOf(false) // Represents the success indicator for file upload
    private var fileName by mutableStateOf("") // Represents the name of the selected file

    /**
     * Creates a new directory.
     * @param directoryName The name of the directory to be created.
     */
    fun createDirectory(directoryName: String, context: Context) {
        messageIndicatorCreate = ""
        id = UserManager.lastName + " " + UserManager.firstName
        mail = UserManager.mail
        if (!listDirectory.contains(directoryName) && directoryName.isNotEmpty()) {
            FirebaseManager.createLessonInFirestorage(directoryName, id, mail) { success ->
                if (success) {
                    messageSuccessCreate = true
                    messageIndicatorCreate =
                        context.getString(R.string.the_directory_is_created_with_success)
                    listDirectory.add(directoryName)
                    getAllFileFromFireStore()
                }
            }
        } else if (directoryName.isNotEmpty()) {
            messageIndicatorCreate = context.getString(R.string.the_directory_already_exists)
            messageSuccessCreate = false
        } else {
            messageIndicatorCreate = context.getString(R.string.put_something_please)
            messageSuccessCreate = false
        }
    }


    /**
     * Retrieves all files from Firebase Firestore.
     */
    fun getAllFileFromFireStore() {
        viewModelScope.launch(Dispatchers.IO) {
            isLoadingData = true
            FirebaseManager.getAllLesson { success ->
                isLoadingData = false
                if (success) {
                    directoryToUrls = FirebaseManager.directoryToUrls
                }
            }
        }
    }

    /**
     * Updates the selected file URI.
     */
    fun updateFileUri(uri: Uri) {
        fileUri = uri
    }


    /**
     * Uploads a file to Firebase Storage.
     */
    fun uploadFileToFirebaseStorage(context: Context) {
        if (cardSelected == null && directoryName.isEmpty()) {
            isAddingSuccess = false
            messageIndicatorSelect = context.getString(R.string.please_select_an_existing_file)
            return
        }
        isAddingSuccess = false
        isLoadingUpload = true
        isPopupVisible = false
        fileUri?.let { uri ->
            (if (isCardSelected) cardSelected else directoryName)?.let {
                FirebaseManager.uploadFileToFirebaseStorage(
                    uri,
                    fileName = fileName,
                    directoryName = it,
                ) { success, errorMessage ->
                    if (success) {
                        isLoadingUpload = false
                        isAddingSuccess = true
                        isPopupVisible = false
                        messageIndicatorSelect =
                            context.getString(R.string.file_successfully_uploaded)
                    } else {
                        messageIndicatorSelect =
                            errorMessage ?: context.getString(R.string.unknown_error_during_upload)
                        isPopupVisible = true
                        isLoadingUpload = false
                        isAddingSuccess = false
                    }
                }
            }
        } ?: run {
            messageIndicatorSelect = context.getString(R.string.please_select_an_existing_file)
            isLoadingUpload = false
            isPopupVisible = true
            isAddingSuccess = false
        }
    }

    /**
     * Removes the selected file.
     */
    fun removeFileSelected() {
        fileUri = null
    }

    /**
     * Updates the name of the file selected.
     */
    fun updateFileName(name: String) {
        fileName = name
    }
}