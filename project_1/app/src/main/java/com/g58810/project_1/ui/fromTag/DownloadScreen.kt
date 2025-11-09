package com.g58810.project_1.ui.fromTag

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.project_1.R
import com.g58810.project_1.MainActivity
import com.g58810.project_1.model.dataBaseModel.Repository
import kotlinx.coroutines.launch


/**
 * Composable function that renders the main screen of the download feature.
 * This screen displays a background, a return navigation button, and a list of downloadable files.
 *
 * @param navController Allows navigation between different screens within the app.
 * @param currentScreen The current screen context used for proper navigation actions.
 * @param downloadViewModel ViewModel that handles all download logic and state management.
 * @param darkModeState Indicates whether dark mode is enabled.
 * @param context Android context needed for certain operations.
 * @param modifier Modifier for styling and customizing the Composable.
 */
@Composable
fun DownloadScreen(
    navController: NavController,
    currentScreen: MainActivity.CurrentScreen,
    downloadViewModel: DownloadViewModel = viewModel(),
    darkModeState: Boolean,
    context: Context,
    modifier: Modifier = Modifier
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
            modifier = Modifier.fillMaxSize()
        ) {

            Box(contentAlignment = Alignment.TopStart, modifier = modifier.fillMaxWidth()) {
                Button(
                    onClick = { navController.navigate(currentScreen.name) },
                    modifier = Modifier.padding(top = 5.dp, start = 13.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.go_back)
                    )
                }
            }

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
                        text = stringResource(R.string.files_of, Repository.directoryName),
                        color = Color(184, 48, 86, 255),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(vertical = 20.dp)
                            .background(
                                Color(253, 172, 53, 255), shape = RoundedCornerShape(8.dp)
                            )
                            .border(
                                width = 4.dp,
                                color = Color(253, 172, 53, 255),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    )
                    LaunchedEffect(downloadViewModel.isLoading) {
                        downloadViewModel.loadingFiles()
                    }
                    if (downloadViewModel.isLoading.value) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(top = 20.dp)
                        )
                    } else if (downloadViewModel.filesOfDirectory.value.isEmpty()) {
                        Text(
                            text = stringResource(R.string.no_files_in, Repository.directoryName),
                            color = Color.Red,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    } else { // if load is false
                        DropDown(downloadViewModel = downloadViewModel,modifier = modifier ,onInsertLesson = { lesson ->
                            downloadViewModel.addLessonInTheDataBase(lesson)
                        }, onItemSelected = { newIndex ->
                            downloadViewModel.selectedIndex = newIndex
                        }, context = context)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

/**
 * Composable that displays a dropdown list of file names.
 * Users can select a file from the list, which can trigger actions like download or insertion into database.
 *
 * @param downloadViewModel ViewModel to manage file data and state.
 * @param onInsertLesson Callback function when a file is selected for insertion.
 * @param onItemSelected Callback function to handle file selection.
 * @param context Android context needed for certain operations.
 */
@Composable
private fun DropDown(
    downloadViewModel: DownloadViewModel,
    onInsertLesson: (String) -> Unit,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    context: Context
) {
    val filesOfDirectory =
        downloadViewModel.filesOfDirectory.value
    LazyColumn(
        modifier = Modifier
            .fillMaxHeight(0.9f)
            .padding(10.dp)
    ) {
        itemsIndexed(items = filesOfDirectory.toList()) { index, (directoryName) ->
            if (directoryName != stringResource(id = R.string.metadata_txt)) {
                ColumnItem(name = directoryName,
                    index = index,
                    modifier = Modifier
                        .fillMaxWidth(),
                    downloadViewModel = downloadViewModel,
                    onInsertLesson = onInsertLesson,
                    context = context,
                    onItemSelected = {
                        onItemSelected(index)
                    }
                )
            }
        }
    }
}

/**
 * Composable that represents a single item in the list showing file details.
 * It provides options to download the file, mark as favorite, and delete.
 *
 * @param modifier Modifier for styling and customizing the Composable.
 * @param name The name of the file.
 * @param index Index of the file in the list.
 * @param onInsertLesson Callback function to handle insertion of the file into database.
 * @param onItemSelected Callback function to handle selection of the file.
 * @param downloadViewModel ViewModel to manage file data and operations.
 * @param context Android context needed for certain operations.
 */
@Composable
private fun ColumnItem(
    name: String,
    index: Int,
    onInsertLesson: (String) -> Unit,
    onItemSelected: () -> Unit,
    downloadViewModel: DownloadViewModel,
    modifier: Modifier,
    context: Context
) {
    val filesOfDirectory = downloadViewModel.filesOfDirectory.value
    val contentText = filesOfDirectory.keys.elementAtOrNull(index)
    val valueFile = filesOfDirectory[contentText]

    valueFile?.let { file ->
        val iconColor = if (file.isSelected) Color(175, 152, 1, 255) else Color(82, 78, 73, 255)
        val iconColorDownload =
            if (file.isDownloaded) Color(175, 152, 1, 255) else Color(82, 78, 73, 255)
        Card(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth()
                .wrapContentHeight()
                .background(
                    iconColor, shape = RoundedCornerShape(8.dp)
                )
                .border(1.dp, iconColor, shape = RoundedCornerShape(8.dp))
                .aspectRatio(3f),
            elevation = CardDefaults.cardElevation(30.dp),
            colors = CardDefaults.cardColors(MaterialTheme.colorScheme.onBackground),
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
                    text = name,
                    fontSize = 32.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary
                )

                Icon(imageVector = Icons.Filled.Star,
                    contentDescription = stringResource(R.string.favorite_icon),
                    tint = iconColor,
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.TopEnd)
                        .clickable {
                            onItemSelected()
                            if (contentText != null) {
                                onInsertLesson(contentText)
                            }
                        })

                Icon(painter = painterResource(id = R.drawable.icon_download),
                    contentDescription = stringResource(R.string.download_icon),
                    tint = iconColorDownload,
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.BottomEnd)
                        .clickable {
                            valueFile.url.let { url ->
                                downloadViewModel.viewModelScope.launch {
                                    if (contentText != null) {
                                        downloadViewModel.downloadFile(
                                            context,
                                            url,
                                            contentText
                                        )
                                    }
                                }
                            }
                        })
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete_icon),
                    tint = Color(173, 23, 23, 255),
                    modifier = Modifier
                        .size(30.dp)
                        .align(AbsoluteAlignment.BottomLeft)
                        .padding(bottom = 5.dp, start = 5.dp)
                        .clickable {
                            if (contentText != null) {
                                downloadViewModel.fileSelected = contentText
                            }
                            downloadViewModel.removeDirectoryForAll()
                        }
                )
                if (downloadViewModel.fileSelected == contentText) {
                    Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                        Text(
                            text = downloadViewModel.deleteIndicator,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (downloadViewModel.isRemoveDirectory)
                MyPopup(
                    title = stringResource(R.string.confirmation),
                    message = stringResource(R.string.are_you_sure_to_remove_the_lesson_for_all_users),
                    downloadViewModel = downloadViewModel
                )
        }
    }
}

/**
 * Composable that displays a dialog window for confirming the removal of a directory for all users.
 * It provides options to confirm or cancel the action.
 *
 * @param title The title of the dialog.
 * @param message The message to be displayed in the dialog.
 * @param downloadViewModel ViewModel that manages the operation of removing directories.
 */
@Composable
fun MyPopup(
    title: String,
    message: String,
    downloadViewModel: DownloadViewModel,
) {
    Dialog(
        onDismissRequest = { }
    ) {
        AlertDialog(
            onDismissRequest = { },
            title = {
                Text(
                    text = title,
                    color = Color(0xFF6650a4)
                )
            },
            text = {
                Text(
                    text = message,
                    color = Color(0xFF6650a4)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        downloadViewModel.confirmRemoveDirectoryForAll()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFAC9AE2))
                ) {
                    Text(
                        text = stringResource(id = R.string.ok),
                        color = Color(0xFF6650a4)
                    )
                }
            },

            dismissButton = {
                Button(
                    onClick = {
                        downloadViewModel.isRemoveDirectory = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFAC9AE2))
                ) {
                    Text(
                        text = stringResource(R.string.cancel),
                        color = Color(0xFF6650a4)
                    )
                }
            }
        )
    }
}

