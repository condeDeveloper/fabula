package com.fabula.app.data.remote

import com.fabula.app.data.remote.dto.StoryRequestDto
import com.fabula.app.data.remote.dto.StoryResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface StoryApiService {

    @POST("v1/story/generate")
    suspend fun generateStory(@Body request: StoryRequestDto): StoryResponseDto
}
