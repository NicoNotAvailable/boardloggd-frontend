package de.thm.mni.boardloggd_frontend.api.collection

import de.thm.mni.boardloggd_frontend.api.game.GameData
import de.thm.mni.boardloggd_frontend.api.game.SearchGameDetails
import kotlinx.serialization.Serializable

@Serializable
data class CreateCollectionData(
    val name: String
)

@Serializable
data class CollectionData(
    val id: String,
    val collectionType: CollectionType,
    val name: String,
    val maxEntries: Int? = null,
    val games: List<SearchGameDetails>,
)

enum class CollectionType {
    FAVORITE_GAMES, OWNED_GAMES, CUSTOM
}