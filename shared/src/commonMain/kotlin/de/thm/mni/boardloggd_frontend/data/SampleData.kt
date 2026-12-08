package de.thm.mni.boardloggd_frontend.data

import de.thm.mni.boardloggd_frontend.domain.Friend
import de.thm.mni.boardloggd_frontend.domain.FriendActivity
import de.thm.mni.boardloggd_frontend.domain.Game
val sampleGames = listOf(
    Game(
        id = 1,
        name = "Catan",
        coverUrl = null,
        rating = 4,
        playedGames = 50,
        playerAmount = 200,
    ),
    Game(
        id = 2,
        name = "Waifu Quartett",
        coverUrl = null,
        rating = 5,
        playedGames = 500,
        playerAmount = 2000,
    ),
)

val sampleActivities = listOf(
    FriendActivity(
        id = 1,
        game = sampleGames[0],
        friend = Friend(id = 1, name = "Alex Mutig", avatarUrl = null),
        playerCount = 5,
        durationMinutes = 120,
        placement = 3,
    ),
    FriendActivity(
        id = 2,
        game = sampleGames[1],
        friend = Friend(id = 1, name = "Alex Mutig", avatarUrl = null),
        playerCount = 6,
        durationMinutes = 1200,
        placement = 1,
    ),
)

