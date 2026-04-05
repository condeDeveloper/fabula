package com.fabula.app.data.repository

import com.fabula.app.core.common.DomainResult
import com.fabula.app.data.local.LocalFallbackStoryGenerator
import com.fabula.app.data.remote.datasource.RemoteStoryDataSource
import com.fabula.app.domain.model.StoryGenerationResult
import com.fabula.app.domain.model.StoryInput
import com.fabula.app.domain.repository.StoryGeneratorRepository
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

class StoryGeneratorRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteStoryDataSource,
    // Injected so Hilt can replace it in tests; never null at runtime.
    private val fallbackGenerator: LocalFallbackStoryGenerator,
) : StoryGeneratorRepository {

    override suspend fun generateStory(input: StoryInput): DomainResult<StoryGenerationResult> =
        try {
            DomainResult.Success(remoteDataSource.generateStory(input))
        } catch (e: UnknownHostException) {
            // Device is offline — produce a fallback story instead of an error.
            useFallback(input)
        } catch (e: SocketTimeoutException) {
            // Network too slow / server unresponsive — use fallback.
            useFallback(input)
        } catch (e: IOException) {
            // Generic connectivity issue — use fallback.
            useFallback(input)
        } catch (e: HttpException) {
            // Server returned an HTTP error; do NOT fall back — report it clearly.
            DomainResult.Error(
                message = httpErrorMessage(e.code()),
                cause   = e,
            )
        } catch (e: SerializationException) {
            DomainResult.Error(
                message = "Resposta inesperada do servidor. Tente novamente.",
                cause   = e,
            )
        } catch (e: IllegalArgumentException) {
            // Fired by DTO or domain model init blocks when the Worker breaks its contract.
            DomainResult.Error(
                message = "Resposta inválida do servidor. Tente novamente.",
                cause   = e,
            )
        } catch (e: Exception) {
            DomainResult.Error(
                message = "Não foi possível criar a história agora. Tente novamente.",
                cause   = e,
            )
        }

    // ── Fallback ──────────────────────────────────────────────────────────────

    /**
     * Generate a story locally using templates.
     * Returns [DomainResult.Error] only if the fallback itself throws,
     * which should never happen in practice.
     */
    private fun useFallback(input: StoryInput): DomainResult<StoryGenerationResult> =
        try {
            DomainResult.Success(fallbackGenerator.generate(input))
        } catch (e: Exception) {
            DomainResult.Error(
                message = "Sem conexão e não foi possível gerar história local. Tente novamente.",
                cause   = e,
            )
        }

    // ── HTTP error messages ───────────────────────────────────────────────────

    private fun httpErrorMessage(code: Int): String = when (code) {
        400          -> "Os dados enviados são inválidos."
        429          -> "Muitas tentativas. Aguarde um momento e tente novamente."
        in 500..599  -> "O servidor está com problemas. Tente novamente em instantes."
        else         -> "Erro de comunicação (código $code). Tente novamente."
    }
}
