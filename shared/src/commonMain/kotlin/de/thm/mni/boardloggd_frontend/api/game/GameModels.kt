package de.thm.mni.boardloggd_frontend.api.game

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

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
data class SearchGameName(
    @Serializable(with = NumberOrStringSerializer::class)
    @SerialName("BGGId") val BGGId: String,
    val name: String,
    val publishedAt: String,
)

@Serializable
data class ImportedGame(
    val id: String,
    val name: String,
    val imageUrl: String? = null,
    val minPlayerCount: Int = 0,
    val maxPlayerCount: Int = 0,
    val rating: Double = 0.0,
)

fun ImportedGame.toCardDetails() = SearchGameDetails(
    bggId = id,
    name = name,
    imageUrl = imageUrl,
    minPlayerCount = minPlayerCount.toString(),
    maxPlayerCount = maxPlayerCount.toString(),
    rating = ((rating * 10).roundToInt() / 10.0).toString(),
)

@Serializable
data class SearchGameDetails(
    val bggId: String,
    val name: String,
    val imageUrl: String? = null,
    @Serializable(with = NumberOrStringSerializer::class) val minPlayerCount: String,
    @Serializable(with = NumberOrStringSerializer::class) val maxPlayerCount: String,
    @Serializable(with = NumberOrStringSerializer::class) val rating: String,
)