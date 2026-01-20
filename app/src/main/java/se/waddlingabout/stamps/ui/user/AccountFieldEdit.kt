package se.waddlingabout.stamps.ui.user

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import se.waddlingabout.stamps.data.enums.AccountFieldType
import se.waddlingabout.stamps.ui.util.ValidatingInputTextField
import se.waddlingabout.stamps.ui.util.Validator

/**
 * This is a row that changes its visuals, switching between an edit mode and a view mode.
 * The [field] tells the row about what we're editing, [placeholder] is the "default" value, such
 * as a users real username. When validation is passed and user presses the save button
 * [saveChanges] is called.
 */
@Composable
fun AccountFieldEdit (
    field: AccountFieldType,
    placeholder: String,
    saveChanges: (AccountFieldType, String) -> Unit
)
{

    val label = when (field) {
        AccountFieldType.Name -> "Name"
        AccountFieldType.Email -> "Email"
        AccountFieldType.Description -> "Description"
        AccountFieldType.Password -> "Password"
    }

    var text by remember { mutableStateOf(placeholder) }

    val validator = remember(field) { Validator(field).invoke() }

    var isValid by remember { mutableStateOf(false) }

    LaunchedEffect (key1 = text) {
        isValid = validator(text)
    }

    var isEditing by remember { mutableStateOf(false) }

    Row{
        Column (modifier = Modifier.fillMaxWidth(0.8f)){
            if (isEditing) {
                ValidatingInputTextField(
                    input = text,
                    label = label,
                    updateState = {input -> text = input},
                    isValid = isValid,
                    isPassword = field == AccountFieldType.Password

                )
            } else {
                Text( color = MaterialTheme.colorScheme.onSurface,text = label.uppercase())
                Spacer( modifier = Modifier.height(16.dp))
                Text(color = MaterialTheme.colorScheme.onSurface, text = placeholder, modifier = Modifier
                    .fillMaxWidth())
            }
        }

        Column{

            if (isEditing) {
                IconButton(
                    onClick = {
                        saveChanges(field, text)
                        isEditing = false
                    },
                    enabled = isValid
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Save"
                    )
                }


                IconButton(onClick = {
                    isEditing = false
                }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cancel",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            } else {
                IconButton(onClick = {
                    text = if (field == AccountFieldType.Password) "" else placeholder
                    isEditing = true
                }){
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

    }
    Spacer(modifier = Modifier.height(8.dp))
    HorizontalDivider()
    Spacer(modifier = Modifier.height(8.dp))

}