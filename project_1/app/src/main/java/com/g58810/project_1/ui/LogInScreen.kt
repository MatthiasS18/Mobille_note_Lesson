package com.g58810.project_1.ui

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.project_1.R
import com.g58810.project_1.MainActivity


/**
 * Composable function for the Connection Screen.
 * Allows the user to input an email address and navigate to another screen if the email is valid.
 *
 * @param navController The navigation controller for navigating between composables.
 * @param logInViewModel The view model responsible for handling email-related logic.
 * @param modifier Modifier for styling the composable.
 */
@Composable
fun LogInScreen(
    navController: NavController,
    logInViewModel: LogInViewModel = viewModel(),
    currentScreen: List<MainActivity.CurrentScreen>, // 0 : SignUp    1 : Home   2 : ForgetPassword
    darkModeState: Boolean,
    modifier: Modifier = Modifier,
    context: Context
) {
    Box(
        modifier = Modifier.fillMaxSize()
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
        // add a column for aligning the textField and the button with the text that explains this is invalid mail
        Column(
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(modifier = Modifier.height(100.dp))
            Image(
                painter = if (darkModeState) painterResource(id = R.drawable.logo_note_lessons_dark) else painterResource(
                    id = R.drawable.logo_note_lessons_light
                ),
                contentDescription = stringResource(R.string.mainicon_of_the_app)
            )

            // add a space for seeing clearly
            Spacer(modifier = Modifier.height(15.dp))

            // add a row for aligning the textField and the button
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // add a textField that represents the mail
                OutlinedTextField(
                    value = logInViewModel.textValueMail,
                    onValueChange = { newValue ->
                        val sanitizedValue = newValue.replace("\n", "")
                        logInViewModel.textValueMail = sanitizedValue
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.enter_your_mail),
                            fontSize = 12.sp
                        )
                    },
                    shape = RoundedCornerShape(50.dp)
                )
            }
            // add a space for seeing clearly
            Spacer(modifier = Modifier.height(15.dp))


            // add a textField that represents the password
            OutlinedTextField(
                value = logInViewModel.textValuePassword,
                onValueChange = { newValue ->
                    val sanitizedValue = newValue.replace("\n", "")
                    logInViewModel.textValuePassword = sanitizedValue
                },
                label = {
                    Text(
                        text = stringResource(R.string.enter_a_password),
                        fontSize = 12.sp
                    )
                },
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(50.dp)
            )

            Text(
                text = stringResource(R.string.forgot_password),
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    textDecoration = TextDecoration.Underline,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 10.sp

                ),
                modifier = Modifier
                    .offset(x = 68.dp)
                    .clickable {
                        navController.navigate(currentScreen[2].name)
                    }
            )

            // add a button to login
            Button(
                onClick = {
                    logInViewModel.isValidToServer(context)
                },
                modifier = Modifier.padding(top = 20.dp)
            ) {
                Text(text = stringResource(R.string.login))
            }

            LaunchedEffect(logInViewModel.isValidInServer) {
                logInViewModel.isValidInServer.let { connect ->
                    if (connect) {
                        navController.navigate(currentScreen[1].name)
                    }
                }
            }

            Button(
                onClick = {
                    navController.navigate(currentScreen[0].name)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )

            ) {
                Text(
                    text = stringResource(R.string.create_an_account),
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline
                    )
                )
            }

            // add a text that explains that the mail or the password is invalid
            Text(
                text = logInViewModel.messageIndicator,
                color = if (logInViewModel.isValidInServer) Color(40, 62, 45, 255) else Color.Red,
                modifier = Modifier
                    .offset(y = 8.dp)
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.CenterHorizontally)
            )
            if (logInViewModel.isLoadingAccount) {
                CircularProgressIndicator()
            }
        }
    }
}
