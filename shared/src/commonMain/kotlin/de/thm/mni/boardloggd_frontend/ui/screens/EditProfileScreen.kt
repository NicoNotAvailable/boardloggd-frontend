package de.thm.mni.boardloggd_frontend.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import de.thm.mni.boardloggd_frontend.api.AuthState
import de.thm.mni.boardloggd_frontend.api.UserGetData
import de.thm.mni.boardloggd_frontend.domain.Game
import de.thm.mni.boardloggd_frontend.ui.components.Input
import de.thm.mni.boardloggd_frontend.ui.components.ProfilePicture
import de.thm.mni.boardloggd_frontend.ui.components.subcomponents.InterestsSelector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import de.thm.mni.boardloggd_frontend.api.EditUserData
import de.thm.mni.boardloggd_frontend.api.UserEditData
import de.thm.mni.boardloggd_frontend.helperScripts.GenerateProfileText
import de.thm.mni.boardloggd_frontend.ui.components.FrontPageItem
import de.thm.mni.boardloggd_frontend.ui.components.FrontPageNav
import kotlinx.coroutines.launch
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import de.thm.mni.boardloggd_frontend.api.ChangePasswordRequest

val editProfileNavItems = listOf(
    FrontPageItem(
        route = "save",
        icon = Icons.Outlined.Save,
        description = "Save Changes"
    ),
    FrontPageItem(
        route = "discard",
        icon = Icons.Outlined.Cancel,
        description = "Discard Changes"
    )
)

