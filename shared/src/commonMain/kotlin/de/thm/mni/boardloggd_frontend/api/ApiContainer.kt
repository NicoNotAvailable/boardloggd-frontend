package de.thm.mni.boardloggd_frontend.api

import de.thm.mni.boardloggd_frontend.api.auth.AuthApi
import de.thm.mni.boardloggd_frontend.api.auth.AuthState
import de.thm.mni.boardloggd_frontend.api.collection.CollectionApi
import de.thm.mni.boardloggd_frontend.api.collection.CollectionRepository
import de.thm.mni.boardloggd_frontend.api.game.GameApi
import de.thm.mni.boardloggd_frontend.api.game.GameRepository
import de.thm.mni.boardloggd_frontend.api.user.UserApi
import de.thm.mni.boardloggd_frontend.api.user.UserRepository

class ApiContainer(tokenStorage: TokenStorage = TokenStorage()) {
    private val session = Session(tokenStorage)
    private val client = ApiClient(session)

    val authState = AuthState(AuthApi(client)).also { auth ->
        session.onExpired = { auth.onSessionExpired() }
    }
    val userRepository = UserRepository(UserApi(client))
    val collectionRepository = CollectionRepository(CollectionApi(client))

    val gameRepository = GameRepository(GameApi(client))
}