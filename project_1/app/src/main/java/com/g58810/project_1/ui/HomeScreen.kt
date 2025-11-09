package com.g58810.project_1.ui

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
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.project_1.R
import com.g58810.project_1.MainActivity
import com.g58810.project_1.model.UserManager
import com.g58810.project_1.model.dataBaseModel.FilenameAndUrl
import com.g58810.project_1.model.dataBaseModel.Repository

/**
 * Composable function representing the home screen of the application.
 * It displays the logo, user information, a list of lessons, and a reload button to refresh the data.
 *
 * @param homeViewModel ViewModel responsible for managing the home screen data.
 * @param navController NavController for navigation between screens.
 * @param currentScreen Enum representing the current screen.
 * @param darkModeState Boolean indicating whether dark mode is enabled.
 * @param modifier Modifier to be applied to the root layout.
 */
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = viewModel(),
    navController: NavController,
    currentScreen: MainActivity.CurrentScreen,
    darkModeState: Boolean,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(key1 = true) {
        homeViewModel.getAllFileFromFireStore()
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        LoadedContent(
            navController = navController,
            currentScreen = currentScreen,
            homeViewModel = homeViewModel,
            darkModeState = darkModeState,
            modifier = modifier
        )
    }
}


/**
 * Composable function representing the loaded content of the home screen.
 * It displays the logo, user information, lessons list, and a reload button.
 *
 * @param navController NavController for navigation between screens.
 * @param currentScreen Enum representing the current screen.
 * @param homeViewModel ViewModel responsible for managing the home screen data.
 * @param darkModeState Boolean indicating whether dark mode is enabled.
 * @param modifier Modifier to be applied to the root layout.
 */
