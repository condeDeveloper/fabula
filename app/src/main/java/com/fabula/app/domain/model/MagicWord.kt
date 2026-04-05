package com.fabula.app.domain.model

/**
 * A vocabulary word embedded in a story, paired with a child-friendly definition.
 * Every [Story] contains exactly [StoryConstants.MAGIC_WORD_COUNT] of these.
 */
data class MagicWord(
    val word: String,
    val meaning: String,
)
