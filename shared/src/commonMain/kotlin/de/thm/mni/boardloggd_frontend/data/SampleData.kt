package de.thm.mni.boardloggd_frontend.data

import de.thm.mni.boardloggd_frontend.api.game.GameData
import de.thm.mni.boardloggd_frontend.domain.Friend
import de.thm.mni.boardloggd_frontend.domain.FriendActivity
import de.thm.mni.boardloggd_frontend.domain.Game
val sampleGames = listOf(
    GameData(
        id = "1",
        name = "Catan",
        imageUrl = null,
        description = "Peak Game",
        rating = 4,
        playerCount = 4,
        genre = "Farming",
        tag = "Gay",
        publisher = "Gay Inc",
        playedGames = "134",
        playerAmount = "67"
    ),
    GameData(
        id = "2",
        name = "Waifu Quartett",
        imageUrl = null,
        description = "Peakeres Game",
        rating = 3,
        playerCount = 2,
        genre = "Collectors",
        tag = "Gay",
        publisher = "Gay Inc",
        playedGames = "69",
        playerAmount = "154"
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

