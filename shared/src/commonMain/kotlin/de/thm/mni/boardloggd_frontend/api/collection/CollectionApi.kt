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

    suspend fun getOwnCollections(): List<CollectionData> = client.authorized { token ->
        http.get("$baseUrl/collections") { bearerAuth(token) }.body<List<CollectionData>>()
    }

    suspend fun getCollection(id: String): CollectionData = client.authorized { token ->
        http.get("$baseUrl/collections/$id") { bearerAuth(token) }.body<CollectionData>()
    }

    suspend fun createCollection(name: String): CollectionData = client.authorized { token ->
        http.post("$baseUrl/collections") {
            contentType(ContentType.Application.Json)
            bearerAuth(token)
            setBody(CreateCollectionRequest(name))
        }.body<CollectionData>()
    }

    suspend fun deleteCollection(id: String) {
        client.authorized { token ->
            http.delete("$baseUrl/collections/$id") { bearerAuth(token) }
        }
    }

    suspend fun addGame(collectionId: String, gameId: String): CollectionData = client.authorized { token ->
        http.post("$baseUrl/collections/$collectionId/games/$gameId") {
            bearerAuth(token)
        }.body<CollectionData>()
    }

    suspend fun removeGame(collectionId: String, gameId: String): CollectionData = client.authorized { token ->
        http.delete("$baseUrl/collections/$collectionId/games/$gameId") {
            bearerAuth(token)
        }.body<CollectionData>()
    }
}

@Serializable
data class CreateCollectionRequest(val name: String)