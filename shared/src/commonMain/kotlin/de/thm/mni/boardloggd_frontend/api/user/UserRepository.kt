package de.thm.mni.boardloggd_frontend.api.user

import de.thm.mni.boardloggd_frontend.domain.Game


class UserRepository(private val api: UserApi) {

    suspend fun fetchOwnProfile(): UserGetData = api.getOwnProfile()

    suspend fun fetchOwnEditData(): UserEditData = api.getEditData()

    suspend fun editUserData(request: EditUserData) = api.editProfile(request)

    suspend fun changePassword(request: ChangePasswordRequest) = api.changePassword(request)

    suspend fun uploadProfilePicture(fileBytes: ByteArray, fileName: String, mimeType: String) =
        api.uploadProfilePicture(fileBytes, fileName, mimeType)

    suspend fun fetchFavGames(): List<Game> {
        return emptyList() //todo
    }
}