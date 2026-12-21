package de.thm.mni.boardloggd_frontend.api


import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

suspend fun Throwable.toUserMessage(): String {
    if (this is SessionExpiredException) return "Your session expired, please log in again."
    val e = this as? ResponseException ?: return "Server is currently not reachable"
    return when (e.response.status.value) {
        400, 403, 404, 422 -> e.serverMessage() ?: "Please check your data!"
        401 -> "Wrong Email or Password"
        409 -> "EMail or Username is already taken"
        413 -> "The file is too large"
        else -> "Something went wrong, please try again"
    }
}

private suspend fun ResponseException.serverMessage(): String? = runCatching {
    when (val msg = Json.parseToJsonElement(response.bodyAsText()).jsonObject["message"]) {
        is JsonArray -> msg.joinToString("\n") { it.jsonPrimitive.content }
        is JsonPrimitive -> msg.content
        else -> null
    }
}.getOrNull()