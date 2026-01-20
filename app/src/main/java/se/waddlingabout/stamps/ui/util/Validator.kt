package se.waddlingabout.stamps.ui.util

import se.waddlingabout.stamps.data.enums.AccountFieldType

/**
 * A class with validators for the different fields of a user's account
 */
class Validator(private val field: AccountFieldType) {

    operator fun invoke(): (String) -> Boolean {
        return { input: String ->
            when (field) {
                AccountFieldType.Name -> validateName(input)
                AccountFieldType.Email -> validateEmail(input)
                AccountFieldType.Password -> validatePassword(input)
                AccountFieldType.Description -> validateDescription()
            }
        }
    }

    private fun validateName(input: String): Boolean {
        return input.length >= 4
    }

    private fun validateEmail(input: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(input).matches()
    }

    private fun validatePassword(input: String): Boolean {
        return input.length >= 8
    }

    private fun validateDescription(): Boolean {
        return true
    }
}