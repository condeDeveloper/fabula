package com.fabula.app.core.common

/**
 * State holder for Compose UI.
 *
 * ViewModels expose `StateFlow<UiState<T>>` and map [DomainResult] to [UiState]
 * via [DomainResult.toUiState].
 */
sealed class UiState<out T> {
    /** No operation has started yet. */
    data object Idle : UiState<Nothing>()

    /** An async operation is in progress. */
    data object Loading : UiState<Nothing>()

    /** The operation completed successfully. */
    data class Success<out T>(val data: T) : UiState<T>()

    /** The operation failed. [message] is safe to show to the user. */
    data class Error(val message: String) : UiState<Nothing>()
}

// ── Convenience properties ───────────────────────────────────────────────────

val <T> UiState<T>.isLoading: Boolean get() = this is UiState.Loading
val <T> UiState<T>.isIdle: Boolean get() = this is UiState.Idle
val <T> UiState<T>.isError: Boolean get() = this is UiState.Error
val <T> UiState<T>.isSuccess: Boolean get() = this is UiState.Success

// ── Bridge from DomainResult ─────────────────────────────────────────────────

fun <T> DomainResult<T>.toUiState(): UiState<T> = when (this) {
    is DomainResult.Success -> UiState.Success(data)
    is DomainResult.Error -> UiState.Error(message)
}
