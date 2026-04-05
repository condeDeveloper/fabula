package com.fabula.app.data.remote.dto

import com.fabula.app.domain.model.MagicWord
import com.fabula.app.domain.model.StoryConstants
import com.fabula.app.domain.model.StoryGenerationResult
import kotlinx.serialization.Serializable

// ── Worker response contract ──────────────────────────────────────────────────
//
// The Worker serialises with JSON.stringify, so all keys are camelCase:
//
// {
//   "title":      "O Pequeno Dragão Corajoso",
//   "story":      "Era uma vez…",
//   "magicWords": [
//     { "word": "reluzente", "meaning": "que brilha com uma luz suave" },
//     { "word": "aconchego", "meaning": "sensação de calor e conforto"  },
//     { "word": "sussurro",  "meaning": "voz bem baixinha, quase inaudível" }
//   ]
// }
//
// The init block enforces the contract at deserialization time; any violation
// surfaces as IllegalArgumentException → caught by StoryGeneratorRepositoryImpl.

@Serializable
data class StoryResponseDto(
    val title: String,
    val story: String,
    val magicWords: List<MagicWordDto>,   // camelCase — matches Worker JSON.stringify output
) {
    init {
        require(title.isNotBlank()) {
            "Worker contract violation: 'title' must not be blank"
        }
        require(story.isNotBlank()) {
            "Worker contract violation: 'story' must not be blank"
        }
        require(magicWords.size == StoryConstants.MAGIC_WORD_COUNT) {
            "Worker contract violation: 'magicWords' must have exactly " +
                "${StoryConstants.MAGIC_WORD_COUNT} items (got ${magicWords.size})"
        }
    }
}

@Serializable
data class MagicWordDto(
    val word: String,
    val meaning: String,
)

// ── Mapper: DTO → domain ──────────────────────────────────────────────────────

fun StoryResponseDto.toDomain(): StoryGenerationResult =
    StoryGenerationResult(
        title    = title.trim().take(StoryConstants.MAX_TITLE_LENGTH),
        content  = story.trim().take(StoryConstants.MAX_CONTENT_LENGTH),
        magicWords = magicWords.map { dto ->
            MagicWord(word = dto.word.trim(), meaning = dto.meaning.trim())
        },
    )
