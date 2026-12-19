package de.thm.mni.boardloggd_frontend.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.api.auth.AuthState
import de.thm.mni.boardloggd_frontend.api.auth.LoginUserRequest
import de.thm.mni.boardloggd_frontend.api.toUserMessage
import de.thm.mni.boardloggd_frontend.ui.components.Input
import de.thm.mni.boardloggd_frontend.ui.components.PrimaryButton
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(auth: AuthState, onLoggedIn: () -> Unit, onGoToRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text("Login",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text("Please login into your Account",
            Modifier.padding(horizontal = 12.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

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
        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(16.dp))
        Text("No Account yet?",
            modifier = Modifier.clickable(
                enabled = true,
                onClick = onGoToRegister
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textDecoration = TextDecoration.Underline
        )
        Spacer(Modifier.height(12.dp))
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
            onClick = {
                loading = true; error = null
                scope.launch {
                    try {
                        auth.login(
                            LoginUserRequest(
                                email = email.trim(),
                                password = password.trim(),
                            )
                        )
                        onLoggedIn()
                    } catch (e: Exception) {
                        error = e.toUserMessage()
                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier.widthIn(min = 180.dp),
            label = if (loading) "..." else "Log In"
        )
    }
}