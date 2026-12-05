package com.uk04explore.app.viewmodel

sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

fun Throwable.toUserMessage(): String = when (this) {
    is retrofit2.HttpException -> {
        try {
            val body = response()?.errorBody()?.string()
            val json = com.google.gson.Gson().fromJson(body, Map::class.java)
            (json?.get("message") as? String) ?: "Something went wrong (${code()})"
        } catch (e: Exception) {
            "Something went wrong (${code()})"
        }
    }
    is java.io.IOException -> "Can't reach the server. Check your internet connection."
    else -> message ?: "Something went wrong. Please try again."
}
