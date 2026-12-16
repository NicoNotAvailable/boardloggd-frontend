package de.thm.mni.boardloggd_frontend.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.statement.HttpResponse
import io.ktor.http.setCookie
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json


class ApiClient(val session: Session) {
    val http = HttpClient {
        expectSuccess = true
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }
    val baseUrl: String = Config.BASE_URL
}

class Session(private val tokenStorage: TokenStorage = TokenStorage()) {
    var accessToken: String? = null
        private set

    val refreshToken: String?
        get() = tokenStorage.refreshToken

    fun requireAccessToken(): String =
        accessToken ?: throw IllegalStateException("User is not logged in")

    fun updateAccessToken(token: String) {
        accessToken = token
    }

    suspend fun startFrom(response: HttpResponse) {
        accessToken = response.body<AccessTokenResponse>().accessToken
        response.setCookie()
            .firstOrNull { it.name == "refresh_token" }
            ?.let { tokenStorage.refreshToken = it.value }
    }

    fun clear() {
        accessToken = null
        tokenStorage.refreshToken = null
    }
}

@Serializable
data class AccessTokenResponse(@SerialName("access_token") val accessToken: String)