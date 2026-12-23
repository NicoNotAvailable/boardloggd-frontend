package de.thm.mni.boardloggd_frontend.api.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.ktor.client.plugins.ResponseException

class AuthState(private val api: AuthApi) {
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

    fun onSessionExpired() {
        isLoggedIn = false
    }
}