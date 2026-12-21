package de.thm.mni.boardloggd_frontend.api.collection

import de.thm.mni.boardloggd_frontend.api.ApiClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable

class CollectionApi(private val client: ApiClient) {
    private val http = client.http
    private val baseUrl = client.baseUrl
    private val session = client.session

    suspend fun getOwnCollections(): List<CollectionData> =
        http.get("$baseUrl/collections") {
            bearerAuth(session.requireAccessToken())
        }.body()

    suspend fun getCollection(id: String): CollectionData =
        http.get("$baseUrl/collections/$id") {
            bearerAuth(session.requireAccessToken())
        }.body()

    suspend fun createCollection(name: String): CollectionData =
        http.post("$baseUrl/collections") {
            contentType(ContentType.Application.Json)
            bearerAuth(session.requireAccessToken())
            setBody(CreateCollectionRequest(name))
        }.body()

    suspend fun deleteCollection(id: String) {
        http.delete("$baseUrl/collections/$id") {
            bearerAuth(session.requireAccessToken())
        }
    }

    suspend fun addGame(collectionId: String, gameId: String): CollectionData =
        http.post("$baseUrl/collections/$collectionId/games/$gameId") {
            bearerAuth(session.requireAccessToken())
        }.body()

    suspend fun removeGame(collectionId: String, gameId: String): CollectionData =
        http.delete("$baseUrl/collections/$collectionId/games/$gameId") {
            bearerAuth(session.requireAccessToken())
        }.body()
}

@Serializable
data class CreateCollectionRequest(val name: String)