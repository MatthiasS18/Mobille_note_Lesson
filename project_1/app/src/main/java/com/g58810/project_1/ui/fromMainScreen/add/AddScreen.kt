package com.g58810.project_1.ui.fromMainScreen.add

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.project_1.R
import com.g58810.project_1.model.dataBaseModel.FilenameAndUrl
import com.g58810.project_1.model.dataBaseModel.Repository

/**
 * Represents the main screen where users can add or create lessons.
 * It handles both dark and light themes and displays a dynamic background accordingly.
 * @param addViewModel The view model to handle the business logic.
 * @param darkModeState Indicates if dark mode is active.
 * @param modifier Modifiers for customizing this composable's layout or appearance.
 */
@Composable
fun AddScreen(
    addViewModel: AddViewModel = viewModel(),
    darkModeState: Boolean,
    context: Context,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(key1 = true) {
        addViewModel.getAllFileFromFireStore()
    }
    Box(
        modifier = Modifier
            .wrapContentHeight()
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
                .verticalScroll(rememberScrollState())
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
                    Box(
                        modifier = Modifier
                            .padding(vertical = 20.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(204, 67, 67, 255), Color(238, 164, 34, 255)
                                    )
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .border(
                                width = 4.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(204, 67, 67, 255), Color(238, 164, 34, 255)
                                    )
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.select_or_create_a_lesson),
                            color = Color(0, 0, 0, 255),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.Center)
                        )
                    }

                    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
                    val relativeHeight = screenHeight * 0.24f
                    Box(
                        modifier = Modifier
                            .height(relativeHeight),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (addViewModel.isLoadingData) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .padding(top = 50.dp)
                                    .size(80.dp), color = Color(184, 48, 86, 255)
                            )
                        } else {
                            DropDown(directoryList = addViewModel.directoryToUrls, addViewModel)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    ReloadButton(addViewModel)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 20.dp)
                            .offset(y = (-40).dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SelectFile(addViewModel, context, modifier = modifier)
                        CreateDirectory(addViewModel, context, modifier = modifier)
                    }
                }
            }
        }
    }
}

/**
 * Provides a user interface component for selecting files from the device storage.
 * @param addViewModel The view model to manage file selections.
 * @param context Context used to access system services.
 * @param modifier Modifiers for customizing this composable's layout or appearance.
 */
@Composable
private fun SelectFile(
    addViewModel: AddViewModel,
    context: Context,
    modifier: Modifier = Modifier
) {
    FileSelectionComponent(addViewModel, context) { uri ->
        addViewModel.updateFileUri(uri)
    }
    Button(
        onClick = {
            addViewModel.uploadFileToFirebaseStorage(context)
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Text(text = stringResource(R.string.add))
    }

    if (addViewModel.isLoadingUpload) {
        CircularProgressIndicator()
    } else {
        Text(
            text = addViewModel.messageIndicatorSelect,
            color = if (addViewModel.isAddingSuccess) Color.Green else Color.Red
        )
    }
    if (addViewModel.isPopupVisible)
        MyPopup(
            stringResource(R.string.error),
            stringResource(R.string.unknown_error_during_upload),
            addViewModel,
        )
}

/**
 * Composable function to create a new directory for storing lessons.
 * @param addViewModel The view model to manage creating directories.
 * @param context Context used to access system services.
 * @param modifier Modifiers for customizing this composable's layout or appearance.
 */
@Composable
private fun CreateDirectory(
    addViewModel: AddViewModel,
    context: Context,
    modifier: Modifier = Modifier
) {
    Text(
        text = stringResource(R.string.do_you_want_to_create_a_lesson),
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 10.dp),
        color = MaterialTheme.colorScheme.primary
    )

    OutlinedTextField(
        value = addViewModel.directoryName,
        onValueChange = { addViewModel.directoryName = it },
        label = { Text(stringResource(R.string.lesson_name)) },
        modifier = Modifier.padding(bottom = 8.dp),
        enabled = !addViewModel.isCardSelected,
        shape = RoundedCornerShape(15.dp),
    )
    Button(
        onClick = {
            addViewModel.createDirectory(addViewModel.directoryName, context = context)
        }, colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Text(text = stringResource(R.string.create_a_lesson))
    }
    Text(
        text = addViewModel.messageIndicatorCreate,
        color = if (addViewModel.messageSuccessCreate) Color.Green else Color.Red,
        modifier = Modifier.offset(y = 8.dp),
        fontWeight = FontWeight.Bold,
    )
}

/**
 * Displays a dropdown menu listing directories.
 * @param directoryList A map of directory names to their contents.
 * @param addViewModel The view model associated with adding files.
 */
