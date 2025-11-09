package com.g58810.project_1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.g58810.project_1.datastore.DataStoreManager
import com.g58810.project_1.datastore.DataStoreViewModel
import com.g58810.project_1.firebase.FirebaseManager
import com.g58810.project_1.model.Language
import com.g58810.project_1.model.PreferencesManager
import com.g58810.project_1.model.dataBaseModel.Repository
import com.g58810.project_1.model.getLanguage
import com.g58810.project_1.ui.AboutScreen
import com.g58810.project_1.ui.HomeScreen
import com.g58810.project_1.ui.SignUpScreen
import com.g58810.project_1.ui.fromMainScreen.add.AddScreen
import com.g58810.project_1.ui.fromMainScreen.favorite.FavoriteScreen
import com.g58810.project_1.ui.fromTag.DownloadScreen
import com.g58810.project_1.ui.ForgetPasswordScreen
import com.g58810.project_1.ui.LogInScreen
import com.g58810.project_1.ui.theme.ApplicationTheme
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.safetynet.SafetyNetAppCheckProviderFactory
import com.yariksoffice.lingver.Lingver


/**
 * The main activity of the application responsible for initializing the UI and navigation setup.
 */
class MainActivity : ComponentActivity() {


    private lateinit var dataStoreViewModel: DataStoreViewModel
    private lateinit var dataStoreManager: DataStoreManager
    private val isUserLoggedIn = FirebaseManager.isUserLoggedIn()


    /**
     * Enumeration representing possible screens in the application.
     */
    enum class CurrentScreen {
        SignUp, LogIn, Home, About, Favorite, Add, Download, ForgetPassword
    }

    /**
     * Called when the activity is starting. Sets up the UI and navigation.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        FirebaseManager.initFireBase()

        val firebaseAppCheck = FirebaseAppCheck.getInstance()
        firebaseAppCheck.installAppCheckProviderFactory(SafetyNetAppCheckProviderFactory.getInstance())
        if (isUserLoggedIn) {
            Repository.initDataBase(this)
        }

        dataStoreViewModel = ViewModelProvider(this)[DataStoreViewModel::class.java]
        dataStoreManager = DataStoreManager(context = this)
        val languageString = Lingver.getInstance().getLanguage()
        val languageEnum = getLanguage(languageString)
        PreferencesManager.language = languageEnum

        dataStoreViewModel.getTheme.observe(this@MainActivity) { isDarkMode ->
            dataStoreViewModel.getLanguage.observe(this@MainActivity) { language: Language ->
                setContent {
                    var darkMode by remember { mutableStateOf(isDarkMode) }
                    var language by remember { mutableStateOf(language) }
                    ApplicationTheme(darkTheme = darkMode) {
                        Surface(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            MainScreen(
                                darkModeState = darkMode,
                                onDarkModeChange = { newMode ->
                                    darkMode = newMode
                                    dataStoreViewModel.setTheme(newMode)
                                },
                                languageChosen = language.abbreviation,
                                onLanguageChange = { newLanguage ->
                                    language = Language.valueOf(newLanguage)
                                    changeLanguage(language.abbreviation)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Function to change the language of the application.
     */
    @Composable
    fun MainScreen(
        darkModeState: Boolean,
        onDarkModeChange: (Boolean) -> Unit,
        languageChosen: String, // important !
        onLanguageChange: (String) -> Unit,
    ) {

        var currentScreen by remember {
            mutableStateOf(
                if (isUserLoggedIn) {
                    FirebaseManager.fetchUserData()
                    CurrentScreen.Home
                } else {
                    CurrentScreen.SignUp
                }
            )
        }
        val navController = rememberNavController()
        val context = LocalContext
        Scaffold(bottomBar = {
            AddBar(navController, currentScreen)
        }) {
            NavHost(
                navController = navController,
                startDestination = if (isUserLoggedIn) CurrentScreen.Home.name else CurrentScreen.SignUp.name,
                modifier = Modifier.padding(it)
            ) {
                composable((CurrentScreen.SignUp.name)) {
                    currentScreen = CurrentScreen.SignUp
                    SignUpScreen(
                        navController = navController, currentScreen = listOf(
                            CurrentScreen.LogIn, CurrentScreen.Home
                        ), darkModeState = darkModeState, context = context.current
                    )
                }
                composable(CurrentScreen.LogIn.name) {
                    currentScreen = CurrentScreen.LogIn
                    LogInScreen(
                        navController = navController, currentScreen = listOf(
                            CurrentScreen.SignUp,
                            CurrentScreen.Home,
                            CurrentScreen.ForgetPassword,
                        ), darkModeState = darkModeState, context = context.current
                    )

                }
                composable(CurrentScreen.About.name) {
                    currentScreen = CurrentScreen.About
                    AboutScreen(
                        navController = navController,
                        currentScreen = CurrentScreen.SignUp,
                        modifier = Modifier.padding(8.dp),
                        darkModeState = darkModeState,
                        onDarkModeChange = onDarkModeChange,
                        onLanguageChange = onLanguageChange,
                    )
                }
                composable(CurrentScreen.Home.name) {
                    currentScreen = CurrentScreen.Home
                    HomeScreen(
                        navController = navController,
                        currentScreen = CurrentScreen.Download,
                        darkModeState = darkModeState,
                    )
                }
                composable(CurrentScreen.Favorite.name) {
                    currentScreen = CurrentScreen.Favorite
                    FavoriteScreen(darkModeState = darkModeState)
                }
                composable(CurrentScreen.Add.name) {
                    currentScreen = CurrentScreen.Add
                    AddScreen(darkModeState = darkModeState, context = context.current)
                }
                composable(CurrentScreen.Download.name) {
                    currentScreen = CurrentScreen.Download
                    DownloadScreen(
                        navController = navController,
                        currentScreen = CurrentScreen.Home,
                        darkModeState = darkModeState,
                        context = context.current
                    )
                }
                composable(CurrentScreen.ForgetPassword.name) {
                    currentScreen = CurrentScreen.ForgetPassword
                    ForgetPasswordScreen(
                        navController = navController,
                        currentScreen = CurrentScreen.LogIn,
                        darkModeState = darkModeState,
                        context = context.current
                    )
                }
            }
        }

    }

