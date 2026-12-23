package de.thm.mni.boardloggd_frontend.api.game

class GameRepository(private val api: GameApi) {

    suspend fun searchGameByName(name: String): List<SearchGameName> = api.searchGameByName(name)

    suspend fun searchGameDetails(name: String): List<SearchGameDetails> = api.searchGameDetails(name)

    suspend fun findGameByBggId(bggId: String): GameSummary = api.findByBggId(bggId)

    suspend fun getGame(id: String): GameSummary = api.getGame(id)

    suspend fun getAllGenres(): List<GenreData> = api.fetchAllGenres()

    suspend fun getAllTags(): List<TagData> = api.fetchAllTags()

    suspend fun getGamesByPlayerCount(count: Int): List<GameSummary> = api.searchGameByPlayerCount(count)

    suspend fun getGamesByTags(tag: String): List<GameSummary> = api.searchGameByTags(tag)

    suspend fun getGamesByGenre(genre: String): List<GameSummary> = api.searchGameByGenre(genre)

    suspend fun getFullGameDetail(id: String): FullGameDetail = api.findByIdFull(id)
}