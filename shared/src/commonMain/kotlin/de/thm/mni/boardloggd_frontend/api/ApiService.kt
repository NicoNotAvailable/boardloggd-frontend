package de.thm.mni.boardloggd_frontend.api

import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable

class ApiService {
    private val client = HttpClient {
        install(ContentNegotiation) { json() }
    }

    // diese url klappt nur auf dem emulator, für real testing braucht ihr eure lokale IP, fügt dafür im api folder eine Config.kt ein, sie sollte so aussehen:
    /* object Config {
        const val BASE_URL = "http://192.168.x.x:3000"
        } */
    private val baseUrl = Config.BASE_URL

    suspend fun hello(): String =
        client.get("$baseUrl/").bodyAsText()

    suspend fun getUsers(): List<User> = client.get("$baseUrl/users").body()
}

@Serializable
data class User(val id: Int, val name: String)