    /**
     * Function to change the language of the application.
     */
    private fun changeLanguage(language: String) {
        Lingver.getInstance().setLocale(this, language)
    }

    /**
     * Adds a bottom app bar to the UI.
     * @param navController The navigation controller for handling navigation.
     * @param currentScreen The current screen being displayed.
     */
    @Composable
    fun AddBar(navController: NavController, currentScreen: CurrentScreen) {
        var selectedItem by remember { mutableIntStateOf(1) }

        if (currentScreen != CurrentScreen.LogIn && currentScreen != CurrentScreen.SignUp && currentScreen != CurrentScreen.Download && currentScreen != CurrentScreen.ForgetPassword) {
            NavigationBar(
                contentColor = Color(red = 36, green = 20, blue = 46),
                modifier = Modifier.height(56.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {

                    NavigationBarItem(
                        icon = { Icon(Icons.Filled.Star, contentDescription = "Favorite") },
                        onClick = {
                            selectedItem = 0
                            navController.navigate("Favorite")
                        },
                        selected = selectedItem == 0,
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = if (selectedItem == 0) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.primary
                        )
                    )

                    NavigationBarItem(
                        icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                        onClick = {
                            selectedItem = 1
                            navController.navigate("Home")
                        },
                        selected = selectedItem == 1,
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = if (selectedItem == 1) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.primary
                        ),
                    )

                    NavigationBarItem(
                        icon = { Icon(Icons.Filled.AddCircle, contentDescription = "Add") },
                        onClick = {
                            selectedItem = 2
                            navController.navigate("Add")
                        },
                        selected = selectedItem == 2,
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = if (selectedItem == 2) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.primary
                        )
                    )


                    NavigationBarItem(
                        icon = { Icon(Icons.Filled.Info, contentDescription = "About") },
                        onClick = {
                            selectedItem = 3
                            navController.navigate("About")
                        },
                        selected = selectedItem == 3,
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = if (selectedItem == 3) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
    }
}


