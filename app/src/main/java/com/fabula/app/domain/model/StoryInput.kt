package com.fabula.app.domain.model

/** Data the user provides before a story is generated. Plain data carrier — no validation. */
data class StoryInput(
    val protagonistName: String,
    val age: Int,
    val theme: String,
)
