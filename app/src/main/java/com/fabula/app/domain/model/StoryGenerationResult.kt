package com.fabula.app.domain.model

/**
 * The raw output returned by the AI generator before the story is persisted.
 *
 * Invariant: [magicWords] always contains exactly [StoryConstants.MAGIC_WORD_COUNT] items.
 *
 * To create a persisted [Story], combine this with the original [StoryInput]
 * and a generated id / timestamp.
 */
data class StoryGenerationResult(
    val title: String,
    val content: String,
    val magicWords: List<MagicWord>,
) {
    init {
        require(magicWords.size == StoryConstants.MAGIC_WORD_COUNT) {
            "StoryGenerationResult must have exactly ${StoryConstants.MAGIC_WORD_COUNT} magic words " +
                "(got ${magicWords.size})"
        }
        require(title.isNotBlank()) { "Generated title must not be blank" }
        require(content.isNotBlank()) { "Generated content must not be blank" }
    }

    /** Convert to a persisted [Story] by supplying the original input and a timestamp. */
    fun toStory(input: StoryInput, id: Long = 0L, createdAt: Long = System.currentTimeMillis()): Story =
        Story(
            id = id,
            title = title,
            content = content,
            createdAt = createdAt,
            protagonistName = input.protagonistName,
            age = input.age,
            theme = input.theme,
            isFavorite = false,
            magicWords = magicWords,
        )
}
