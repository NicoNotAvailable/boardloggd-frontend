package de.thm.mni.boardloggd_frontend.domain

import de.thm.mni.boardloggd_frontend.api.game.GameData

data class FriendActivity(
    val id: Int,
    val game: GameData,
    val friend: Friend,
    val playerCount: Int,
    val durationMinutes: Int,
    val placement: Int,
)