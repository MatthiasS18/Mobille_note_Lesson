package com.g58810.project_1.datastore

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * ViewModel class for managing theme and language preferences using DataStore.
 *
 * @param application The application context used to initialize the ViewModel.
 */
class DataStoreViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore =
        DataStoreManager(application) // Instance of DataStoreManager to manage preferences

    val getTheme = dataStore.getTheme()
        .asLiveData(Dispatchers.IO) // LiveData object to observe the current theme mode


    /**
     * Sets the theme mode in DataStore.
     *
     * @param isDarkMode Boolean indicating if dark mode should be enabled.
     */
    fun setTheme(isDarkMode: Boolean) {
        viewModelScope.launch {
            dataStore.setTheme(isDarkMode)
        }
    }

    val getLanguage = dataStore.getMyEnum()
        .asLiveData(Dispatchers.IO) // LiveData object to observe the current preferred language.

}