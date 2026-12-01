package com.unam.hyrulecompendium.viewmodel

// Tipos de error de red mapeados a strings.xml
enum class NetworkErrorType {
    NO_INTERNET,
    TIMEOUT,
    HTTP_ERROR,
    UNKNOWN
}

// Estado generico de carga para las pantallas
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(
        val errorType: NetworkErrorType,
        val httpCode: Int? = null
    ) : UiState<Nothing>
}

