package de.thm.mni.boardloggd_frontend.data

import de.thm.mni.boardloggd_frontend.domain.Friend
import de.thm.mni.boardloggd_frontend.domain.FriendActivity
import de.thm.mni.boardloggd_frontend.domain.Game

val sampleActivities = List(3) { i ->
    FriendActivity(
        id = "$i",
        game = Game(id = "catan", name = "Catan", coverUrl = null),
        friend = Friend(id = "alex", name = "Alex Mutig", avatarUrl = null),
        playerCount = 5,
        durationMinutes = 120,
        placement = 3,
    )
}