@Composable
private fun DropDown(
    directoryList: MutableMap<String, MutableMap<String, FilenameAndUrl>>,
    addViewModel: AddViewModel
) {
    Repository.sortedDirectoryList = remember { directoryList.toSortedMap() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
    ) {
        items(Repository.sortedDirectoryList.keys.toList()) { directoryName ->
            Repository.sortedDirectoryList.keys.indexOf(directoryName)
            ColumnItem(
                Modifier
                    .fillMaxWidth(),
                name = directoryName,
                addViewModel = addViewModel
            )
        }
    }
}

/**
 * A card item representing a directory in the dropdown menu.
 * @param modifier Modifiers for customizing this composable's layout or appearance.
 * @param name The name of the directory.
 * @param addViewModel The view model associated with file management.
 */
@Composable
private fun ColumnItem(modifier: Modifier, name: String, addViewModel: AddViewModel) {
    Card(
        modifier = modifier
            .padding(10.dp)
            .fillMaxWidth()
            .wrapContentHeight()
            .clickable {
                if (addViewModel.cardSelected == name) {
                    addViewModel.cardSelected = null
                    addViewModel.isCardSelected = false
                } else {
                    addViewModel.cardSelected = name
                    addViewModel.isCardSelected = true
                }
            }
            .aspectRatio(5f),
        shape = RoundedCornerShape(20.dp),

        ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = if (addViewModel.cardSelected == name) {
                            listOf(
                                Color(0xFFAC9AE2),
                                Color(0xFF6650a4)
                            )
                        } else {
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.onBackground
                            )
                        },
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = name,
                fontSize = 32.sp,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/**
 * Component for selecting a file using the system file picker.
 * @param addViewModel The view model to handle file selections.
 * @param onFileSelected Callback triggered when a file is selected.
 */
@Composable
fun FileSelectionComponent(
    addViewModel: AddViewModel,
    context: Context,
    onFileSelected: (Uri) -> Unit
) {
    val getContent =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                val fileName = getFileName(context, uri)
                if (fileName != null) {
                    addViewModel.updateFileName(fileName)
                }
                onFileSelected(uri)
            }
        }

    Row {
        val modifier = if (addViewModel.fileUri != null) {
            Modifier
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(21, 109, 1, 255), // dark green
                            Color(67, 160, 71, 255) // light green
                        )
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
        } else {
            Modifier
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(183, 28, 28, 255), // dark red
                            Color(244, 67, 54, 255) // light red
                        )
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
        }
        Box(
            modifier = modifier
                .clickable { getContent.launch("*/*") }
                .padding(horizontal = 16.dp, vertical = 8.dp),

            ) {
            Text(
                text = stringResource(R.string.select_a_file),
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Button(
        onClick = {
            addViewModel.removeFileSelected()
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Text(stringResource(R.string.remove_the_file_selected))
    }
}


/**
 * Retrieves the file name from a URI using the content resolver.
 *
 * @param context Context used to access the content resolver.
 * @param uri The URI of the file.
 * @return The file name or null if not found.
 */

fun getFileName(context: Context, uri: Uri): String? {
    val cursor = context.contentResolver.query(uri, null, null, null, null)
    val name = cursor?.use { c ->
        c.moveToFirst()
        val nameIndex = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        c.getString(nameIndex)
    }
    cursor?.close()
    return name
}


/**
 * Button to refresh the data by reloading files from Firestore.
 * @param addViewModel The view model that manages file operations.
 * @param modifier Modifiers for customizing this composable's layout or appearance.
 */
@Composable
private fun ReloadButton(addViewModel: AddViewModel, modifier: Modifier = Modifier) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 30.dp, end = 10.dp),
        horizontalArrangement = Arrangement.End
    ) {
        Button(
            onClick = { addViewModel.getAllFileFromFireStore() },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )
        {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = stringResource(R.string.refreshdata),
            )
        }
    }
}


/**
 * Displays a simple dialog popup to show error or confirmation messages.
 * @param title The title of the popup.
 * @param message The message content of the popup.
 * @param addViewModel The view model used to control the visibility of the popup.
 */
@Composable
fun MyPopup(
    title: String,
    message: String,
    addViewModel: AddViewModel
) {
    Dialog(
        onDismissRequest = {}
    ) {
        AlertDialog(
            onDismissRequest = {},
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
                        addViewModel.isPopupVisible = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFAC9AE2))
                ) {
                    Text(
                        text = stringResource(id = R.string.ok),
                        color = Color(0xFF6650a4)
                    )
                }
            }
        )
    }
}


