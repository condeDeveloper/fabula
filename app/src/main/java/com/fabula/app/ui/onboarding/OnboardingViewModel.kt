package com.fabula.app.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fabula.app.domain.repository.CreditsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val creditsRepository: CreditsRepository,
) : ViewModel() {

    /** Persists onboarding completion so it is skipped on subsequent launches. */
    fun completeOnboarding() {
        viewModelScope.launch { creditsRepository.setOnboardingCompleted() }
    }
}
