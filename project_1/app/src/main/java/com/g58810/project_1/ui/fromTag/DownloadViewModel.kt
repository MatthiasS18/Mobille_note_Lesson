package com.g58810.project_1.ui.fromTag

import android.content.Context
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.g58810.project_1.firebase.FirebaseManager
import com.g58810.project_1.model.UserManager
import com.g58810.project_1.model.download.AndroidDownloader
import com.g58810.project_1.model.dataBaseModel.FilenameAndUrl
import com.g58810.project_1.model.dataBaseModel.Repository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * ViewModel responsible for managing file downloads, uploads, and local data operations related to lessons.
 */
class DownloadViewModel : ViewModel() {


    var isLoading = mutableStateOf(true) // Indicates whether the view is currently loading data
    var filesOfDirectory: MutableState<Map<String, FilenameAndUrl>> =
        mutableStateOf(mapOf()) // Holds a map of file names and their associated metadata
    var selectedIndex by mutableIntStateOf(0) // Index of the selected file in the UI list
    var isRemoveDirectory by mutableStateOf(false) // State to control the visibility of the directory removal UI
    private var directorySelected by mutableStateOf(Repository.directoryName) // Currently selected directory for operations
    var fileSelected by mutableStateOf("") // Selected file for operations like download or deletion
    var mail by mutableStateOf(UserManager.mail) // User email, fetched from UserManager, likely used for operations involving user data
    var deleteIndicator by mutableStateOf("") // Indicates the status or result of a delete operation

    /**
     * Fetches files from a directory and updates the UI state.
     */
    fun loadingFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            Repository.getLessonOfDirectory(Repository.directoryName)
            filesOfDirectory.value = Repository.filesOfDirectory
            isLoading.value = false
        }
    }

    /**
     * Adds or removes a lesson from the database based on its current state.
     * If the lesson is not selected, it adds; otherwise, it removes.
     *
     * @param lesson The lesson's name as a string.
     */
    fun addLessonInTheDataBase(lesson: String) {
        if (Repository.filesOfDirectory[lesson]?.isSelected == false) {
            viewModelScope.launch {
                if (Repository.isLessonInDatabase(lesson)) {
                    Repository.removeLessonInTheDb(lesson)
                    Repository.filesOfDirectory[lesson]?.isSelected = false
                } else {
                    Repository.insertNoteInDatabase(lesson)
                    Repository.filesOfDirectory[lesson]?.isSelected = true
                }
            }
        } else {
            viewModelScope.launch {
                if (Repository.isLessonInDatabase(lesson)) {
                    Repository.removeLessonInTheDb(lesson)
                    Repository.filesOfDirectory[lesson]?.isSelected = false
                }
            }
        }
    }

    /**
     * Initiates a download for the specified file using the given URL and updates the download status.
     *
     * @param context The context from which this operation is called, typically required for certain Android operations.
     * @param url The URL from which to download the file.
     * @param lesson The name of the lesson to be downloaded.
     */
    fun downloadFile(context: Context, url: String, lesson: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val downloader = AndroidDownloader(context)
            downloader.downloadFile(url, lesson)
            Repository.filesOfDirectory[lesson]?.isDownloaded = true
        }
    }

    /**
     * Sets up the state for a potential directory removal operation.
     */
    fun removeDirectoryForAll() {
        isRemoveDirectory = true
        deleteIndicator = ""
    }


    /**
     * Confirms the removal of a directory for all users and handles the success or failure of the operation.
     */
    fun confirmRemoveDirectoryForAll() {
        deleteIndicator = ""
        viewModelScope.launch {
            isRemoveDirectory = false
            FirebaseManager.removeFileForAllUser(mail,
                directorySelected,
                fileSelected,
                onSuccess = {
                    val updatedMap = filesOfDirectory.value.filterKeys { it != fileSelected }
                    filesOfDirectory.value = updatedMap
                },
                onError = { error ->
                    deleteIndicator = error
                })
        }
    }
}


