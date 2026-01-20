package se.waddlingabout.stamps.ui.util

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

/**
 * A textfield that displays [input], with a [label].
 * When the user changes something we call [updateState],
 * [isValid] makes the field error coloured if its false, and [isPassword] makes the input be dots.
 */
@Composable
fun ValidatingInputTextField(
    input: String,
    label: String,
    updateState: (String) -> Unit,
    isValid: Boolean,
    isPassword: Boolean
) {
    OutlinedTextField(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
        value = input,
        onValueChange = updateState,
        label = { Text(label) },
        isError = !isValid,
        supportingText = {
            if (!isValid) {
                if(isPassword){
                    Text("Password Too Short.")
                } else {
                    Text("Incorrect format.")
                }

            }
        },
        visualTransformation = if (isPassword) PasswordVisualTransformation('*') else VisualTransformation.None
    )
}