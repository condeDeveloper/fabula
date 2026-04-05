package com.fabula.app.ui.story

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

// ── State ─────────────────────────────────────────────────────────────────────

enum class TtsState {
    INITIALIZING,  // engine is starting up
    READY,         // idle and ready to speak
    SPEAKING,      // currently narrating
    UNAVAILABLE,   // engine failed or TTS not installed
}

// ── Controller ────────────────────────────────────────────────────────────────

/**
 * Manages a [TextToSpeech] instance for a single piece of text.
 *
 * Lifecycle contract:
 * - Create via [rememberTtsController], which calls [shutdown] automatically via
 *   [DisposableEffect] when the composable leaves the composition.
 * - Never hold a reference outside the composition — the controller holds a
 *   reference to [Context] and must be shut down to avoid a leak.
 *
 * Thread safety: [state] is [androidx.compose.runtime.MutableState] and may be
 * written from the TTS completion thread; Compose batches the recomposition safely.
 */
class TtsController(context: Context, private val text: String) {

    var state: TtsState by mutableStateOf(TtsState.INITIALIZING)
        private set

    // Initialise with applicationContext to avoid leaking the Activity.
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            tts?.setOnUtteranceProgressListener(progressListener)
            // Prefer PT-BR; fall back to device default if the language pack is missing.
            val locale = Locale.forLanguageTag("pt-BR")
            val result = tts?.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.getDefault())
            }
            tts?.setSpeechRate(0.9f)   // slightly slower for bedtime reading
            state = TtsState.READY
        } else {
            state = TtsState.UNAVAILABLE
        }
    }

    private val progressListener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) = Unit

        override fun onDone(utteranceId: String?) {
            state = TtsState.READY
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
            state = TtsState.READY
        }
    }

    /** Toggle between speaking and stopped. No-op when [state] is not actionable. */
    fun togglePlayback() {
        when (state) {
            TtsState.READY -> {
                state = TtsState.SPEAKING
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
            }
            TtsState.SPEAKING -> {
                tts?.stop()
                state = TtsState.READY
            }
            TtsState.INITIALIZING,
            TtsState.UNAVAILABLE -> Unit
        }
    }

    /** Release the TTS engine. Must be called when the controller is no longer needed. */
    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    private companion object {
        const val UTTERANCE_ID = "fabula_story_utterance"
    }
}

// ── Composable factory ────────────────────────────────────────────────────────

/**
 * Creates a [TtsController] tied to the current composition.
 *
 * The controller is re-created whenever [text] changes (i.e. a different story
 * is loaded). The previous controller is shut down automatically via
 * [DisposableEffect] before the new one is used.
 */
@Composable
fun rememberTtsController(text: String): TtsController {
    val context = LocalContext.current
    val controller = remember(text) { TtsController(context, text) }
    DisposableEffect(controller) {
        onDispose { controller.shutdown() }
    }
    return controller
}
