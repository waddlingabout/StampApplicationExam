package se.waddlingabout.stamps.ui.signup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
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
import se.waddlingabout.stamps.data.enums.SignupState
import se.waddlingabout.stamps.navigation.Screen
import se.waddlingabout.stamps.ui.util.LoadingOverlay
import se.waddlingabout.stamps.ui.util.ValidatingInputTextField
import se.waddlingabout.stamps.ui.util.Validator
import se.waddlingabout.stamps.viewmodel.SignupViewModel

/**
 * The login screen
 * [navController] for navigating to signup
 * [signupViewModel] for logic
 */
@Composable
fun SignupScreen(
    navController: NavController,
    signupViewModel: SignupViewModel
) {
    // User inputs
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    // For removing focus on button press
    val focusManager = LocalFocusManager.current

    // Field validation
    val passwordValidator = remember { Validator(AccountFieldType.Password).invoke() }
    val emailValidator = remember { Validator(AccountFieldType.Email).invoke() }
    val usernameValidator = remember { Validator(AccountFieldType.Name).invoke() }
    var isValidUsername by remember { mutableStateOf(true) }
    var isValidEmail by remember { mutableStateOf(true) }
    var isValidPassword by remember { mutableStateOf(true) }

    // Handling error messages etc when signup is pressed
    val signupState by signupViewModel.signupState.collectAsState()

    // Validation
    /**
     * Step 1: Observe keys, if they change, fire the lambda
     * Step 2: Set isValid Booleans
     * Step 3: Remove any old error messages if the user is inputting
     * new information that might make them redundant
     */
    LaunchedEffect(key1 = username, key2 = email, key3 = password) {
        isValidUsername = if (username == "") true else usernameValidator.invoke(username)
        isValidEmail = if (email == "") true else emailValidator.invoke(email)
        isValidPassword = if (password == "") true else passwordValidator.invoke(password)

        if (signupState == SignupState.Error || signupState == SignupState.Failure) {
            signupViewModel.clearSignupState()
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

        Text(text = "Sign Up",color=MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (signupState == SignupState.Failure) {
            Text("Couldn't create an account.", color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(8.dp))
        } else if (signupState == SignupState.Error) {
            Text("Something unexpected happened while creating your account. \nPlease try again")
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
            input = email,
            label = "Email",
            updateState = { email = it },
            isValid = isValidEmail,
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
                signupViewModel.createAccount(username, email, password)
                focusManager.clearFocus()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = isValidUsername && isValidEmail && isValidPassword && username != "" && email != "" && password != ""
        ) {
            Text("Create Account")
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = { navController.navigate(Screen.Login.route) }) {
            Text("Already have an account? Login")
        }
    }

    LoadingOverlay(signupState == SignupState.Loading)
    LoadingOverlay(signupState == SignupState.Success, "Logging you in")
}