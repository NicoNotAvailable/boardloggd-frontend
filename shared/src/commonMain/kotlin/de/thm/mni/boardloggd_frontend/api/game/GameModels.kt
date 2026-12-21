package de.thm.mni.boardloggd_frontend.api.game

import kotlinx.serialization.Serializable

@Serializable
data class GameData (
    val id: String,
    val name: String,
    val imageUrl: String? = null,
    val description: String,
    val playerCount: Int,
    val publisher: String,
    val genre: String, //todo yea this needs to change
    val tag: String, //todo this as well
    val rating: Int,
    val playedGames: String,
    val playerAmount: String,
)

@Serializable
data class SearchGameName (
    val BGGId: String,
    val name: String,
    val publishedAt: String,
)

@Serializable
data class SearchGameDetails (
    val bggId: String,
    val name: String,
    val imageUrl: String,
    val minPlayerCount: String,
    val maxPlayerCount: String,
    val rating: String,
)