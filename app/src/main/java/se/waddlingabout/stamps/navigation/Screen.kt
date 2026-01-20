package se.waddlingabout.stamps.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Signup : Screen("signup")
    data object Scanner : Screen("scanner")
    data object User : Screen("user")
    data object Collection : Screen("collection")
}