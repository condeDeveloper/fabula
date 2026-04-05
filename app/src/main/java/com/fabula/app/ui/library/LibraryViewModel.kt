package com.fabula.app.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fabula.app.domain.model.Story
import com.fabula.app.domain.repository.StoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class StoryFilter { ALL, FAVORITES }

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val storyRepository: StoryRepository,
) : ViewModel() {

    val filter = MutableStateFlow(StoryFilter.ALL)

    val stories: StateFlow<List<Story>> = combine(
        filter,
        storyRepository.getAllStories(),
        storyRepository.getFavoriteStories(),
    ) { activeFilter, all, favorites ->
        when (activeFilter) {
            StoryFilter.ALL       -> all
            StoryFilter.FAVORITES -> favorites
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun setFilter(newFilter: StoryFilter) {
        filter.value = newFilter
    }
}
