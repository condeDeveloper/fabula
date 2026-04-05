package com.fabula.app.data.remote.dto

import com.fabula.app.domain.model.StoryInput
import kotlinx.serialization.Serializable

/**
 * Request body sent to POST /v1/story/generate.
 *
 * Field names must match the Worker contract exactly:
 *   { "childName": "...", "age": 5, "theme": "..." }
 *
 * [StoryInput.protagonistName] is the Android-side name for the same concept;
 * [toRequestDto] bridges the two without leaking Worker keys into the domain.
 */
@Serializable
data class StoryRequestDto(
    val childName: String,
    val age: Int,
    val theme: String,
)

fun StoryInput.toRequestDto(): StoryRequestDto = StoryRequestDto(
    childName = protagonistName,
    age = age,
    theme = theme,
)
