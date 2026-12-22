package de.thm.mni.boardloggd_frontend.data

import de.thm.mni.boardloggd_frontend.api.game.GameData
import de.thm.mni.boardloggd_frontend.api.game.GameSummary
import de.thm.mni.boardloggd_frontend.api.game.SearchGameDetails
import de.thm.mni.boardloggd_frontend.domain.Friend
import de.thm.mni.boardloggd_frontend.domain.FriendActivity
import de.thm.mni.boardloggd_frontend.domain.Game
val sampleGames = listOf(
    GameSummary(
        id = "1",
        name = "Catan",
        imageUrl = "null",
        rating = 4.0,
        maxPlayerCount = 4,
        minPlayerCount = 67
    ),
    GameSummary(
        id = "2",
        name = "Waifu Quartett",
        imageUrl = "null",
        rating = 3.0,
        maxPlayerCount = 2,
        minPlayerCount = 154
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

