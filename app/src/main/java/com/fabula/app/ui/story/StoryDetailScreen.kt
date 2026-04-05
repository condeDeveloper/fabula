package com.fabula.app.ui.story

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.fabula.app.core.common.UiState
import com.fabula.app.domain.model.MagicWord
import com.fabula.app.domain.model.Story
import com.fabula.app.ui.components.FabulaLoadingState
import com.fabula.app.ui.components.FabulaPrimaryButton
import com.fabula.app.ui.theme.Spacing
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ── Screen ────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: StoryDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},   // title lives in the content for reading-screen feel
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                        )
                    }
                },
                actions = {
                    if (uiState is UiState.Success) {
                        val story = (uiState as UiState.Success<Story>).data
                        IconButton(onClick = { viewModel.toggleFavorite(story) }) {
                            Icon(
                                imageVector = if (story.isFavorite) Icons.Filled.Favorite
                                              else Icons.Filled.FavoriteBorder,
                                contentDescription = if (story.isFavorite) "Remover dos favoritos"
                                                     else "Adicionar aos favoritos",
                                tint = if (story.isFavorite) MaterialTheme.colorScheme.primary
                                       else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        when (val state = uiState) {
            is UiState.Loading -> FabulaLoadingState(
                message = "Carregando história…",
                modifier = Modifier.padding(innerPadding),
            )
            is UiState.Error -> ErrorContent(
                message = state.message,
                onBack = onNavigateBack,
                modifier = Modifier.padding(innerPadding),
            )
            is UiState.Success -> StoryContent(
                story = state.data,
                modifier = Modifier.padding(innerPadding),
            )
            is UiState.Idle -> Unit
        }
    }
}

// ── Story content ─────────────────────────────────────────────────────────────

@Composable
private fun StoryContent(story: Story, modifier: Modifier = Modifier) {
    // TTS controller is scoped here — only alive while this composable is composed.
    // It initialises with real story text; shutdown() is called by DisposableEffect
    // when this composable leaves the tree (back navigation, process death, etc.).
    val ttsText = "${story.title}. ${story.content}"
    val ttsController = rememberTtsController(text = ttsText)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.md, vertical = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        // ── Title block ───────────────────────────────────────────────────────
        Text(
            text = story.title,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = storyMeta(story),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(Spacing.md))

        // ── TTS button ────────────────────────────────────────────────────────
        TtsButton(
            state = ttsController.state,
            onToggle = ttsController::togglePlayback,
        )

        Spacer(modifier = Modifier.height(Spacing.md))

        // ── Story body ────────────────────────────────────────────────────────
        // Extra line-height beyond the typography default for comfortable reading
        // in a dimly lit bedtime environment.
        Text(
            text = story.content,
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 34.sp),
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(Spacing.xl))

        // ── Cantinho do Aprendizado ───────────────────────────────────────────
        CantinhoDoAprendizadoCard(magicWords = story.magicWords)

        Spacer(modifier = Modifier.height(Spacing.xl))
    }
}

// ── TTS button ────────────────────────────────────────────────────────────────

@Composable
private fun TtsButton(state: TtsState, onToggle: () -> Unit) {
    when (state) {
        TtsState.UNAVAILABLE -> Unit  // TTS not available on this device — hide silently

        TtsState.INITIALIZING -> {
            FilledTonalButton(
                onClick = {},
                enabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(Modifier.width(Spacing.sm))
                Text(
                    text = "Preparando narração…",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        TtsState.READY -> {
            FilledTonalButton(
                onClick = onToggle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(Spacing.sm))
                Text(
                    text = "Ouvir história",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        TtsState.SPEAKING -> {
            FilledTonalButton(
                onClick = onToggle,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Stop,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(Spacing.sm))
                Text(
                    text = "Parar leitura",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

// ── Cantinho do Aprendizado ───────────────────────────────────────────────────

@Composable
private fun CantinhoDoAprendizadoCard(magicWords: List<MagicWord>) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            // Header
            Text(
                text = "📚 Cantinho do Aprendizado",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )

            magicWords.forEach { word ->
                MagicWordRow(word = word)
            }
        }
    }
}

@Composable
private fun MagicWordRow(word: MagicWord) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        // Decorative bullet aligned with the first text baseline
        Text(
            text = "✦",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(top = 2.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = word.word,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                text = word.meaning,
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

// ── Error content ─────────────────────────────────────────────────────────────

@Composable
private fun ErrorContent(
    message: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(
            text = "😔",
            style = MaterialTheme.typography.displaySmall,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
        )
        FabulaPrimaryButton(text = "Voltar", onClick = onBack)
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

private fun storyMeta(story: Story): String {
    val date = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR"))
        .format(Date(story.createdAt))
    return "Para ${story.protagonistName}, ${story.age} anos  •  $date"
}
