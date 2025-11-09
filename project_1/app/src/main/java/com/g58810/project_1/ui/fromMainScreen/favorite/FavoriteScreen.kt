package com.g58810.project_1.ui.fromMainScreen.favorite

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.project_1.R
import com.g58810.project_1.database.LessonItem
import com.g58810.project_1.model.dataBaseModel.Repository

/**
 * Composable function for the Favorite Screen.
 * Displays a list of favorite lessons.
 * Allows users to delete lessons from the favorite list.
 * @param favoriteViewModel The ViewModel for managing favorite lessons.
 * @param darkModeState The current state of dark mode.
 * @param modifier The modifier for this composable.
 */
@Composable
fun FavoriteScreen(
    favoriteViewModel: FavoriteViewModel = viewModel(),
    darkModeState: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .fillMaxHeight()
    ) {
        Image(
            painter = if (darkModeState) painterResource(id = R.drawable.background_dark) else painterResource(
                id = R.drawable.background_light
            ),
            contentDescription = stringResource(R.string.background_image),
            modifier = Modifier
                .fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()

        ) {

            // add a row for aligning the textField and the button
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = stringResource(R.string.favorites_lessons),
                        color = Color(184, 48, 86, 255),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 20.dp),
                    )

                    DropDown(
                        Repository.lessonListFavorite
                    ) { lesson ->
                        favoriteViewModel.deleteLessonInTheDatabase(lesson)
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                }
            }
        }
    }
}

/**
 * Composable function for rendering a drop-down list of lessons.
 * @param lessonList The list of lessons to be displayed.
 * @param onDeleteLesson The callback function for deleting a lesson.
 */
@Composable
private fun DropDown(
    lessonList: List<LessonItem>,
    onDeleteLesson: (LessonItem) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxHeight(1f)) {
        items(lessonList.size) { index ->
            ColumnItem(
                lessonList,
                onDeleteLesson,
                index,
                modifier = Modifier
                    .fillParentMaxWidth()
            )
        }
    }
}

/**
 * Composable function for rendering a single item in the drop-down list.
 * @param lessonList The list of lessons.
 * @param onDeleteLesson The callback function for deleting a lesson.
 * @param index The index of the current lesson item.
 * @param modifier The modifier for this composable.
 */
@Composable
private fun ColumnItem(
    lessonList: List<LessonItem>,
    onDeleteLesson: (LessonItem) -> Unit,
    index: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .aspectRatio(5f)
            .padding(vertical = 10.dp, horizontal = 16.dp),
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.onBackground)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.onBackground
                        ),
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = lessonList[index].contentText,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.primary

            )
            Spacer(modifier = Modifier.height(8.dp))
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = stringResource(R.string.delete_icon),
                tint = Color(173, 23, 23, 255),
                modifier = Modifier
                    .size(30.dp)
                    .align(AbsoluteAlignment.CenterRight)
                    .offset(y = (-20).dp, x = (-20).dp)
                    .clickable { (onDeleteLesson(lessonList[index])) }
            )
        }
    }
}

