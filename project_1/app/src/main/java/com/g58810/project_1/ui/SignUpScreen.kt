package com.g58810.project_1.ui

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
 * Composable function representing the screen for user sign-up.
 *
 * @param navController NavController for navigating between screens.
 * @param signUpViewModel ViewModel for managing the state related to user sign-up functionality.
 * @param currentScreen List of MainActivity.CurrentScreen representing the screens in the application.
 * @param darkModeState Boolean representing the current state of the dark mode.
 * @param modifier Modifier specifying the layout attributes for the composable.
 * @param context Context representing the current application context.
 */
@Composable
fun SignUpScreen(
    navController: NavController,
    signUpViewModel: SignUpViewModel = viewModel(),
    currentScreen: List<MainActivity.CurrentScreen>, // 0 : Login    1 : Home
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
            Spacer(modifier = Modifier.height(50.dp))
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

                // add a textField that represents the lastName

                OutlinedTextField(
                    value = signUpViewModel.lastName,
                    onValueChange = { newValue ->
                        val sanitizedValue = newValue.replace("\n", "")
                        signUpViewModel.lastName = sanitizedValue
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.enter_your_lastname),
                            fontSize = 12.sp
                        )
                    },
                    shape = RoundedCornerShape(50.dp)
                )

            }
            // add a space for seeing clearly
            Spacer(modifier = Modifier.height(10.dp))

            // add a textField that represents the firstName

            OutlinedTextField(
                value = signUpViewModel.firstName,
                onValueChange = { newValue ->
                    val sanitizedValue = newValue.replace("\n", "")
                    signUpViewModel.firstName = sanitizedValue
                },
                label = {
                    Text(
                        text = stringResource(R.string.enter_your_firstname),
                        fontSize = 12.sp
                    )
                },
                shape = RoundedCornerShape(50.dp),
            )

            // add a space for seeing clearly
            Spacer(modifier = Modifier.height(10.dp))

            // add a textField that represents the mail

            OutlinedTextField(
                value = signUpViewModel.mail,
                onValueChange = { newValue ->
                    val sanitizedValue = newValue.replace("\n", "")
                    signUpViewModel.mail = sanitizedValue
                },
                label = {
                    Text(
                        text = stringResource(R.string.enter_your_mail),
                        fontSize = 12.sp
                    )
                },
                shape = RoundedCornerShape(50.dp)
            )


            // add a space for seeing clearly
            Spacer(modifier = Modifier.height(10.dp))

            // add a textField that represents the password

            OutlinedTextField(
                value = signUpViewModel.textValuePassword,
                onValueChange = { newValue ->
                    val sanitizedValue = newValue.replace("\n", "")
                    signUpViewModel.textValuePassword = sanitizedValue
                },
                label = {
                    Text(
                        text = stringResource(R.string.enter_a_password),
                        fontSize = 12.sp
                    )
                },
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(50.dp),

                )

            Spacer(modifier = Modifier.height(10.dp))

            // add a textField to confirm the password

            OutlinedTextField(
                value = signUpViewModel.textValuePasswordConfirm,
                onValueChange = { newValue ->
                    val sanitizedValue = newValue.replace("\n", "")
                    signUpViewModel.textValuePasswordConfirm = sanitizedValue
                },
                label = {
                    Text(
                        text = stringResource(R.string.confirm_your_password),
                        maxLines = 1,
                        fontSize = 12.sp
                    )
                },
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(50.dp),

                )

            Spacer(modifier = Modifier.height(15.dp))

            // add a button to sign up
            Button(
                onClick = {
                    signUpViewModel.createAccount(context)
                },

                ) {
                Text(text = stringResource(R.string.sign_up))
            }
            // ----> Home
            LaunchedEffect(signUpViewModel.isValidAccount) {
                signUpViewModel.isValidAccount.let { created ->
                    if (created) {
                        navController.navigate(currentScreen[1].name)
                    }
                }
            }
            // add a space for seeing clearly
            Spacer(modifier = Modifier.height(6.dp))

            // ----> Sign In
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
                    text = stringResource(R.string.already_an_account),
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline
                    )
                )
            }

            // add a text that explains that inputs are allowed
            Text(
                text = signUpViewModel.messageIndicatorSignUp,
                color = if (signUpViewModel.isValidAccount) Color(40, 62, 45, 255) else Color.Red,
                modifier = Modifier
                    .offset(y = 8.dp),
                fontWeight = FontWeight.Bold
            )

            if (signUpViewModel.isLoadingAccount) {
                CircularProgressIndicator()
            }
        }
    }
}

