package de.thm.mni.boardloggd_frontend.api.game

class GameRepository(private val api: GameApi) {

    suspend fun searchGameByName(name: String): List<SearchGameName> = api.searchGameByName(name)

    suspend fun searchGameDetails(name: String): List<SearchGameDetails> = api.searchGameDetails(name)
}