package se.waddlingabout.stamps

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.compose.StampsTheme
import se.waddlingabout.stamps.data.enums.AuthState
import se.waddlingabout.stamps.navigation.Screen
import se.waddlingabout.stamps.ui.collection.CollectionScreen
import se.waddlingabout.stamps.ui.login.LoginScreen
import se.waddlingabout.stamps.ui.scanner.ScannerScreen
import se.waddlingabout.stamps.ui.signup.SignupScreen
import se.waddlingabout.stamps.ui.user.UserScreen
import se.waddlingabout.stamps.viewmodel.AuthViewModel
import se.waddlingabout.stamps.viewmodel.CollectionViewModel
import se.waddlingabout.stamps.viewmodel.LoginViewModel
import se.waddlingabout.stamps.viewmodel.ScannerViewModel
import se.waddlingabout.stamps.viewmodel.SignupViewModel
import se.waddlingabout.stamps.viewmodel.UserViewModel

/**
 * The UI entry point
 */
class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalGetImage::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Wrapping it all in our theme
            StampsTheme {
                // Wrapping it all in a box so that we don't flash the user with white if we're
                // doing animations in darkmode
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {

                    // Viewmodel with authstate
                    val mainViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
                    val authState by mainViewModel.authState.collectAsState()
                    // Context for the toaster in the launched effect
                    val context = LocalContext.current
                    // Navigation
                    val navController = rememberNavController()

                    // We record any changes in authState, and re-navigate accordingly.
                    // This makes it so that we automatically go between screens such as login and
                    // scanner by just observing the access token in the datastore.
                    // Essentially: This is the bouncer of our app. No token? No entry.
                    LaunchedEffect(authState) {
                        Log.d("LaunchedEffect", "$authState")
                        when (authState) {
                            AuthState.Unauthenticated, AuthState.Expired -> {
                                // Guarding against repeated navigation
                                if (navController.currentDestination?.route != Screen.Login.route) {
                                    navController.navigate(Screen.Login.route) {
                                        // Going to 0 cause we dont want to keep anything
                                        popUpTo(0) {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                    Toast.makeText(
                                        context,
                                        "You were logged out!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }

                            AuthState.Authenticated -> {
                                // Guarding against repeated navigation
                                if (navController.currentDestination?.route in arrayOf(Screen.Login.route, Screen.Signup.route) ) {
                                    navController.navigate(Screen.Scanner.route) {

                                        popUpTo(navController.graph.startDestinationId) {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            }

                            // We're in "init mode" this could be changed to a logo screen
                            else -> {
                                if (navController.currentDestination?.route != Screen.Login.route) {
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(0) {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                    Toast.makeText(
                                        context,
                                        "An unexpected error occured!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }

                    // Animation length
                    val SCREEN_TRANSITION_MILLIS = 420

                    // The navigation host, like a little router.
                    // It says: if we go x route with the navController, we go do y thing here
                    // WARNING: there's a lot of duplicated code here. BUT I couldn't, even
                    // after hours of trial and error,  figure out how to shorten the code in a
                    // enter/exit Transition bracket. For some reason that I can't figure out and no tutorial
                    // will tell me, slideIntoContainer()-type functions wont exist anywhere else than in these brackets...
                    NavHost(navController = navController, startDestination = Screen.Login.route) {
                        composable(Screen.Login.route, enterTransition = {
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.End,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }, exitTransition = {
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.Start,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }, popEnterTransition = {
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.End,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }, popExitTransition = {
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.Start,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }) {
                            val loginViewModel: LoginViewModel =
                                viewModel(factory = LoginViewModel.Factory)
                            LoginScreen(navController, loginViewModel)
                        }
                        composable(Screen.Signup.route, enterTransition = {
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.Start,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }, exitTransition = {
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.End,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }, popEnterTransition = {
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.Start,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }, popExitTransition = {
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.End,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }) {
                            val signupViewModel: SignupViewModel =
                                viewModel(factory = SignupViewModel.Factory)
                            SignupScreen(navController, signupViewModel)
                        }
                        composable(Screen.Scanner.route, enterTransition = {
                            when (initialState.destination.route) {
                                "user" -> slideIntoContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Start,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )

                                else -> slideIntoContainer(
                                    AnimatedContentTransitionScope.SlideDirection.End,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )
                            }
                        }, exitTransition = {
                            when (targetState.destination.route) {
                                "user" -> slideOutOfContainer(
                                    AnimatedContentTransitionScope.SlideDirection.End,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )

                                else -> slideOutOfContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Start,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )
                            }
                        }, popEnterTransition = {
                            when (initialState.destination.route) {
                                "user" -> slideIntoContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Start,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )

                                else -> slideIntoContainer(
                                    AnimatedContentTransitionScope.SlideDirection.End,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )
                            }
                        }, popExitTransition = {
                            when (targetState.destination.route) {
                                "user" -> slideOutOfContainer(
                                    AnimatedContentTransitionScope.SlideDirection.End,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )

                                else -> slideOutOfContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Start,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )
                            }
                        }) {
                            val scannerViewModel: ScannerViewModel =
                                viewModel(factory = ScannerViewModel.Factory)
                            ScannerScreen(navController, scannerViewModel)
                        }
                        composable(Screen.User.route, enterTransition = {
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.End,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }, exitTransition = {
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.Start,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }, popEnterTransition = {
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.End,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }, popExitTransition = {
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.Start,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }) {
                            val userViewModel: UserViewModel =
                                viewModel(factory = UserViewModel.Factory)
                            UserScreen(navController, userViewModel)
                        }
                        composable(Screen.Collection.route, enterTransition = {
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.Start,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }, exitTransition = {
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.End,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }, popEnterTransition = {
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.Start,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }, popExitTransition = {
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.End,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }) {
                            val collectionViewModel: CollectionViewModel =
                                viewModel(factory = CollectionViewModel.Factory)
                            CollectionScreen(navController, collectionViewModel)
                        }
                    }
                }
            }
        }
    }
}