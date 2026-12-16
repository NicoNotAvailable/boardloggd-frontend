package de.thm.mni.boardloggd_frontend.api.auth

import kotlinx.serialization.Serializable

@Serializable
data class CreateUserRequest(
    val agb: Boolean,
    val email: String,
    val username: String,
    val password: String,
    val passwordConfirm: String,
    val firstName: String,
    val lastName: String,
    val birthday: String,
)

@Serializable
data class LoginUserRequest(
    val email: String,
    val password: String,
)