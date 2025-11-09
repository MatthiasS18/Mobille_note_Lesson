package com.g58810.project_1.ui

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.project_1.R
import com.g58810.project_1.MainActivity

/**
 * Composable function that displays the forget password screen allowing users to reset their passwords.
 *
 * @param forgetPasswordViewModel ViewModel that manages the data and operations related to password reset.
 * @param navController Navigation controller to handle navigation events.
 * @param currentScreen Reference to the current screen, used to navigate back after operations.
 * @param darkModeState Boolean indicating if dark mode is active.
 * @param modifier Modifier for styling and layout of the Composable.
 */
@Composable
fun ForgetPasswordScreen(
    forgetPasswordViewModel: ForgetPasswordViewModel = viewModel(),
    navController: NavController,
    currentScreen: MainActivity.CurrentScreen,
    darkModeState: Boolean,
    context: Context,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Image(
            painter = if (darkModeState) painterResource(id = R.drawable.background_dark) else painterResource(
                id = R.drawable.background_light
            ),
            contentDescription = stringResource(id = R.string.background_image),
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
                .verticalScroll(rememberScrollState())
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

            // add a textField that represents the mail
            OutlinedTextField(
                value = forgetPasswordViewModel.textValueMail,
                onValueChange = { newValue ->
                    val sanitizedValue = newValue.replace("\n", "")
                    forgetPasswordViewModel.textValueMail = sanitizedValue
                },
                label = {
                    Text(
                        text = stringResource(id = R.string.enter_your_mail), fontSize = 12.sp
                    )
                },
                shape = RoundedCornerShape(50.dp)
            )

            // add a space for seeing clearly
            Spacer(modifier = Modifier.height(15.dp))

            Button(
                onClick = {
                    forgetPasswordViewModel.resetPassword(context)
                },
            ) {
                Row {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.refresh_the_password),
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = stringResource(R.string.reset_password),
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }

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

                Text(
                    text = stringResource(R.string.go_back),
                    modifier = Modifier.padding(top = 2.dp),
                )
            }

            if (forgetPasswordViewModel.isLoadingAccount) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(top = 30.dp)
                )
            } else {
                Text(
                    text = forgetPasswordViewModel.messageIndicator,
                    color = if (forgetPasswordViewModel.isValidInServer) Color.Green else Color.Red,
                    modifier = Modifier
                        .offset(y = 8.dp),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}