package de.thm.mni.boardloggd_frontend.api

import de.thm.mni.boardloggd_frontend.api.auth.AuthApi
import de.thm.mni.boardloggd_frontend.api.auth.AuthState
import de.thm.mni.boardloggd_frontend.api.collection.CollectionApi
import de.thm.mni.boardloggd_frontend.api.collection.CollectionRepository
import de.thm.mni.boardloggd_frontend.api.user.UserApi
import de.thm.mni.boardloggd_frontend.api.user.UserRepository


class ApiContainer(tokenStorage: TokenStorage = TokenStorage()) {
    private val client = ApiClient(Session(tokenStorage))

    val authState = AuthState(AuthApi(client))
    val userRepository = UserRepository(UserApi(client))

    val collectionRepository = CollectionRepository(CollectionApi(client))
}