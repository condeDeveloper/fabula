package com.fabula.app.core.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fabula.app.domain.repository.CreditsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Activity-scoped ViewModel that resolves the app's start destination before
 * the NavHost is first composed.
 *
 * [onboardingComplete] is nullable:
 *  - null  → DataStore not yet read; NavGraph renders nothing to avoid a flash
 *  - false → first launch, show Onboarding
 *  - true  → returning user, go straight to Home
 */
@HiltViewModel
class NavViewModel @Inject constructor(
    creditsRepository: CreditsRepository,
) : ViewModel() {

    private val _onboardingComplete = MutableStateFlow<Boolean?>(null)
    val onboardingComplete: StateFlow<Boolean?> = _onboardingComplete.asStateFlow()

    init {
        viewModelScope.launch {
            creditsRepository.isOnboardingCompleted().collect { completed ->
                _onboardingComplete.value = completed
            }
        }
    }
}
