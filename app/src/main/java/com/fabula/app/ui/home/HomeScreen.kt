package com.fabula.app.ui.home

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import com.fabula.app.BuildConfig
import com.fabula.app.domain.model.Story
import com.fabula.app.ui.components.FabulaCard
import com.fabula.app.ui.components.FabulaPrimaryButton
import com.fabula.app.ui.components.FabulaSecondaryButton
import com.fabula.app.ui.components.PaywallDialog
import com.fabula.app.ui.theme.Spacing
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun HomeScreen(
    onCreateStory: () -> Unit,
    onOpenLibrary: () -> Unit,
    onStoryClick: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val credits by viewModel.remainingCredits.collectAsState()
    val lastStory by viewModel.lastStory.collectAsState()

    var showPaywall by remember { mutableStateOf(false) }

    if (showPaywall) {
        PaywallDialog(
            onDismiss = { showPaywall = false },
            onSubscribe = { showPaywall = false }, // TODO: wire to Billing flow
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.md, vertical = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        // ── Header ───────────────────────────────────────────────────────────
        Text(
            text = "Fábula ✨",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "Histórias mágicas na hora de dormir",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // ── Stars indicator ───────────────────────────────────────────────────
        StarsIndicator(credits = credits)

        Spacer(modifier = Modifier.height(Spacing.xs))

        // ── Actions ───────────────────────────────────────────────────────────
        FabulaPrimaryButton(
            text = if (credits > 0) "Criar uma história ✨" else "Ver plano Premium ⭐",
            onClick = {
                if (credits > 0) onCreateStory() else showPaywall = true
            },
        )
        FabulaSecondaryButton(
            text = "Ver biblioteca \uD83D\uDCDA",
            onClick = onOpenLibrary,
        )

        // ── Debug reset (debug builds only) ──────────────────────────────────
        if (BuildConfig.DEBUG) {
            FabulaSecondaryButton(
                text = "[DEBUG] Resetar estrelas",
                onClick = viewModel::debugResetCredits,
            )
        }

        // ── Last story ────────────────────────────────────────────────────────
        if (lastStory != null) {
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(
                text = "Última história",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            LastStoryCard(story = lastStory!!, onClick = { onStoryClick(lastStory!!.id) })
        }

        Spacer(modifier = Modifier.height(Spacing.md))
    }
}

// ── Sub-composables ───────────────────────────────────────────────────────────

@Composable
private fun StarsIndicator(credits: Int) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Estrelas disponíveis",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                text = "⭐ $credits",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
    if (credits == 0) {
        Text(
            text = "Você usou todas as suas estrelas. Assine o Premium para continuar!",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(horizontal = Spacing.xs),
        )
    }
}

@Composable
private fun LastStoryCard(story: Story, onClick: () -> Unit) {
    FabulaCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Column(modifier = Modifier.padding(Spacing.lg)) {
            Text(
                text = story.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(
                text = "Para ${story.protagonistName}, ${story.age} anos  •  ${story.createdAt.toRelativeDate()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun Long.toRelativeDate(): String {
    val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR"))
    return fmt.format(Date(this))
}
