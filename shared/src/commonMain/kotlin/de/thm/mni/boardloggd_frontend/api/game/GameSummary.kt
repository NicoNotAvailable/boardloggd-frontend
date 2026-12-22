package de.thm.mni.boardloggd_frontend.api.game

import kotlinx.serialization.Serializable

@Serializable
data class GameSummary(
    val id: String,
    val name: String,
    val imageUrl: String? = null,
    val minPlayerCount: Int? = null,
    val maxPlayerCount: Int? = null,
    val rating: Double? = null,
)