@Composable
fun EditProfileScreen(
    auth: AuthState,
    onLoggedOut: () -> Unit,
    onSaveChanges: () -> Unit,
    onDiscard: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var user by remember { mutableStateOf<UserEditData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var isUploadingPicture by remember { mutableStateOf(false) }
    var isChangingPassword by remember { mutableStateOf(false) }

    var username: String by remember { mutableStateOf("") }
    var firstname: String by remember { mutableStateOf("") }
    var lastname: String by remember { mutableStateOf("") }
    var bio: String by remember { mutableStateOf("") }
    var id: String by remember { mutableStateOf("") }

    var showChangePasswordDialog by remember {
        mutableStateOf(false)
    }
    var currentPassword by remember {
        mutableStateOf("")
    }
    var newPassword by remember {
        mutableStateOf("")
    }
    var confirmPassword by remember {
        mutableStateOf("")
    }
    var passwordError by remember {
        mutableStateOf<String?>(null)
    }

    val interests = listOf(
        "Farming",
        "Fighting",
        "Fantasy",
        "Magic",
        "Exploration",
        "Crafting",
        "Trading"
    )


    val imagePicker = rememberFilePickerLauncher(
        type = FileKitType.Image,
        onError = { error ->
            errorMessage = error.message
        }
    ) { file ->
        if (file != null) {
            scope.launch {
                isUploadingPicture = true
                try {
                    val bytes = file.readBytes()
                    auth.uploadProfilePicture(
                        fileBytes = bytes,
                        fileName = file.name,
                        mimeType = when (file.name.substringAfterLast('.', "").lowercase()) {
                            "png" -> "image/png"
                            "webp" -> "image/webp"
                            else -> "image/jpeg"
                        }
                    )
                    user = auth.fetchOwnEditData()
                } catch (e: Exception) {
                    errorMessage = e.message
                } finally {
                    isUploadingPicture = false
                }
            }
        }
    }

    var isSaving by remember { mutableStateOf(false) }
    fun saveProfile() {
        scope.launch {
            isSaving = true
            errorMessage = null

            try {
                if (bio == "No BIO written yet...") {
                    bio = ""
                }
                val request = EditUserData(
                    id = user?.id ?: throw IllegalStateException("User ID is missing"),
                    username = username.trim(),
                    firstName = firstname.trim(),
                    lastName = lastname.trim(),
                    profileText = bio.trim()
                )

                auth.editUserData(request)

                onSaveChanges()

            } catch (e: Exception) {
                errorMessage = e.message ?: "Could not save profile"
            } finally {
                isSaving = false
            }
        }
    }
    fun savePassword(request: ChangePasswordRequest) {
        scope.launch {
            auth.changePassword(request)
        }
    }


    LaunchedEffect(Unit) {
        isLoading = true
        errorMessage = null
        try {
            user = auth.fetchOwnEditData()
        } catch (e: Exception) {
            println("PROFILE FAILED: $e")
            errorMessage = e.message ?: "Profile could not be loaded"
        } finally {
            isLoading = false
            username = user!!.username
            firstname = user!!.firstName
            lastname = user!!.lastName
            id = user!!.id
            if (user!!.profileText == "null") {
                bio = ""
            }
        }
    }

    when {
        isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        errorMessage != null -> Box(
            Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = errorMessage!!,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        }

        else -> {
            Box(
                modifier = Modifier.fillMaxSize().padding(horizontal = 36.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = 16.dp,
                            bottom = 112.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                enabled = !isUploadingPicture
                            ) {
                                imagePicker.launch()
                            },
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ProfilePicture(
                            profilePicture = user?.profilePicture,
                            size = 180.dp,
                            modifier = Modifier
                                .clickable(
                                enabled = !isUploadingPicture
                            ) {
                                imagePicker.launch()
                            }
                        )

                        if (isUploadingPicture) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(40.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))

                    Input(
                        modifier = Modifier,
                        value = username,
                        onValueChange = { username = it },
                        placeholder = "Username"
                    )
                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Input(
                            modifier = Modifier.weight(1f),
                            value = firstname,
                            onValueChange = { firstname = it },
                            placeholder = "First Name"
                        )
                        Input(
                            modifier = Modifier.weight(1f),
                            value = lastname,
                            onValueChange = { lastname = it },
                            placeholder = "Last Name"
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    InterestsSelector(
                        interests = interests,
                        onSelectionChanged = { selected ->
                            println("selected: ${selected}")
                        } //todo: interests are only client sided for now
                    )
                    Spacer(Modifier.height(16.dp))

                    BasicTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                MaterialTheme.colorScheme.surface.copy(0.5f),
                                RoundedCornerShape(40.dp)
                            )
                            .border(
                                2.dp,
                                MaterialTheme.colorScheme.onSurface,
                                RoundedCornerShape(40.dp)
                            ),
                        singleLine = false,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(MaterialTheme.colorScheme.primary),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        decorationBox = { innerTextField ->
                            Row(
                                modifier = Modifier.padding(
                                    start = 20.dp,
                                    end = 20.dp,
                                    top = 12.dp,
                                    bottom = 12.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier.weight(1f).height(164.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    if (bio.isEmpty()) {
                                        Text(
                                            text = "No Bio written yet...",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        }
                    )
                    Column(
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Text(
                            text = "Change Password",
                            modifier = Modifier.clickable {
                                currentPassword = ""
                                newPassword = ""
                                confirmPassword = ""
                                passwordError = null
                                showChangePasswordDialog = true
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textDecoration = TextDecoration.Underline,
                            textAlign = TextAlign.Start
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Log Out",
                            modifier = Modifier.clickable(onClick = {
                                scope.launch { auth.logout(); onLoggedOut() }
                            }),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            textDecoration = TextDecoration.Underline,
                            textAlign = TextAlign.Start
                        )
                        Spacer(Modifier.height(32.dp))
                        Text(
                            text = "Delete Account",
                            modifier = Modifier.clickable(onClick = {
                                scope.launch { auth.logout(); onLoggedOut() }
                            }),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            textDecoration = TextDecoration.Underline,
                            textAlign = TextAlign.Start
                        )
                    }
                }
                FrontPageNav(
                    items = editProfileNavItems,
                    selectedRoute = null,
                    onSelect = { action ->
                        when (action) {
                            "save" -> {
                                if (!isSaving) saveProfile()
                            }

                            "discard" -> onDiscard()
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 24.dp)
                )
            }
        }
    }
    if (showChangePasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                showChangePasswordDialog = false
            },

            title = {
                Text("Change Password")
            },

            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = currentPassword,
                        onValueChange = {
                            currentPassword = it
                            passwordError = null
                        },
                        label = {
                            Text("Current Password")
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            passwordError = null
                        },
                        label = {
                            Text("New Password")
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            passwordError = null
                        },
                        label = {
                            Text("Confirm New Password")
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (passwordError != null) {
                        Text(
                            text = passwordError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        passwordError = when {
                            currentPassword.isBlank() ->
                                "Enter your current password."

                            newPassword.isBlank() ->
                                "Enter a new password."

                            newPassword.length < 8 ->
                                "Password must contain at least 8 characters."

                            newPassword != confirmPassword ->
                                "The new passwords do not match."

                            currentPassword == newPassword ->
                                "Your new password must be different."

                            else -> null
                        }

                        if (passwordError == null) {
                            val request = ChangePasswordRequest(
                                oldPassword = currentPassword.trim(),
                                newPassword = newPassword.trim(),
                                newPasswordConfirm = confirmPassword.trim()
                            )
                            savePassword(request)
                            showChangePasswordDialog = false
                        }
                    }
                ) {
                    Text("Change Password")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showChangePasswordDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}


