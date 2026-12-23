package de.thm.mni.boardloggd_frontend.api.game

import de.thm.mni.boardloggd_frontend.api.ApiClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.forms.append
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException

class GameApi(private val client: ApiClient) {
    private val http = client.http
    private val baseUrl = client.baseUrl

    suspend fun searchGameByName(name: String): List<SearchGameName> = client.authorized { token ->
        http.get("$baseUrl/BGG") {
            parameter("name", name)
            bearerAuth(token)
        }.body()
    }

    suspend fun getGame(id: String): GameSummary = client.authorized { token ->
        http.get("$baseUrl/games/$id") { bearerAuth(token) }.body<GameSummary>()
    }

    suspend fun findByBggId(bggId: String): GameSummary = client.authorized { token ->
        http.get("$baseUrl/games/bgg/$bggId") {
            bearerAuth(token)
        }.body<GameSummary>()
    }
    suspend fun findByIdFull(id: String): FullGameDetail = client.authorized { token ->
        http.get("$baseUrl/games/$id") {
            bearerAuth(token)
        }.body<FullGameDetail>()
    }

    suspend fun searchGameDetails(name: String): List<SearchGameDetails> = client.authorized { token ->
        http.get("$baseUrl/BGG/details") {
            parameter("name", name)
            bearerAuth(token)
        }.body()
    }

    suspend fun fetchAllGenres(): List<GenreData> = client.authorized { token ->
        http.get("$baseUrl/filters/genres"){
            bearerAuth(token)
        }.body()
    }

    suspend fun fetchAllTags(): List<TagData> = client.authorized { token ->
        http.get("$baseUrl/filters/tags"){
            bearerAuth(token)
        }.body()
    }

    suspend fun searchGameByPlayerCount(count: Int): List<GameSummary> = client.authorized { token ->
        http.get("$baseUrl/games/playercount/${count.toString()}"){
            bearerAuth(token)
        }.body()
    }

    suspend fun searchGameByGenre(genre: String): List<GameSummary> = client.authorized { token ->
        http.get("$baseUrl/games/genre/$genre"){
            bearerAuth(token)
        }.body()
    }

    suspend fun searchGameByTags(tags: String): List<GameSummary> = client.authorized { token ->
        http.get("$baseUrl/games/tag/$tags"){
            bearerAuth(token)
        }.body()
    }
}