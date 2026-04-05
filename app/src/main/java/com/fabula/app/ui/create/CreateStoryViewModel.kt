package com.fabula.app.ui.create

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fabula.app.core.common.DomainResult
import com.fabula.app.core.common.UiState
import com.fabula.app.domain.model.StoryConstants
import com.fabula.app.domain.model.StoryInput
import com.fabula.app.domain.repository.CreditsRepository
import com.fabula.app.domain.repository.StoryGeneratorRepository
import com.fabula.app.domain.repository.StoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateStoryViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val storyGeneratorRepository: StoryGeneratorRepository,
    private val storyRepository: StoryRepository,
    private val creditsRepository: CreditsRepository,
) : ViewModel() {

    // ── Form state ────────────────────────────────────────────────────────────

    data class FormState(
        val childName: String = "",
        val age: Int = DEFAULT_AGE,
        val theme: String = "",
        val childNameError: String? = null,
        val themeError: String? = null,
    )

    // Restored from SavedStateHandle on process death + recreation; defaults otherwise.
    private val _form = MutableStateFlow(
        FormState(
            childName = savedStateHandle[KEY_CHILD_NAME] ?: "",
            age       = savedStateHandle[KEY_AGE]        ?: DEFAULT_AGE,
            theme     = savedStateHandle[KEY_THEME]      ?: "",
        )
    )
    val form: StateFlow<FormState> = _form.asStateFlow()

    // ── Generation state: Success carries the saved story id ─────────────────

    private val _uiState = MutableStateFlow<UiState<Long>>(UiState.Idle)
    val uiState: StateFlow<UiState<Long>> = _uiState.asStateFlow()

    // ── Credits ───────────────────────────────────────────────────────────────

    val remainingCredits: StateFlow<Int> = creditsRepository
        .getRemainingCredits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    // ── Paywall ───────────────────────────────────────────────────────────────

    private val _showPaywall = MutableStateFlow(false)
    val showPaywall: StateFlow<Boolean> = _showPaywall.asStateFlow()

    fun dismissPaywall() {
        _showPaywall.value = false
    }

    // ── Form events ───────────────────────────────────────────────────────────

    fun onChildNameChange(value: String) {
        savedStateHandle[KEY_CHILD_NAME] = value
        _form.update { it.copy(childName = value, childNameError = null) }
    }

    fun onAgeChange(value: Int) {
        val coerced = value.coerceIn(StoryConstants.AGE_RANGE)
        savedStateHandle[KEY_AGE] = coerced
        _form.update { it.copy(age = coerced) }
    }

    fun onThemeChange(value: String) {
        savedStateHandle[KEY_THEME] = value
        _form.update { it.copy(theme = value, themeError = null) }
    }

    // ── Generation ────────────────────────────────────────────────────────────

    fun generate() {
        val f = _form.value

        // Field-level validation
        val nameError = when {
            f.childName.isBlank() -> "Por favor, informe o nome da criança."
            f.childName.length > StoryConstants.MAX_NAME_LENGTH ->
                "Nome deve ter no máximo ${StoryConstants.MAX_NAME_LENGTH} caracteres."
            else -> null
        }
        val themeError = when {
            f.theme.isBlank() -> "Por favor, descreva o tema da história."
            f.theme.length > StoryConstants.MAX_THEME_LENGTH ->
                "Tema deve ter no máximo ${StoryConstants.MAX_THEME_LENGTH} caracteres."
            else -> null
        }
        if (nameError != null || themeError != null) {
            _form.update { it.copy(childNameError = nameError, themeError = themeError) }
            return
        }

        // Guard: no stars → show paywall, never make a network call
        if (remainingCredits.value <= 0) {
            _showPaywall.value = true
            return
        }

        _uiState.value = UiState.Loading

        viewModelScope.launch {
            val input = StoryInput(
                protagonistName = f.childName.trim(),
                age             = f.age,
                theme           = f.theme.trim(),
            )

            when (val result = storyGeneratorRepository.generateStory(input)) {
                is DomainResult.Success -> {
                    val story   = result.data.toStory(input)
                    val savedId = storyRepository.saveStory(story)
                    // Consume credit only after successful save — never on failure
                    creditsRepository.consumeCredit()
                    _uiState.value = UiState.Success(savedId)
                }
                is DomainResult.Error -> {
                    _uiState.value = UiState.Error(result.message)
                }
            }
        }
    }

    /** Return to Idle so the user can edit fields and retry after an error. */
    fun resetToIdle() {
        _uiState.value = UiState.Idle
    }

    /** Debug-only: resets stars to 3. Never called from production code paths. */
    fun debugResetCredits() {
        viewModelScope.launch { creditsRepository.resetCredits() }
    }

    // ── Constants ─────────────────────────────────────────────────────────────

    private companion object {
        const val DEFAULT_AGE     = 5
        const val KEY_CHILD_NAME  = "form_child_name"
        const val KEY_AGE         = "form_age"
        const val KEY_THEME       = "form_theme"
    }
}
