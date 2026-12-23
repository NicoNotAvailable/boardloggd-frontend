package de.thm.mni.boardloggd_frontend.api.collection

val CollectionData.isSystemCollection: Boolean
    get() = collectionType == CollectionType.OWNED_GAMES ||
            collectionType == CollectionType.FAVORITE_GAMES

data class SplitCollections(
    val owned: CollectionData?,
    val favorites: CollectionData?,
    val custom: List<CollectionData>,
)

fun List<CollectionData>.split(): SplitCollections = SplitCollections(
    owned = firstOrNull { it.collectionType == CollectionType.OWNED_GAMES },
    favorites = firstOrNull { it.collectionType == CollectionType.FAVORITE_GAMES },
    custom = filterNot { it.isSystemCollection },
)