package com.g58810.project_1.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.g58810.project_1.model.Language
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * Manager class for handling data storage and retrieval using Jetpack DataStore.
 *
 * @param context The application context used to access the DataStore.
 */
class DataStoreManager(context: Context) {


    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "preferences")   // Extension property to create a DataStore instance for Preferences
    private val dataStore = context.dataStore


    ///////////////////// THEME ////////////////////////

    companion object {
        val darkModeKey = booleanPreferencesKey("DARK_MODE_KEY")
    }

    /**
     * Sets the theme mode in the DataStore.
     *
     * @param isDarkMode Boolean indicating if dark mode should be enabled.
     */
    suspend fun setTheme(isDarkMode: Boolean) {
        dataStore.edit { pref ->
            pref[darkModeKey] = isDarkMode
        }
    }

    /**
     * Retrieves the theme mode from the DataStore as a Flow.
     *
     * @return A Flow emitting the current theme mode. True for dark mode, false otherwise.
     */
    fun getTheme(): Flow<Boolean> {
        return dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                val uiMode = preferences[darkModeKey] ?: false
                uiMode
            }
    }

/////////////////// LANGUAGE /////////////////////////

    object PreferencesKeys {
        val MY_LANGUAGE_KEY = stringPreferencesKey("MY_LANGUAGE_KEY")
    }

    /**
     * Retrieves the preferred language from the DataStore as a Flow.
     *
     * @return A Flow emitting the current preferred language.
     */
    fun getMyEnum(): Flow<Language> {
        return dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                val myEnumString =
                    preferences[PreferencesKeys.MY_LANGUAGE_KEY] ?: Language.ENGLISH.name
                Language.valueOf(myEnumString)
            }
    }
}
