package com.fabula.app.domain.model

/**
 * Core domain model representing a saved bedtime story.
 *
 * Invariant: [magicWords] always contains exactly [StoryConstants.MAGIC_WORD_COUNT] items.
 * This is enforced in the constructor so no invalid [Story] can exist at runtime.
 */
data class Story(
    val id: Long = 0L,
    val title: String,
    val content: String,
    val createdAt: Long,
    val protagonistName: String,
    val age: Int,
    val theme: String,
    val isFavorite: Boolean = false,
    val magicWords: List<MagicWord>,
) {
    init {
        require(magicWords.size == StoryConstants.MAGIC_WORD_COUNT) {
            "A Story must have exactly ${StoryConstants.MAGIC_WORD_COUNT} magic words " +
                "(got ${magicWords.size})"
        }
        require(title.isNotBlank()) { "Story title must not be blank" }
        require(content.isNotBlank()) { "Story content must not be blank" }
        require(content.length <= StoryConstants.MAX_CONTENT_LENGTH) {
            "Story content exceeds MVP cap of ${StoryConstants.MAX_CONTENT_LENGTH} characters"
        }
    }
}
