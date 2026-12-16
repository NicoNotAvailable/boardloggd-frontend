package de.thm.mni.boardloggd_frontend.api.user

import kotlinx.serialization.Serializable

@Serializable
data class UserGetData(
    val id: String,
    val isUser: Boolean,
    val firstName: String,
    val username: String,
    val profilePicture: String? = null,
    val profileText: String? = null,
)

@Serializable
data class UserEditData(
    val id: String,
    val lastName: String,
    val firstName: String,
    val username: String,
    val profilePicture: String? = null,
    val profileText: String? = null,
)

@Serializable
data class EditUserData(
    val id: String,
    val lastName: String,
    val firstName: String,
    val username: String,
    val profileText: String? = null,
)

@Serializable
data class ChangePasswordRequest(
    val oldPassword: String,
    val newPassword: String,
    val newPasswordConfirm: String,
)