# Fabula

An AI-powered interactive story companion for Android.

## Purpose

Fabula lets users create, narrate, and explore personalised stories powered by AI.
The app generates story content via a backend AI API (with a local fallback),
narrates stories using Android TextToSpeech, and persists story history locally with Room.

## Architecture

Single-module Android app with light Clean Architecture:

```
app/src/main/java/com/fabula/app/
├── core/
│   ├── di/          # Hilt DI modules (Network, Database, DataStore)
│   └── navigation/  # NavGraph + Screen sealed class
├── data/
│   ├── local/       # Room database + DAOs
│   └── remote/      # Retrofit API service interfaces
├── domain/          # Use cases and domain models (added per feature)
└── ui/
    ├── home/        # HomeScreen + HomeViewModel
    └── theme/       # Material3 theme, colours, typography
```

**Key libraries:**
| Concern | Library |
|---|---|
| UI | Jetpack Compose + Material3 |
| Navigation | Navigation Compose |
| DI | Hilt |
| Local storage | Room |
| Preferences | DataStore |
| Networking | Retrofit + OkHttp |
| Serialisation | Kotlinx Serialization |
| Narration | Android TextToSpeech (no paid API) |

## How to Run

1. Clone the repo.
2. Open in Android Studio (Meerkat or newer).
3. Run on a device / emulator with API 24+.

## API Configuration

> **Never commit secrets to source control.**

AI provider credentials live in `local.properties` (git-ignored):

```properties
# local.properties
STORY_API_KEY=your_key_here
STORY_API_BASE_URL=https://api.example.com/
```

These are injected into `BuildConfig` via `build.gradle.kts`:

```kotlin
buildConfigField("String", "STORY_API_KEY", "\"${properties["STORY_API_KEY"]}\"")
buildConfigField("String", "STORY_API_BASE_URL", "\"${properties["STORY_API_BASE_URL"]}\"")
```

The `NetworkModule` reads them from `BuildConfig` at runtime.
If the API call fails, a local fallback story template is used so the app remains functional offline.

---

## What this MVP includes

| Area | Detail |
|------|--------|
| **Onboarding** | 3-slide HorizontalPager (persisted in DataStore, skipped after first completion) |
| **Home screen** | Stars indicator, last story card, library shortcut |
| **Create story** | Name + age slider + theme form; field validation; form survives rotation via `SavedStateHandle` |
| **AI generation** | Cloudflare Worker → Workers AI (`llama-3.1-8b-instruct`); PT-BR prompt; JSON parser with repair |
| **Local fallback** | 5 PT-BR story templates used when the network call fails |
| **Story detail** | Full reading view, TextToSpeech narration (PT-BR), favorite toggle |
| **Library** | Infinite scroll list; filter All / Favorites; reactive Room updates |
| **Star system** | 3 stars on first install (DataStore); consumed only after successful generation; structured for Billing |
| **Paywall dialog** | Shown when stars reach 0; `onSubscribe` callback ready for Google Play Billing |
| **Debug helpers** | "Reset stars" button compiled only in `DEBUG` builds via `BuildConfig.DEBUG` |
| **Persistence** | Room (stories + magic words); DataStore (stars, onboarding flag) |
| **Architecture** | MVVM + Clean Architecture; Hilt DI; Kotlin Coroutines + Flow throughout |

## What is intentionally out of scope for this MVP

- **Google Play Billing** — the star system and `CreditsRepository.addCredits()` are designed for it, but no billing library is wired yet.
- **User accounts / cloud sync** — all data is local; no sign-in flow.
- **Push notifications** — no bedtime reminders or re-engagement messaging.
- **Multiple children profiles** — one profile per device in this release.
- **Custom voice selection** — TTS uses the system default PT-BR voice; no voice picker.
- **Story editing** — stories are read-only after generation; no re-generate or edit flow.
- **Analytics / crash reporting** — no Firebase, Sentry, or equivalent.
- **A/B testing** — paywall copy and onboarding content are hardcoded.
- **Tablet / large-screen layouts** — designed for phones; no adaptive layout work done.
- **Accessibility audit** — basic content descriptions are in place but no full a11y pass.
- **Automated tests** — project compiles and runs; unit/integration test scaffolding is next.
