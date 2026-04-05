package com.fabula.app.domain.model

/** Single source of truth for MVP domain constraints. */
object StoryConstants {
    /** Every story must have exactly this many magic words. */
    const val MAGIC_WORD_COUNT = 3

    /** Valid age range for child protagonists. */
    val AGE_RANGE = 2..8

    /** Hard cap on generated story body length (characters). */
    const val MAX_CONTENT_LENGTH = 2_000

    /** Hard cap on story title length (characters). */
    const val MAX_TITLE_LENGTH = 100

    /** Maximum length of a protagonist name. */
    const val MAX_NAME_LENGTH = 50

    /** Maximum length of a theme description. */
    const val MAX_THEME_LENGTH = 100
}
