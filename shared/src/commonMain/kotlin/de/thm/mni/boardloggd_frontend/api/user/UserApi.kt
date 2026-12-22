package de.thm.mni.boardloggd_frontend.api.user

import de.thm.mni.boardloggd_frontend.api.ApiClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.forms.append
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException

class UserApi(private val client: ApiClient) {
    private val http = client.http
    private val baseUrl = client.baseUrl

    suspend fun getOwnProfile(): UserGetData = client.authorized { token ->
        http.get("$baseUrl/user/ownProfile") {
            contentType(ContentType.Application.Json)
            bearerAuth(token)
        }.body<UserGetData>()
    }

    suspend fun getEditData(): UserEditData = client.authorized { token ->
        http.get("$baseUrl/user/updateData") {
            contentType(ContentType.Application.Json)
            bearerAuth(token)
        }.body<UserEditData>()
    }

    suspend fun editProfile(data: EditUserData) {
        client.authorized { token ->
            http.patch("$baseUrl/user/profile") {
                contentType(ContentType.Application.Json)
                bearerAuth(token)
                setBody(data)
            }
        }
    }

    suspend fun changePassword(data: ChangePasswordRequest) {
        client.authorized { token ->
            http.patch("$baseUrl/user/password") {
                contentType(ContentType.Application.Json)
                bearerAuth(token)
                setBody(data)
            }
        }
    }

    suspend fun uploadProfilePicture(fileBytes: ByteArray, fileName: String, mimeType: String) {
        client.authorized { token ->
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
                    return@authorized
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
}