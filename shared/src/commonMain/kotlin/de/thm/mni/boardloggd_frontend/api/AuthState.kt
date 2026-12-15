package de.thm.mni.boardloggd_frontend.api

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import de.thm.mni.boardloggd_frontend.domain.Game
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class AuthState(private val api: ApiService) {
    var isLoggedIn by mutableStateOf(false)
        private set
    var isRestoring by mutableStateOf(true)
        private set

    suspend fun restoreSession() {
        try {
            isLoggedIn = api.restoreSession()
        } catch (e: ResponseException) {
            api.clearSession()
            isLoggedIn = false
        } catch (e: Exception) {
            isLoggedIn = false
        } finally {
            isRestoring = false
        }
    }

    suspend fun login(request: LoginUserRequest) {
        api.login(request)
        isLoggedIn = true
    }

    suspend fun register(request: CreateUserRequest) {
        api.register(request)
        isLoggedIn = true
    }

    suspend fun logout() {
        runCatching { api.logout() }
        isLoggedIn = false
    }

    suspend fun fetchOwnProfile(): UserGetData {
        return api.getOwnProfile()
    }

    suspend fun fetchOwnEditData(): UserEditData {
        return api.getEditData()
    }

    suspend fun editUserData(request: EditUserData) {
        api.editProfileData(request)
    }

    suspend fun uploadProfilePicture(
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String
    ) {
        api.uploadProfilePicture(fileBytes, fileName, mimeType)
    }

    suspend fun changePassword(request: ChangePasswordRequest) {
        api.changePassword(request)
    }

    suspend fun fetchFavGames(): List<Game> {
        return emptyList() //todo
    }
}

suspend fun Throwable.toUserMessage(): String {
    val e = this as? ResponseException ?: return "Server is currently not reachable"
    return when (e.response.status.value) {
        400 -> e.serverMessage() ?: "Please check your data!"
        401 -> "Wrong Email or Password"
        409 -> "EMail or Username is already taken"
        else -> "Something went wrong, please try again"
    }
}

private suspend fun ResponseException.serverMessage(): String? = runCatching {
    when (val msg = Json.parseToJsonElement(response.bodyAsText()).jsonObject["message"]) {
        is JsonArray -> msg.joinToString("\n") { it.jsonPrimitive.content }
        is JsonPrimitive -> msg.content
        else -> null
    }
}.getOrNull()