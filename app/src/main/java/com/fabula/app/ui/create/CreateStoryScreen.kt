package com.fabula.app.ui.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import com.fabula.app.BuildConfig
import com.fabula.app.core.common.UiState
import com.fabula.app.domain.model.StoryConstants
import com.fabula.app.ui.components.FabulaLoadingState
import com.fabula.app.ui.components.FabulaPrimaryButton
import com.fabula.app.ui.components.FabulaSecondaryButton
import com.fabula.app.ui.components.FabulaTextField
import com.fabula.app.ui.components.PaywallDialog
import com.fabula.app.ui.theme.Spacing
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateStoryScreen(
    onNavigateBack: () -> Unit,
    onStoryCreated: (Long) -> Unit,
    viewModel: CreateStoryViewModel = hiltViewModel(),
) {
    val form by viewModel.form.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val credits by viewModel.remainingCredits.collectAsState()
    val showPaywall by viewModel.showPaywall.collectAsState()

    if (showPaywall) {
        PaywallDialog(
            onDismiss = viewModel::dismissPaywall,
            onSubscribe = viewModel::dismissPaywall, // TODO: wire to Billing flow
        )
    }

    // Navigate as soon as the story is saved — one-shot effect
    LaunchedEffect(uiState) {
        val state = uiState
        if (state is UiState.Success) {
            onStoryCreated(state.data)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nova história") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        when (uiState) {
            is UiState.Loading -> {
                FabulaLoadingState(
                    message = "Criando sua história mágica…",
                    modifier = Modifier.padding(innerPadding),
                )
            }
            else -> {
                StoryForm(
                    form = form,
                    uiState = uiState,
                    credits = credits,
                    onChildNameChange = viewModel::onChildNameChange,
                    onAgeChange = viewModel::onAgeChange,
                    onThemeChange = viewModel::onThemeChange,
                    onGenerate = viewModel::generate,
                    onDismissError = viewModel::resetToIdle,
                    onDebugReset = viewModel::debugResetCredits,
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }
}

// ── Form ──────────────────────────────────────────────────────────────────────

@Composable
private fun StoryForm(
    form: CreateStoryViewModel.FormState,
    uiState: UiState<Long>,
    credits: Int,
    onChildNameChange: (String) -> Unit,
    onAgeChange: (Int) -> Unit,
    onThemeChange: (String) -> Unit,
    onGenerate: () -> Unit,
    onDismissError: () -> Unit,
    onDebugReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.md, vertical = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        // Stars pill
        CreditsChip(credits = credits)

        // Child name
        FabulaTextField(
            value = form.childName,
            onValueChange = onChildNameChange,
            label = "Nome da criança",
            placeholder = "Ex: Sofia",
            isError = form.childNameError != null,
            supportingText = form.childNameError,
        )

        // Age slider
        AgeSlider(age = form.age, onAgeChange = onAgeChange)

        // Theme
        FabulaTextField(
            value = form.theme,
            onValueChange = onThemeChange,
            label = "Tema da aventura",
            placeholder = "Ex: um dragão amigo que ama flores",
            isError = form.themeError != null,
            supportingText = form.themeError,
        )

        // Error banner with retry
        if (uiState is UiState.Error) {
            ErrorBanner(
                message = uiState.message,
                onRetry = onGenerate,
                onDismiss = onDismissError,
            )
        }

        Spacer(modifier = Modifier.height(Spacing.xs))

        // Generate button — always enabled so tapping with 0 stars triggers the paywall
        FabulaPrimaryButton(
            text = when {
                credits > 0 -> "Gerar história ✨"
                else        -> "Ver plano Premium ⭐"
            },
            onClick = onGenerate,
            enabled = uiState !is UiState.Loading,
        )

        // Debug reset (debug builds only)
        if (BuildConfig.DEBUG) {
            FabulaSecondaryButton(
                text = "[DEBUG] Resetar estrelas",
                onClick = onDebugReset,
            )
        }
    }
}

// ── Sub-composables ───────────────────────────────────────────────────────────

@Composable
private fun CreditsChip(credits: Int) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (credits > 0) MaterialTheme.colorScheme.secondaryContainer
                else             MaterialTheme.colorScheme.errorContainer,
    ) {
        Text(
            text = "⭐ $credits estrela${if (credits != 1) "s" else ""} disponível${if (credits != 1) "s" else ""}",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = if (credits > 0) MaterialTheme.colorScheme.onSecondaryContainer
                    else             MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
        )
    }
}

@Composable
private fun AgeSlider(age: Int, onAgeChange: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Idade",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = "$age anos",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                )
            }
        }
        Slider(
            value = age.toFloat(),
            onValueChange = { onAgeChange(it.roundToInt()) },
            valueRange = StoryConstants.AGE_RANGE.first.toFloat()..StoryConstants.AGE_RANGE.last.toFloat(),
            // steps = intermediate discrete positions between min and max (exclusive)
            steps = StoryConstants.AGE_RANGE.last - StoryConstants.AGE_RANGE.first - 1,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "${StoryConstants.AGE_RANGE.first} anos",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "${StoryConstants.AGE_RANGE.last} anos",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ErrorBanner(
    message: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                FabulaPrimaryButton(
                    text = "Tentar novamente",
                    onClick = onRetry,
                    modifier = Modifier.weight(1f),
                )
                FabulaSecondaryButton(
                    text = "Descartar",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
