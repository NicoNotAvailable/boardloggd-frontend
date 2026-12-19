package de.thm.mni.boardloggd_frontend.api.auth

import de.thm.mni.boardloggd_frontend.api.AccessTokenResponse
import de.thm.mni.boardloggd_frontend.api.ApiClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType

class AuthApi(private val client: ApiClient) {
    private val http = client.http
    private val baseUrl = client.baseUrl
    private val session = client.session

    suspend fun restoreSession(): Boolean {
        val stored = session.refreshToken ?: return false
        val res: AccessTokenResponse = http.get("$baseUrl/auth/refresh") {
            header(HttpHeaders.Cookie, "refresh_token=$stored")
        }.body()
        session.updateAccessToken(res.accessToken)
        return true
    }

    suspend fun login(request: LoginUserRequest) {
        val response = http.post("$baseUrl/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        session.startFrom(response)
    }

    suspend fun register(request: CreateUserRequest) {
        val response = http.post("$baseUrl/user") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        session.startFrom(response)
    }

    suspend fun logout() {
        try {
            http.delete("$baseUrl/auth/logout") { bearerAuth(session.accessToken.orEmpty()) }
        } finally {
            session.clear()
        }
    }

    fun clearSession() = session.clear()
}