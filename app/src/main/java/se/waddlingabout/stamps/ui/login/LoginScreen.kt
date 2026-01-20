package se.waddlingabout.stamps.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import se.waddlingabout.stamps.data.enums.AccountFieldType
import se.waddlingabout.stamps.data.enums.LoginState
import se.waddlingabout.stamps.navigation.Screen
import se.waddlingabout.stamps.ui.util.LoadingOverlay
import se.waddlingabout.stamps.ui.util.ValidatingInputTextField
import se.waddlingabout.stamps.ui.util.Validator
import se.waddlingabout.stamps.viewmodel.LoginViewModel

/**
 * The login screen
 * [navController] for navigation to signup
 * [loginViewModel] view model for logic
 */
@Composable
fun LoginScreen(
    navController: NavController, loginViewModel: LoginViewModel
) {
    // For releasing focus on button press
    val focusManager = LocalFocusManager.current
    // User input
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    // Field validation
    val passwordValidator = remember { Validator(AccountFieldType.Password).invoke() }
    val usernameValidator = remember { Validator(AccountFieldType.Name).invoke() }
    var isValidUsername by remember { mutableStateOf(true) }
    var isValidPassword by remember { mutableStateOf(true) }
    // Displaying messages depending on server results, also loading screens
    val loginState by loginViewModel.loginState.collectAsState()

    // Launched effect to track validation of fields
    LaunchedEffect(key1 = username, key2 = password) {
        isValidUsername = if (username == "") true else usernameValidator.invoke(username)
        isValidPassword = if (password == "") true else passwordValidator.invoke(password)
        // Remove error messages if we are changing credentials
        if (loginState == LoginState.Error || loginState == LoginState.Failure) {
            loginViewModel.clearLoginState()
        }
    }
    // Content
    Column(
        modifier = Modifier
            .fillMaxSize()

            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Login",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.displayMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (loginState == LoginState.Failure) {
            Text("Invalid credentials", color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(8.dp))
        } else if (loginState == LoginState.Error) {
            Text("Something unexpected happened while logging you in. \nPlease try again")
            Spacer(modifier = Modifier.height(8.dp))
        }

        ValidatingInputTextField(
            input = username,
            label = "Username",
            updateState = { username = it },
            isValid = isValidUsername,
            isPassword = false
        )

        Spacer(modifier = Modifier.height(8.dp))

        ValidatingInputTextField(
            input = password,
            label = "Password",
            updateState = { password = it },
            isValid = isValidPassword,
            isPassword = true
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                loginViewModel.login(username, password)
                focusManager.clearFocus()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = isValidUsername && isValidPassword && username != "" && password != ""
        ) {
            Text("Login")
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = { navController.navigate(Screen.Signup.route) }) {
            Text("Don't have an account? Sign up")
        }
    }

    LoadingOverlay(loginState == LoginState.Loading)
}

