package de.thm.mni.boardloggd_frontend.api.collection

class CollectionRepository(private val api: CollectionApi) {

    suspend fun getOwnCollections(): List<CollectionData> = api.getOwnCollections()

    suspend fun getCollection(id: String): CollectionData = api.getCollection(id)

    suspend fun createCollection(name: String): CollectionData = api.createCollection(name.trim())

    suspend fun deleteCollection(id: String) = api.deleteCollection(id)

    suspend fun addGameToCollection(collectionId: String, gameId: String): CollectionData =
        api.addGame(collectionId, gameId.trim())

    suspend fun removeGameFromCollection(collectionId: String, gameId: String): CollectionData =
        api.removeGame(collectionId, gameId)
}