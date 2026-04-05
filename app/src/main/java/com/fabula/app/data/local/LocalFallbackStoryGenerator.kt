package com.fabula.app.data.local

import com.fabula.app.domain.model.MagicWord
import com.fabula.app.domain.model.StoryConstants
import com.fabula.app.domain.model.StoryGenerationResult
import com.fabula.app.domain.model.StoryInput
import javax.inject.Inject

/**
 * Template-based fallback story generator.
 *
 * Used automatically when the remote AI backend is unreachable (no network,
 * timeout, etc.). Stories are simple and predictable — not AI-generated —
 * but satisfy the full [StoryGenerationResult] contract so the rest of the
 * app works identically regardless of which path produced the story.
 *
 * IMPORTANT: this class must never be shown as "AI-powered" in the UI.
 * It exists purely to keep the app functional offline.
 */
class LocalFallbackStoryGenerator @Inject constructor() {

    fun generate(input: StoryInput): StoryGenerationResult {
        val name  = input.protagonistName.trim().ifBlank { "Amigo" }
        val theme = input.theme.trim().ifBlank { "aventuras mágicas" }

        val title   = buildTitle(name, theme)
        val content = buildStory(name, theme, input.age)

        return StoryGenerationResult(
            title      = title.take(StoryConstants.MAX_TITLE_LENGTH),
            content    = content.take(StoryConstants.MAX_CONTENT_LENGTH),
            magicWords = defaultMagicWords(),
        )
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private fun buildTitle(name: String, theme: String): String =
        "A Aventura de $name e ${theme.replaceFirstChar { it.uppercase() }}"

    private fun buildStory(name: String, theme: String, age: Int): String {
        val greeting = if (age <= 4) "pequenino" else "corajoso"
        return """
Era uma vez $name, uma criança $greeting cheia de imaginação e alegria.

Certo dia, $name decidiu embarcar numa grande aventura cheia de $theme.
Com um sorriso no rosto e o coração aberto, $name foi explorando cada cantinho desse mundo novo.

No caminho, $name encontrou desafios que pareciam difíceis. Mas $name respirou fundo, pensou bem e percebeu que toda dificuldade tem uma solução quando usamos nossa criatividade.

Com gentileza e coragem, $name fez novos amigos e descobriu coisas incríveis sobre $theme. Cada passo da jornada trouxe um novo aprendizado.

Ao cair da tarde, com o coração cheio de alegria, $name voltou para casa. Deitou na cama, fechou os olhinhos e sorriu, pois sabia que amanhã haveria uma nova aventura esperando.

Boa noite, $name. Que seus sonhos sejam tão bonitos quanto a história de hoje.
        """.trimIndent()
    }

    /** Three simple magic words with child-friendly explanations (always exactly 3). */
    private fun defaultMagicWords(): List<MagicWord> = listOf(
        MagicWord(
            word    = "Coragem",
            meaning = "a força de seguir em frente mesmo quando temos medo",
        ),
        MagicWord(
            word    = "Gentileza",
            meaning = "tratar todas as pessoas e animais com carinho e respeito",
        ),
        MagicWord(
            word    = "Imaginação",
            meaning = "o poder de criar coisas novas e incríveis dentro da nossa mente",
        ),
    )
}
