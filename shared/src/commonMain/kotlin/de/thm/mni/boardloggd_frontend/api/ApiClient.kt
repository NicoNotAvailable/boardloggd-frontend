package de.thm.mni.boardloggd_frontend.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.setCookie
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class SessionExpiredException : Exception("Session expired, please log in again")

class ApiClient(val session: Session) {
    val http = HttpClient {
        expectSuccess = true
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }
    val baseUrl: String = Config.BASE_URL

    private val refreshMutex = Mutex()

    suspend fun <T> authorized(block: suspend (accessToken: String) -> T): T {
        val usedToken = session.requireAccessToken()
        return try {
            block(usedToken)
        } catch (e: ClientRequestException) {
            if (e.response.status != HttpStatusCode.Unauthorized) throw e
            block(refreshAfterUnauthorized(usedToken))
        }
    }

    suspend fun refreshTokens(): Boolean {
        val stored = session.refreshToken ?: return false
        val response = http.get("$baseUrl/auth/refresh") {
            header(HttpHeaders.Cookie, "refresh_token=$stored")
        }
        session.startFrom(response)
        return true
    }

    private suspend fun refreshAfterUnauthorized(staleToken: String): String =
        refreshMutex.withLock {
            val current = session.accessToken
            if (current != null && current != staleToken) return@withLock current

            try {
                if (!refreshTokens()) {
                    session.expire()
                    throw SessionExpiredException()
                }
                session.requireAccessToken()
            } catch (e: ResponseException) {
                session.expire()
                throw SessionExpiredException()
            }
        }
}

class Session(private val tokenStorage: TokenStorage = TokenStorage()) {
    var accessToken: String? = null
        private set

    val refreshToken: String?
        get() = tokenStorage.refreshToken

    var onExpired: (() -> Unit)? = null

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

    fun expire() {
        clear()
        onExpired?.invoke()
    }
}

@Serializable
data class AccessTokenResponse(@SerialName("access_token") val accessToken: String)