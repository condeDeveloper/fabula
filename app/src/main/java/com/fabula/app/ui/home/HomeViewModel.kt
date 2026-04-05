package com.fabula.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fabula.app.domain.model.Story
import com.fabula.app.domain.repository.CreditsRepository
import com.fabula.app.domain.repository.StoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    storyRepository: StoryRepository,
    private val creditsRepository: CreditsRepository,
) : ViewModel() {

    val remainingCredits: StateFlow<Int> = creditsRepository
        .getRemainingCredits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    /** Most recently created story, or null if the library is empty. */
    val lastStory: StateFlow<Story?> = storyRepository
        .getAllStories()
        .map { stories -> stories.maxByOrNull { it.createdAt } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Debug-only: resets stars back to 3. Never called from production paths. */
    fun debugResetCredits() {
        viewModelScope.launch { creditsRepository.resetCredits() }
    }
}
