package com.fabula.app.core.common

/**
 * Represents the outcome of a domain/repository operation.
 *
 * Use [DomainResult] at the boundary between data and domain layers.
 * Use [UiState] at the boundary between domain and UI layers.
 */
sealed class DomainResult<out T> {
    data class Success<out T>(val data: T) : DomainResult<T>()
    data class Error(
        val message: String,
        val cause: Throwable? = null,
    ) : DomainResult<Nothing>()
}

// ── Ergonomic helpers ────────────────────────────────────────────────────────

inline fun <T> DomainResult<T>.onSuccess(action: (T) -> Unit): DomainResult<T> {
    if (this is DomainResult.Success) action(data)
    return this
}

inline fun <T> DomainResult<T>.onError(
    action: (message: String, cause: Throwable?) -> Unit,
): DomainResult<T> {
    if (this is DomainResult.Error) action(message, cause)
    return this
}

fun <T, R> DomainResult<T>.map(transform: (T) -> R): DomainResult<R> = when (this) {
    is DomainResult.Success -> DomainResult.Success(transform(data))
    is DomainResult.Error -> this
}

fun <T> DomainResult<T>.getOrNull(): T? =
    if (this is DomainResult.Success) data else null

/** Wrap a suspend call that may throw in a [DomainResult], converting exceptions to [DomainResult.Error]. */
suspend fun <T> runCatchingResult(block: suspend () -> T): DomainResult<T> = try {
    DomainResult.Success(block())
} catch (e: Exception) {
    DomainResult.Error(message = e.message ?: "Unknown error", cause = e)
}
