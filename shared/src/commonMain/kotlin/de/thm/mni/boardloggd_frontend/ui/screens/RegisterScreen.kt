package de.thm.mni.boardloggd_frontend.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.api.toUserMessage
import kotlinx.coroutines.launch
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import de.thm.mni.boardloggd_frontend.api.auth.AuthState
import de.thm.mni.boardloggd_frontend.api.auth.CreateUserRequest
import de.thm.mni.boardloggd_frontend.ui.components.Input
import de.thm.mni.boardloggd_frontend.ui.components.PrimaryButton
import de.thm.mni.boardloggd_frontend.ui.components.SecondaryButton

@Composable
fun RegisterScreen(auth: AuthState, onRegistered: () -> Unit, onGoToLogin: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var birthday by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordConfirm by remember { mutableStateOf("") }
    var agb by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun validate(): String? = when {
        username.isBlank() || username.length > 20 -> "Username: 1–20 Characters."
        firstName.isBlank() || firstName.length > 50 -> "First Name: 1–50 Characters."
        lastName.isBlank() || lastName.length > 50 -> "Last Name: 1–50 Zeichen."
        !Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").matches(email.trim()) -> "Invalid Email"
        !Regex("^\\d{2}\\.\\d{2}\\.\\d{4}$").matches(birthday.trim()) -> "Please format your Birthday in DD.MM.YYYY."
        password.length < 8 -> "Please make your Password 8 characters long"
        password != passwordConfirm -> "Passwords do not match"
        !agb -> "Please check General Terms & Conditions"
        else -> null
    }

    fun refactorBday(date: String): String {
        val (day, month, year) = date.split(".")
        return "$year-$month-$day"
    }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            "Register",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Please Create an Account to manage your \n" +
                    "favorite Games, to add them to collections,\n" +
                    "log your game session, and much more!",
            Modifier.padding(horizontal = 12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )
    }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Input(
                modifier = Modifier.weight(1f),
                value = firstName,
                onValueChange = { firstName = it },
                placeholder = "First Name"
            )
            Input(
                modifier = Modifier.weight(1f),
                value = lastName,
                onValueChange = { lastName = it },
                placeholder = "Last Name"
            )
        }
        Spacer(Modifier.height(16.dp))

        Input(
            modifier = Modifier,
            value = username,
            onValueChange = { username = it },
            placeholder = "Username"
        )
        Spacer(Modifier.height(16.dp))
        Input(
            modifier = Modifier,
            value = birthday,
            onValueChange = { birthday = it },
            placeholder = "Birthday"
        )
        Spacer(Modifier.height(16.dp))
        Input(
            modifier = Modifier,
            value = email,
            onValueChange = { email = it },
            placeholder = "Email"
        )
        Spacer(Modifier.height(16.dp))
        Input(
            modifier = Modifier,
            value = password,
            onValueChange = { password = it },
            placeholder = "Password",
            type = "password"
        )
        Spacer(Modifier.height(16.dp))
        Input(
            modifier = Modifier,
            value = passwordConfirm,
            onValueChange = { passwordConfirm = it },
            placeholder = "Password",
            type = "password"
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = agb, onCheckedChange = { agb = it })
            Text("Accept General Terms & Conditions")
        }

        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Already have an Account?",
            modifier = Modifier.clickable(
                enabled = true,
                onClick = onGoToLogin
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textDecoration = TextDecoration.Underline,
        )
    }
    Column(
        modifier = Modifier
            .padding(bottom = 48.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PrimaryButton(
            enabled = !loading && email.isNotBlank() && password.isNotBlank(),
            modifier = Modifier.widthIn(min = 180.dp),
            onClick = Button@{
                error = validate()
                if (error != null) return@Button
                loading = true
                scope.launch {
                    try {
                        auth.register(
                            CreateUserRequest(
                                agb = agb,
                                email = email.trim(),
                                username = username.trim(),
                                password = password,
                                passwordConfirm = passwordConfirm,
                                firstName = firstName.trim(),
                                lastName = lastName.trim(),
                                birthday = refactorBday(birthday.trim()),
                            )
                        )
                        onRegistered()
                    } catch (e: Exception) {
                        println("REGISTER FAILED: $e")   // appears in Logcat
                        error = e.toUserMessage()
                    } finally {
                        loading = false
                    }
                }
            },
            label = if (loading) "...." else "Create Account"
        )
    }
}