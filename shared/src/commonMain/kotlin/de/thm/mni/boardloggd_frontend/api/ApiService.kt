package de.thm.mni.boardloggd_frontend.api

import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.http.contentType
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpHeaders
import io.ktor.http.setCookie
import io.ktor.client.request.header
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.http.Headers
import io.ktor.http.contentType
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.append


class ApiService(private val tokenStorage: TokenStorage = TokenStorage()) {
    private val client = HttpClient {
        expectSuccess = true
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }
    private val baseUrl = Config.BASE_URL

    var accessToken: String? = null
        private set


    suspend fun restoreSession(): Boolean {
        val stored = tokenStorage.refreshToken ?: return false
        val res: AccessTokenResponse = client.get("$baseUrl/auth/refresh") {
            header(HttpHeaders.Cookie, "refresh_token=$stored")
        }.body()
        accessToken = res.accessToken
        return true
    }

    suspend fun login(request: LoginUserRequest) {
        val response = client.post("$baseUrl/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        saveSession(response)
    }

    suspend fun register(request: CreateUserRequest) {
        val response = client.post("$baseUrl/user") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        saveSession(response)
    }

    suspend fun logout() {
        try {
            client.delete("$baseUrl/auth/logout") { bearerAuth(accessToken ?: "") }
        } finally {
            clearSession()
        }
    }

    suspend fun getOwnProfile(): UserGetData {
        val token = accessToken ?: throw IllegalStateException("User is not logged in")
        return client.get("$baseUrl/user/ownProfile") {
            contentType(ContentType.Application.Json)
            bearerAuth(token)
        }.body()
    }

    suspend fun getEditData(): UserEditData {
        val token = accessToken ?: throw IllegalStateException("User is not logged in")
        return client.get("$baseUrl/user/updateData") {
            contentType(ContentType.Application.Json)
            bearerAuth(token)
        }.body()
    }

    suspend fun uploadProfilePicture(
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String
    ) {
        val token = accessToken
            ?: throw IllegalStateException("User is not logged in")

        client.submitFormWithBinaryData(
            url = "$baseUrl/user/profilePicture",
            formData = formData {
                append(
                    "file",
                    fileBytes,
                    Headers.build {
                        append(HttpHeaders.ContentType, mimeType)
                        append(
                            HttpHeaders.ContentDisposition,
                            "filename=\"$fileName\""
                        )
                    }
                )
            }
        ) {
            bearerAuth(token)
        }
    }

    suspend fun editProfileData(data: EditUserData) {
        val token = accessToken ?: throw IllegalStateException("User is not logged in")
        client.patch("$baseUrl/user/profile") {
            contentType(ContentType.Application.Json)
            bearerAuth(token)
            setBody(data)
        }
    }

    suspend fun changePassword(data: ChangePasswordRequest) {
        val token = accessToken ?: throw IllegalStateException("User is not logged in")
        client.patch("$baseUrl/user/password") {
            contentType(ContentType.Application.Json)
            bearerAuth(token)
            setBody(data)
        }
    }

    fun clearSession() {
        accessToken = null
        tokenStorage.refreshToken = null
    }

    private suspend fun saveSession(response: HttpResponse) {
        accessToken = response.body<AccessTokenResponse>().accessToken
        response.setCookie()
            .firstOrNull { it.name == "refresh_token" }
            ?.let { tokenStorage.refreshToken = it.value }
    }
}

// we should split this probably soon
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
@Serializable
data class ChangePasswordRequest(
    val oldPassword: String,
    val newPassword: String,
    val newPasswordConfirm: String,
)


@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegisterRequest(val username: String, val email: String, val password: String)

@Serializable
data class AccessTokenResponse(@SerialName("access_token") val accessToken: String)
