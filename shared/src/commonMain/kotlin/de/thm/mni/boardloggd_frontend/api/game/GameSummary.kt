package de.thm.mni.boardloggd_frontend.api.game

import kotlinx.serialization.Serializable

@Serializable
data class GameSummary(
    val id: String,
    val name: String,
    val imageUrl: String? = null,
    val minPlayerCount: Int = 0,
    val maxPlayerCount: Int = 0,
    val rating: Double = 0.0,
)
