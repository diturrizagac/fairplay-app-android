package com.iturrizaga.fairplay.core.network

sealed class APIError(message: String) : Exception(message) {
    class Unauthorized : APIError("Sesión expirada. Inicia sesión nuevamente.")
    class InvalidPassword : APIError("Contraseña incorrecta.")
    class NotFound : APIError("El recurso no fue encontrado.")
    /** Any rejected request with an error body. [code] is the contract's `error_code`; branch on it, never on the text. */
    class Conflict(message: String, val code: String? = null, val status: Int? = null) : APIError(message)
    class ServerError(code: Int) : APIError("Error del servidor ($code).")
    class NetworkFailure(cause: Exception) : APIError(cause.message ?: "Error de red.")
    class DecodingFailed : APIError("Error al procesar la respuesta del servidor.")
}

fun Throwable.isOffline(): Boolean = this is java.io.IOException || this is APIError.NetworkFailure
