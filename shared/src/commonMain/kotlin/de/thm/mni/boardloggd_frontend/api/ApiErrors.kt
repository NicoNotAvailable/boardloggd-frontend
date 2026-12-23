package de.thm.mni.boardloggd_frontend.api


import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.request
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

suspend fun Throwable.toUserMessage(conflictMessage: String = "EMail or Username is already taken"): String {
    val http = this as? ResponseException
    if (http != null) {
        println("API ERROR ${http.response.request.method.value} ${http.response.request.url} -> " +
                "${http.response.status} | ${runCatching { http.response.bodyAsText() }.getOrNull()}")
    } else {
        println("API ERROR: ${this::class.simpleName}: $message | cause: ${cause?.message}")
    }
    if (this is UserFacingException) return message.orEmpty()

    if (this is SessionExpiredException) return "Your session expired, please log in again."

    val e = this as? ResponseException
    if (e == null) {
        val type = this::class.simpleName.orEmpty()
        return when {
            this is SerializationException || cause is SerializationException || type.contains("Convert") ->
                "The server answered in an unexpected format"
            type.contains("Timeout") -> "The server took too long to respond"
            else -> "Server is currently not reachable"
        }
    }
    return when (e.response.status.value) {
        400, 403, 404, 422 -> e.serverMessage() ?: "Please check your data!"
        401 -> "Wrong Email or Password"
        409 -> "409 ${e.response.request.method.value} ${e.response.request.url.encodedPath}: ${e.serverMessage() ?: "-"}"
        413 -> "The file is too large"
        else -> "Something went wrong, please try again"
    }
}
class UserFacingException(message: String) : Exception(message)

private suspend fun ResponseException.serverMessage(): String? = runCatching {
    when (val msg = Json.parseToJsonElement(response.bodyAsText()).jsonObject["message"]) {
        is JsonArray -> msg.joinToString("\n") { it.jsonPrimitive.content }
        is JsonPrimitive -> msg.content
        else -> null
    }
}.getOrNull()