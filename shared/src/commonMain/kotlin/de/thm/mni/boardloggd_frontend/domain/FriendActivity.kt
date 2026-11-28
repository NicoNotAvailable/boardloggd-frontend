package de.thm.mni.boardloggd_frontend.domain

data class FriendActivity(
    val id: String,
    val game: Game,
    val friend: Friend,
    val playerCount: Int,
    val durationMinutes: Int,
    val placement: Int,
)