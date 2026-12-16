package de.thm.mni.boardloggd_frontend.api.user

import de.thm.mni.boardloggd_frontend.api.ApiClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.utils.io.CancellationException

/** Everything under /user (except registration, see AuthApi). */
class UserApi(private val client: ApiClient) {
    private val http = client.http
    private val baseUrl = client.baseUrl
    private val session = client.session

    suspend fun getOwnProfile(): UserGetData =
        http.get("$baseUrl/user/ownProfile") {
            contentType(ContentType.Application.Json)
            bearerAuth(session.requireAccessToken())
        }.body()

    suspend fun getEditData(): UserEditData =
        http.get("$baseUrl/user/updateData") {
            contentType(ContentType.Application.Json)
            bearerAuth(session.requireAccessToken())
        }.body()

    suspend fun editProfile(data: EditUserData) {
        http.patch("$baseUrl/user/profile") {
            contentType(ContentType.Application.Json)
            bearerAuth(session.requireAccessToken())
            setBody(data)
        }
    }

    suspend fun changePassword(data: ChangePasswordRequest) {
        http.patch("$baseUrl/user/password") {
            contentType(ContentType.Application.Json)
            bearerAuth(session.requireAccessToken())
            setBody(data)
        }
    }

    // UserApi.uploadProfilePicture
    suspend fun uploadProfilePicture(fileBytes: ByteArray, fileName: String, mimeType: String) {
        val token = session.requireAccessToken()
        var attempt = 0
        while (true) {
            try {
                http.submitFormWithBinaryData(
                    url = "$baseUrl/user/profilePicture",
                    formData = formData {
                        append("file", fileBytes, Headers.build {
                            append(HttpHeaders.ContentType, mimeType)
                            append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                        })
                    }
                ) { bearerAuth(token) }
                return
            } catch (e: ResponseException) {
                throw e
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (++attempt > 1) throw e
            }
        }
    }
}