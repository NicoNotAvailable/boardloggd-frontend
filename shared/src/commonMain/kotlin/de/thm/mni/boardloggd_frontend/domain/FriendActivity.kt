package de.thm.mni.boardloggd_frontend.domain

import de.thm.mni.boardloggd_frontend.api.game.GameData
import de.thm.mni.boardloggd_frontend.api.game.SearchGameDetails

data class FriendActivity(
    val id: Int,
    val game: SearchGameDetails,
    val friend: Friend,
    val playerCount: Int,
    val durationMinutes: Int,
    val placement: Int,
)