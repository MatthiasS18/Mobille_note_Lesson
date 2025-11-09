package com.g58810.project_1.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.project_1.R
import com.g58810.project_1.MainActivity
import com.g58810.project_1.model.PreferencesManager
import kotlinx.coroutines.launch

/**
 * Composable function that displays the About screen in the application.
 *
 * @param aboutScreenViewModel ViewModel that holds the data and functions needed by the About screen.
 * @param navController Controller for managing navigation in the application.
 * @param currentScreen Enum that represents the current active screen in the application.
 * @param darkModeState Boolean state indicating whether the dark mode is enabled.
 * @param onDarkModeChange Function to invoke when the dark mode state changes.
 * @param onLanguageChange Function to invoke when the application language changes.
 * @param modifier Modifier passed to customize the Composable appearance.
 */
@Composable
fun AboutScreen(
    aboutScreenViewModel: AboutScreenViewModel = viewModel(),
    navController: NavController,
    currentScreen: MainActivity.CurrentScreen,
    darkModeState: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onLanguageChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp

    Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        // image Background
        Image(
            painter = if (darkModeState) painterResource(id = R.drawable.background_dark) else painterResource(
                id = R.drawable.background_light
            ),
            contentDescription = stringResource(R.string.background_image),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.thank_you_for_your_support),
                contentDescription = stringResource(R.string.message_support),
                modifier = Modifier.size(width = screenWidth * 0.8f, height = screenWidth * 0.8f)
            )
            Text(
                text = stringResource(R.string.developer_saltan_matthias),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.mail_58810_etu_he2b_be),
                color = MaterialTheme.colorScheme.primary
            )
            Button(
                onClick = {
                    aboutScreenViewModel.viewModelScope.launch {
                        aboutScreenViewModel.signOut()
                        if (aboutScreenViewModel.isSignOutValid) {
                            navController.popBackStack()
                            navController.navigate(currentScreen.name) {
                                popUpTo(navController.graph.startDestinationId) {
                                    inclusive = true
                                }
                            }
                        }
                    }
                }, modifier = Modifier.padding(10.dp), colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Text(
                    text = stringResource(R.string.sign_out),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = stringResource(R.string.sign_out),
                color = MaterialTheme.colorScheme.primary
            )

            ToggleButton(darkModeState, onDarkModeChange)

            ChooseLanguage(aboutScreenViewModel = aboutScreenViewModel) {
                onLanguageChange(it)
            }

        }
    }
}

/**
 * Composable that displays a toggle button for switching between dark and light themes.
 *
 * @param darkModeState Current state of the dark mode (true if enabled).
 * @param onDarkModeChange Callback function that gets called when the toggle state changes.
 */
@Composable
fun ToggleButton(darkModeState: Boolean, onDarkModeChange: (Boolean) -> Unit) {
    Text(
        text = stringResource(R.string.dark_light_mode), color = MaterialTheme.colorScheme.primary
    )
    Switch(
        checked = darkModeState,
        onCheckedChange = {
            onDarkModeChange(it)
        }
    )
}

/**
 * Composable that provides a dropdown menu for selecting the application language.
 *
 * @param aboutScreenViewModel ViewModel that holds the state of the selected language.
 * @param onLanguageChange Callback function to invoke when a new language is selected.
 */
@Composable
fun ChooseLanguage(
    aboutScreenViewModel: AboutScreenViewModel,
    onLanguageChange: (String) -> Unit
) {
    Row(modifier = Modifier.padding(16.dp)) {
        Text(
            text = aboutScreenViewModel.selectedLanguage.name,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clickable(onClick = { aboutScreenViewModel.expanded = true })
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(12.dp),
        )

        DropdownMenu(
            expanded = aboutScreenViewModel.expanded,
            onDismissRequest = { aboutScreenViewModel.expanded = false }
        ) {
            aboutScreenViewModel.languages.forEach { language ->
                DropdownMenuItem(
                    onClick = {
                        aboutScreenViewModel.selectedLanguage = language
                        onLanguageChange(language.name)
                        aboutScreenViewModel.expanded = false
                        PreferencesManager.language = language
                    },
                    text = {
                        Text(
                            text = language.name,
                            fontWeight = FontWeight.Bold

                        )
                    },
                    trailingIcon = {
                        Image(
                            painter = painterResource(id = language.flagsCountry),
                            contentDescription = stringResource(R.string.flag_country),
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                        )
                    }
                )
            }
        }
    }
    Image(
        painter = painterResource(id = aboutScreenViewModel.selectedLanguage.flagsCountry),
        contentDescription = stringResource(R.string.flag_country),
        modifier = Modifier
            .size(60.dp)
    )
}






