package com.fabula.app.ui.story

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fabula.app.core.common.UiState
import com.fabula.app.domain.model.Story
import com.fabula.app.domain.repository.StoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoryDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val storyRepository: StoryRepository,
) : ViewModel() {

    private val storyId: Long = checkNotNull(savedStateHandle["storyId"])

    private val _uiState = MutableStateFlow<UiState<Story>>(UiState.Loading)
    val uiState: StateFlow<UiState<Story>> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val story = storyRepository.getStoryById(storyId)
            _uiState.value = if (story != null) {
                UiState.Success(story)
            } else {
                UiState.Error("História não encontrada.")
            }
        }
    }

    fun toggleFavorite(story: Story) {
        viewModelScope.launch {
            storyRepository.toggleFavorite(story.id, !story.isFavorite)
            // Re-load to reflect the updated flag
            val updated = storyRepository.getStoryById(story.id)
            if (updated != null) _uiState.value = UiState.Success(updated)
        }
    }
}
