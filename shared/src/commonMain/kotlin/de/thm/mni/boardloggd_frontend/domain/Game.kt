package de.thm.mni.boardloggd_frontend.domain

data class Game(
    val id: Int,
    val name: String,
    val coverUrl: String?,
    val rating: Int?,
    val playedGames: Int?,
    val playerAmount: Int?,
)