package com.g58810.project_1.model.dataBaseModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Data class representing a file with its URL and state properties.
 *
 * @property url The URL of the file.
 * @property isSelected Boolean indicating if the file is selected.
 * @property isDownloaded Boolean indicating if the file is downloaded.
 *
 * @param fileUrl The URL of the file.
 */
class FilenameAndUrl(fileUrl: String) {
    var url by mutableStateOf(fileUrl) // Represents the URL of the file
    var isSelected by mutableStateOf(false) // Indicates whether the file is selected
    var isDownloaded by mutableStateOf(false) // Indicates whether the file is downloaded
}