@Composable
fun LoadedContent(
    navController: NavController,
    currentScreen: MainActivity.CurrentScreen,
    homeViewModel: HomeViewModel,
    darkModeState: Boolean,
    modifier: Modifier
) {
    Image(
        painter = if (darkModeState) painterResource(id = R.drawable.background_dark) else painterResource(
            id = R.drawable.background_light
        ),
        contentDescription = stringResource(R.string.background_image),
        modifier = Modifier
            .fillMaxSize()
            .size(300.dp, 300.dp),
        contentScale = ContentScale.Crop
    )

    Column(
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(bottom = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Image(
            painter = if (darkModeState) painterResource(id = R.drawable.logo_note_lessons_dark) else painterResource(
                id = R.drawable.logo_note_lessons_light
            ),
            contentDescription = stringResource(R.string.mainicon_of_the_app),
            modifier = Modifier
                .size(width = 320.dp, height = 320.dp)
                .padding(0.dp, 0.dp, 0.dp, 30.dp)
        )

        // add a row for aligning the components
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 20.dp)

            ) {
                Text(
                    text = UserManager.lastName,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(184, 48, 86, 255),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(y = (-20).dp)
                )
                Text(
                    text = UserManager.firstName,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(184, 48, 86, 255),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(y = (-20).dp)
                )

                Box(
                    contentAlignment = Alignment.TopEnd,
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(x = (-20).dp)
                ) {
                    ReloadButton(
                        homeViewModel = homeViewModel,
                        modifier = Modifier
                            .size(50.dp)
                            .padding(16.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color.Yellow, Color.Red)
                            ), shape = RoundedCornerShape(10.dp)
                        )
                        .border(
                            width = 4.dp, brush = Brush.linearGradient(
                                colors = listOf(Color.Yellow, Color.Red)
                            ), shape = RoundedCornerShape(10.dp)
                        )
                        .requiredWidth(150.dp)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.lessons),
                        color = Color(0, 0, 0, 255),
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(
                            fontSize = 20.sp, textDecoration = TextDecoration.Underline
                        )
                    )
                }

                val screenHeight = LocalConfiguration.current.screenHeightDp.dp
                val relativeHeight = screenHeight * 0.25f
                Box(
                    modifier = Modifier.height(relativeHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    if (homeViewModel.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(top = 65.dp)
                                .size(80.dp),
                            color = Color(184, 48, 86, 255)
                        )
                    } else {
                        if (homeViewModel.directoryToUrls.isNotEmpty()) {
                            DropDown(
                                directoryList = homeViewModel.directoryToUrls,
                                homeViewModel = homeViewModel,
                                navController = navController,
                                currentScreen = currentScreen,
                                screenHeight = screenHeight,
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.no_lessons_found),
                                fontWeight = FontWeight.Bold,
                                color = Color(184, 48, 86, 255),
                            )
                        }
                    }
                }
            }
        }
        Text(
            text = homeViewModel.messageIndicatorAddFavorite,
            color = if (homeViewModel.isAdded) Color(40, 62, 45, 255) else Color.Red,
            modifier = Modifier.offset(y = 8.dp),
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Composable function representing a dropdown list of directories.
 * It displays a list of directories in a lazy column.
 *
 * @param directoryList MutableMap containing directory names and their corresponding filenames and URLs.
 * @param homeViewModel ViewModel responsible for managing the home screen data.
 * @param navController NavController for navigation between screens.
 * @param currentScreen Enum representing the current screen.
 * @param screenHeight Height of the screen.
 * @param modifier Modifier to be applied to the root layout.
 */
@Composable
private fun DropDown(
    directoryList: MutableMap<String, MutableMap<String, FilenameAndUrl>>,
    homeViewModel: HomeViewModel,
    navController: NavController,
    currentScreen: MainActivity.CurrentScreen,
    screenHeight: Dp,
    modifier: Modifier = Modifier
) {
    Repository.sortedDirectoryList = remember { directoryList.toSortedMap() }

    LazyColumn(
        modifier = Modifier
            .padding(top = 15.dp, start = 40.dp, end = 40.dp)
            .width(screenHeight * 0.8f)
            .fillMaxSize()

    ) {
        items(Repository.sortedDirectoryList.keys.toList()) { directoryName ->
            Repository.sortedDirectoryList.keys.indexOf(directoryName)
            ColumnItem(
                directoryName,
                homeViewModel,
                navController,
                currentScreen,
                Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )
        }
    }
}

/**
 * Composable function representing an item in the column list.
 * It displays a card containing the directory name.
 *
 * @param directoryName Name of the directory.
 * @param homeViewModel ViewModel responsible for managing the home screen data.
 * @param navController NavController for navigation between screens.
 * @param currentScreen Enum representing the current screen.
 * @param modifier Modifier to be applied to the root layout.
 */
@Composable
fun ColumnItem(
    directoryName: String,
    homeViewModel: HomeViewModel,
    navController: NavController,
    currentScreen: MainActivity.CurrentScreen,
    modifier: Modifier,
) {
    Card(modifier = modifier
        .padding(10.dp)
        .fillMaxWidth(0.6f)
        .clickable {
            navController.navigate(currentScreen.name)
            homeViewModel.getLessonOfDirectory(directoryName)
        }
        .aspectRatio(5f),
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.onBackground),
        shape = RoundedCornerShape(8.dp)) {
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
                ), contentAlignment = Alignment.Center
        ) {
            Text(
                text = directoryName, fontSize = 24.sp, color = MaterialTheme.colorScheme.primary
            )
        }
    }
}


/**
 * Composable function representing a reload button.
 * It displays a button with an icon for reloading data.
 *
 * @param homeViewModel ViewModel responsible for managing the home screen data.
 * @param modifier Modifier to be applied to the root layout.
 */
@Composable
private fun ReloadButton(homeViewModel: HomeViewModel, modifier: Modifier = Modifier) {
    Button(
        onClick = { homeViewModel.getAllFileFromFireStore() }, colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = stringResource(R.string.refreshdata),
        )
    }
}












