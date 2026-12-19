package de.thm.mni.boardloggd_frontend.domain

data class FriendActivity(
    val id: Int,
    val game: Game,
    val friend: Friend,
    val playerCount: Int,
    val durationMinutes: Int,
    val placement: Int,
)