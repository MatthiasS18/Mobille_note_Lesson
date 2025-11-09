package com.g58810.project_1.ui.fromMainScreen.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.g58810.project_1.database.LessonItem
import com.g58810.project_1.model.dataBaseModel.Repository
import kotlinx.coroutines.launch

/**
 * ViewModel responsible for managing favorite lessons.
 */
class FavoriteViewModel : ViewModel() {

    /**
     * Initializes the ViewModel by loading the list of favorite lessons from the database.
     */
    init {
        viewModelScope.launch {
            Repository.lessonListFavorite = Repository.getAllNotesFromDatabase()
        }
    }

    /**
     * Deletes a lesson from the database.
     * @param lesson The lesson item to be deleted.
     */
    fun deleteLessonInTheDatabase(lesson: LessonItem) {
        viewModelScope.launch {
            Repository.removeLessonInTheDb(lesson.contentText)

        }
    }


}