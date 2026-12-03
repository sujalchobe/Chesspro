<div align="center">
  <img src="app/src/main/res/drawable/img_hero_chess_arena_1796237118484.jpg" alt="A.C.A.S Mobile analysis board with engine arrows" width="100%" />
</div>

# Chesspro — A.C.A.S Mobile

**On-device chess analysis, bot sparring and AI coaching for Android.**

A.C.A.S Mobile (*Advanced Chess Assistance System*) is a native Android app written in Kotlin with Jetpack Compose. It brings a local chess engine, a human-style move predictor, a voice coach and a live overlay for Chess.com and Lichess together in one offline-first app.

> [!IMPORTANT]
> Live assistance, move arrows and spoken coaching are meant for bot sparring, unrated practice, private study and offline analysis. Using engine assistance in rated online games violates platform fair-play policies.

## What's in the app

| Tab | What it does |
| --- | --- |
| **Live** | Plays Chess.com or Lichess in an in-app WebView, reads the board through a JavaScript bridge, and adds a live eval bar, engine arrows, spoken coach alerts and a floating HUD overlay. One tap sends the position to the Studio board. |
| **Board** | The analysis studio: an interactive board with legal-move hints, premoves and move-quality badges, Multi-PV lines, opening recognition, and three modes — Analyse, Play Bot and Coach Match. |
| **Engines** | Engine profiles (MultiPV, depth, skill level, threads, hash, move time, custom UCI options) and in-app downloads for the local coach model and neural voice packs. |
| **Tools** | EloEye rating estimator, DoppelMaia style personalizer, BookSmith repertoire builder, themes, voice settings and JSON config backup/restore. |

### Highlights

- **Six bots, 250 to 2400** — Martin, Emir, Nelson, Wendy, Antonio and Komodo GM, each with its own style, search depth and chatter.
- **Six coach personas** — Coach Danny, GM Vektor, Blitz Viper, Prof. Korolev, WGM Elena and Master David, with spoken commentary and tools such as *Highlight Best*, *Show Threat*, *Explain PV*, *Maia Reply* and *Ghost Mode*.
- **Nine variants** — Standard, Chess960, Crazyhouse, Atomic, Three-Check, King of the Hill, Horde, Antichess and Racing Kings.
- **Optional local model** — LiquidAI LFM3-1.7B in LiteRT-LM or GGUF format, downloaded in-app. Until a model is installed, the coach uses its built-in tactical synthesizer.
- **Voice** — Sherpa-ONNX Kokoro and Piper voice packs, with Android TTS as the instant offline fallback.
- **Looks** — 6 app themes, 17 board themes, 8 piece sets, 3 fonts and 31 UI languages.
- **Offline-first** — games, sessions and settings stay on the device, stored with Room and DataStore.

## Tech stack

| | |
| --- | --- |
| Language | Kotlin 2.4 |
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation Compose |
| Persistence | Room, DataStore Preferences |
| Networking / JSON | OkHttp, Moshi (KSP codegen) |
| Build | Gradle Kotlin DSL with a version catalog, KSP, Secrets Gradle plugin |
| Android | minSdk 24, targetSdk 36, compileSdk 36.1 |

## Project layout

```
app/src/main/java/com/example/
├── MainActivity.kt          Compose shell: navigation dock, theming, fullscreen
├── chess/                   Board engine, models, bot roster, openings, sound, engine coordinator
├── coach/                   Coach personas, model downloads, streaming voice engine
├── data/                    Room database, repository, DataStore settings
├── live/                    WebView bridge scripts for Chess.com and Lichess
├── service/                 Floating HUD overlay service
├── ui/                      Screens, board canvas, piece renderer, glass/neumorphic kit, themes
└── viewmodel/               AcasMainViewModel — app state and orchestration
```

## Run locally

**Prerequisites:** [Android Studio](https://developer.android.com/studio) and JDK 17 or newer.

1. Open Android Studio, choose **Open**, and select this directory.
2. Let Android Studio sync the Gradle project and fix any incompatibilities it reports.
3. Run the app on an emulator or a physical device (Android 7.0 / API 24 or newer).

### Build notes

- **Debug signing:** the debug build type points at a `debug.keystore` in the project root, which is not part of this repository. Either remove `signingConfig = signingConfigs.getByName("debugConfig")` from `app/build.gradle.kts` to use Android Studio's default debug key, or add your own keystore.
- **`.env`:** the Secrets Gradle plugin reads `.env` (template in `.env.example`). The current code does not call the Gemini API, so no key is needed to build.
- **Command line:** `./gradlew assembleDebug` on macOS and Linux. The export does not include `gradlew.bat` for Windows.
- **Release signing** reads `KEYSTORE_PATH`, `STORE_PASSWORD` and `KEY_PASSWORD` from the environment.

## Attribution

The app's onboarding screen credits: A.C.A.S, Stockfish, Fairy-Stockfish and ChessgroundX (GPL-3.0); LiteRT-LM and Sherpa-ONNX (Apache-2.0); LiquidAI LFM3-1.7B (LFM Open License v1.0); Maia-Chess (MIT).

## Provenance

Built in Google AI Studio and exported twice. The code is identical in both exports; they differ only in `applicationId`, `metadata.json` and which images were included.

| Export | AI Studio app | What it contributed |
| --- | --- | --- |
| A.C.A.S Mobile (3:10 AM) | [c0fad1a4-bc1b-4e2a-ad03-8ffa433e8980](https://ai.studio/apps/c0fad1a4-bc1b-4e2a-ad03-8ffa433e8980) | The complete image set, including the six bot and coach avatars |
| Remix NeuralChess Pro (6:54 PM) | [35edfca8-273b-49e5-a830-194a07cc6c9e](https://ai.studio/apps/35edfca8-273b-49e5-a830-194a07cc6c9e) | Everything else; `applicationId` and `metadata.json` come from this one |

`metadata.json`, `.aistudio/` and `public/assets/aistudio/` are the builder's own export artifacts. If you have already published the app, you can [request an upload key reset](https://support.google.com/googleplay/android-developer/answer/9842756#zippy=%2Crequest-an-upload-key-reset) in the Google Play Console.
