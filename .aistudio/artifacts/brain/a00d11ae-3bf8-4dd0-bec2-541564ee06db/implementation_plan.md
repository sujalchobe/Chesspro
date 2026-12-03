# A.C.A.S Mobile — On-Device Chess Assistance & Tactical Coach

A standalone, offline-first Android port and upgrade of **A.C.A.S (Advanced Chess Assistance System)** featuring live Chess.com/Lichess/Pychess WebView HUD injection, multi-engine UCI & variant evaluation, an on-device **LiquidAI LFM3-1.7B** hybrid tactical coach with selectable NPC personas, streaming neural/local voice TTS, and full A.C.A.S studio tools (EloEye, DoppelMaia, BookSmith).

---

## User Review & Critical Decisions

> [!IMPORTANT]
> The plan incorporates your four confirmed choices from Phase 1. Please review the architecture and offline-fallback trade-offs below before clicking **Proceed**.

- **Confirmed Visual Aesthetic**: **Dark Tactical Obsidian with Emerald Accents** — high-contrast obsidian slate canvases paired with emerald evaluation accents, amber/crimson tactical alerts, and selectable **Mona Sans**, **IBM Plex Sans**, and **Rubik** typography.
- **Confirmed Model & Engine Delivery**: **In-App Model Downloader + Instant Offline Fallback** — heavyweight model files (`LFM3-1.7B` `.litertlm`/`.gguf` and `Sherpa-ONNX` Kokoro/Piper/VITS `.onnx` voice packs) are downloaded or imported via Android SAF into app-private storage, while built-in native Kotlin chess/variant/Maia-style engines, a structured tactical-motif coach synthesizer, and Android on-device `TextToSpeech` ensure 100% immediate offline functionality from first launch.
- **Confirmed Default Workspace**: **Live Site Browser with Integrated Board HUD** — opens directly after the Fair Play & Open-Source License onboarding gate into the isolated Chess.com / Lichess.org / Pychess.org WebView with live board overlay arrows and tactical HUD.
- **Confirmed Coach & Voice Posture**: **Concise Tactical Alerts with Selectable NPC Personas** — delivers crisp 1–2 sentence spoken alerts on move quality, tactical motifs, and opponent threats across selectable personas, with one-tap Ghost Mode, Push-to-Talk, and Mute controls.

> [!NOTE]
> **Native Binary & Google Play Policy Compliance**: To stay compliant with Google Play's prohibition on Dynamic Code Loading (DCL), the app never downloads executable `.so`/`.dex` binaries at runtime. All executable runtimes (Kotlin/JVM chess & variant engine, LiteRT-LM runtime, WebSocket UCI bridge, Android TTS) are bundled inside the signed APK, while downloaded assets are strictly non-executable data weights (`.litertlm`, `.gguf`, `.onnx`, `.bin`/opening books).

---

## 1. Overview & Core Concept

- **What It Does**: Brings the full power of **Psyyke/A.C.A.S** natively to Android without browser extensions or desktop tabs. Users can connect live to **Chess.com**, **Lichess.org**, or **Pychess.org** inside an isolated WebView (or launch a collapsible Android floating HUD overlay), analyze standard and 8 variant chess positions on an interactive native board, run concurrent multi-engine profiles (objective evaluation + human Maia prediction + external WebSocket `ws://` A.C.A.S engine server), hear real-time spoken tactical coaching via **LFM3-1.7B**, and train using native **EloEye**, **DoppelMaia**, and **BookSmith** tools.
- **Target Audience / Persona**: Chess learners, opening researchers, bot sparring players, and variant enthusiasts who want local, privacy-preserving engine metrics and human-readable spoken coaching on Android without cloud subscriptions or latency.
- **Key Value**: Transforms raw centipawn numbers and silent arrows into instant, plain-English tactical insight ("Bishop takes f7 check — exposes the king and sets up a Knight g5 fork") backed by real engine calculation, never LLM hallucinations.

---

## 2. User Experience & Visual Design

### Key User Flows

1. **First-Launch Fair Play & Licensing Gate**:
   - Displays a crisp obsidian tactical briefing with custom hero artwork, GPL-3.0 / Apache-2.0 / LFM Open License v1.0 attributions (A.C.A.S, Stockfish, Fairy-Stockfish, Maia, ChessgroundX, LiteRT-LM, Sherpa-ONNX, LFM3-1.7B), and an explicit checkbox confirming the tool is for bots, unrated practice, private study, and offline analysis. Persisted in DataStore so returning users go straight to the Live Arena.
2. **Live Arena (Default Tab — Chess.com / Lichess / Pychess)**:
   - Top compact site-switcher bar (`Chess.com`, `Lichess`, `Pychess`, Reload, Ghost Mode pill, Floating HUD launch button).
   - Full-bleed isolated WebView injecting a modularized Android `acas_bridge.js` (`MutationObserver` detecting board DOM, White/Black orientation, FEN/moves, turn, puzzles, clocks) and `universal_board_drawer.js` (`pointer-events: none` SVG canvas overlaying MultiPV arrows, square control heatmaps, move quality badges, and captured material delta).
   - Docked collapsible **Tactical HUD Strip** at the bottom (and optional draggable in-app floating pill) showing the live vertical/horizontal Evaluation Bar, top MultiPV lines, Maia predicted opponent reply, latest concise Coach Alert with NPC avatar, and quick Push-to-Talk / Mute / Ghost Mode buttons.
3. **Analysis Studio (Interactive Board + Variants + Coach)**:
   - Native Jetpack Compose ChessgroundX-inspired interactive board supporting **Standard** plus **Chess960, Crazyhouse, Atomic, Three-Check, King of the Hill, Horde, Antichess, and Racing Kings**.
   - Live MultiPV color-coded arrows, toggleable **Square Control Heatmaps** (Safe emerald, Contested amber, Enemy crimson), **Move Quality Feedback Badges** (Brilliant, Best, Good, Inaccuracy, Mistake, Blunder), captured piece delta strip, move history scrubber, PGN/FEN import/export, and an expandable **Coach & Persona Drawer** with tool-calling quick actions ("Show Threat", "Explain Line", "Switch Persona", "Toggle Ghost Mode").
4. **Engines & Models Hub**:
   - **Concurrent Engine Profiles**: Enable/configure multiple engine instances simultaneously (Built-in Stockfish-UCI Engine, Fairy Variant Engine, Maia Human Predictor 1100–1900 ELO, WASM Fallback Bridge, and External WebSocket `ws://` A.C.A.S `appServer`).
   - **Full UCI Control Deck**: Sliders and toggles for `MultiPV (1–5)`, `Depth`, `Skill Level`, `UCI_LimitStrength` + `UCI_Elo`, `Threads`, `Hash (MB)`, `Move Time (ms)`, and raw custom UCI option key-value pairs.
   - **On-Device AI & Voice Manager**: Download progress cards and SAF file-import buttons for `LiquidAI/LFM3-1.7B` (`.litertlm` / `.gguf`) and `Sherpa-ONNX` voice packs (Kokoro-82M / Piper / VITS / custom `.onnx`), with live runtime status badges (`LiteRT-LM Active` / `Instant Tactical Fallback`, `Sherpa-ONNX Ready` / `Android TTS Active`).
5. **A.C.A.S Tools & Preferences**:
   - **EloEye**: Runs calibrated local sparring positions/matches against Maia ELO tiers (1100–1900), computes estimated ELO & accuracy metrics, and logs sessions to Room.
   - **DoppelMaia**: Interactive style-matching sliders (Aggression, Tactical Sharpness, Risk Appetite, Blunder Realism, Opening Style) creating reusable Maia persona profiles.
   - **BookSmith**: Opening repertoire builder & tree merger (add FEN-to-move lines, adjust move weights, stack/merge books, save to Room, and enable book priority in engine evaluation).
   - **Archive, Backup & Customization**: Saved Room game archive (export PGN/FEN), JSON configuration backup/restore via SAF, board texture / piece set / arrow style / font (**Mona Sans**, **IBM Plex Sans**, **Rubik**) selector, and 30+ language i18n locale switcher.

### Visual Identity & Theme

- **Aesthetic Direction**: *Dark Tactical Obsidian Studio* — surgical, low-glare tournament dark surfaces with subtle slate elevation borders and luminous emerald telemetry accents that keep full visual focus on the chessboard.
- **Color Palette & Mood (Material 3 Semantic Tokens)**:
  - `background` / `surface`: Deep Obsidian `#0A0D10` and Tactical Slate `#11161C`
  - `surfaceContainer` / `surfaceContainerHigh`: `#161D24` and `#1E2731` with hairline `outlineVariant` `#2A3644`
  - `primary` / `onPrimary`: Emerald Signal `#10B981` (pressed `#059669`, luminous highlight `#34D399`) with dark ink `#04150E`
  - `secondary`: Tactical Cyan `#38BDF8` (used for Brilliant moves, Maia human prediction arrows, and active coach pulse)
  - `tertiary`: Amber Alert `#F59E0B` (contested squares, inaccuracies, tactical warnings)
  - `error`: Blunder Crimson `#EF4444` (blunders, enemy-controlled danger squares)
  - Supports user-selectable board color themes (Obsidian Emerald, Tournament Walnut, Lichess Brown, Arctic Slate, Neon Matrix) and customizable arrow palettes.
- **Typography & Hierarchy**:
  - Bundled locally as `.ttf` fonts in `res/font/` via `font-util`: **Mona Sans** (default geometric display & UI headers), **IBM Plex Sans** (crisp tactical labels, SAN notation, centipawn eval readouts with tabular numeric clarity), and **Rubik** (rounded high-legibility option), selectable live in Settings.
- **Component Styling & Layout**:
  - Material Design 3 Expressive components (`NavigationBar` on compact phones switching cleanly to `NavigationRail` on expanded tablets/foldables, tonal elevated HUD cards, segmented pill selectors, expressive rounded chips, and edge-to-edge `WindowInsets.safeDrawing` / `navigationBarsPadding()` compliance).
  - Minimum `48.dp` touch targets and `Modifier.testTag(...)` on all primary controls.
- **Interactive Feedback & Motion**:
  - Spring-driven (`spring()`) evaluation bar fluid fill transitions, animated arrow draw-in on the Compose board, pulsing emerald waveform indicator when the Coach is speaking, smooth `AnimatedVisibility` HUD collapse/expand, and informative empty states for Game Archive and BookSmith.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1: Hybrid Engine-to-LLM Pipeline (No Raw-FEN LLM Hallucination)**
  - *Chosen Approach*: The chess engine + Kotlin tactical analyzer always compute exact legal moves, MultiPV lines, move quality classification, square control maps, and tactical motifs (forks, pins, skewers, discovered attacks, hanging pieces, exposed king, back-rank threats) into a compact JSON payload passed to `LFM3-1.7B` (via `LiteRT-LM`) or the instant offline tactical synthesizer.
  - *Why*: 1.7B models excel at fluent, persona-driven natural language explanations from structured facts, whereas asking them to calculate moves from FEN produces illegal or hallucinated moves.
  - *Alternatives Considered*: Direct FEN prompting — rejected due to chess-rule inaccuracy and slow multi-turn reasoning.
- **Decision 2: Isolated Native Engine Service + Modular WebView Bridge**
  - *Chosen Approach*: Decouple chess evaluation, AI coaching, and TTS inside an isolated Android service/coroutine engine scope communicating with the Live Site WebView exclusively via a clean `@JavascriptInterface` / `evaluateJavascript` `CommLink` bridge (`acas_bridge.js` + `universal_board_drawer.js`).
  - *Why*: Mirrors A.C.A.S's decoupled two-context architecture while staying native to Android, preventing page reloads from killing engine state and ensuring non-blocking `pointer-events: none` visual overlays.
- **Decision 3: Local Room + DataStore Persistence (100% Offline Privacy)**
  - *Chosen Approach*: Store archived games, EloEye benchmark sessions, DoppelMaia custom profiles, and BookSmith repertoire nodes in **Room** (SQLite via KSP), and store UCI profiles, Ghost Mode, visual themes, font choice, i18n locale, and Fair Play acceptance in **DataStore Preferences**.
  - *Why*: Matches the 100% local on-device requirement with zero login friction, instant cold-start reads, and offline JSON/PGN backup via Android Storage Access Framework (SAF).
- **Decision 4: Immediate Offline Engines + Optional External WebSocket UCI & Model Downloader**
  - *Chosen Approach*: Ship a fast, pure-Kotlin alpha-beta + PeSTO evaluation & variant chess engine + Maia-style probabilistic human predictor directly inside the APK so evaluation works identically across `arm64-v8a` devices and `x86_64` streaming emulators on first launch, alongside an OkHttp WebSocket (`ws://`) client for external A.C.A.S `appServer` / native Stockfish servers and an in-app Hugging Face / SAF Model Manager for `LFM3-1.7B` (`.litertlm` / `.gguf`) and `Sherpa-ONNX` voice packs.
  - *Why*: Avoids multi-gigabyte APK bloat and ABI-specific native crash risks while giving power users full on-device LiteRT-LM inference, custom voice packs, and external Stockfish server connectivity.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

### Architecture & Component Diagram

```text
┌────────────────────────────────────────────────────────────────────────────┐
│                        ANDROID PRESENTATION LAYER                          │
│         Jetpack Compose (M3 Expressive) • Edge-to-Edge • Adaptive          │
├───────────────┬──────────────────┬──────────────────┬──────────────────────┤
│ Live Arena    │ Analysis Studio  │ Engines & Models │ A.C.A.S Tools        │
│ (WebView +    │ (ChessgroundX    │ (Multi-Engine,   │ (EloEye, DoppelMaia, │
│  CommLink +   │  Board, Variants │  UCI Deck, LFM3  │  BookSmith, Archive, │
│  BoardDrawer) │  & Coach Drawer) │  & TTS Manager)  │  Themes & i18n)      │
└───────┬───────┴────────┬─────────┴────────┬─────────┴──────────┬───────────┘
        │                │                  │                    │
        │     ┌──────────▼──────────────────▼──────────┐         │
        │     │     Shared StateFlow ViewModels        │◄────────┘
        │     │  (GameState, EngineState, CoachState)  │
        │     └──────────┬──────────────────┬──────────┘
        │                │                  │
┌───────▼──────────┐  ┌──▼───────────────┐  │  ┌─────────────────────────────┐
│ Isolated Engine  │  │ Hybrid AI Coach  │  │  │ Floating Overlay Service    │
│ Coordinator      │  │ & Voice Pipeline │  │  │ (SYSTEM_ALERT_WINDOW HUD +  │
│ (Foreground Svc) │  ├──────────────────┤  │  │  In-App Draggable HUD Pill) │
├──────────────────┤  │ Structured JSON  │  │  └─────────────────────────────┘
│ • Native Kotlin  │  │ Motif Analyzer   │  │
│   UCI & Variants │  │        ▼         │  │  ┌─────────────────────────────┐
│ • Maia Human     ├──► LiteRT-LM LFM3   │  └──► Local Persistence Layer     │
│   Predictor      │  │   (.litertlm)    │     ├─────────────────────────────┤
│ • BookSmith Hook │  │        OR        │     │ • Room DB (Games, EloEye,   │
│ • External ws:// │  │ Instant Tactical │     │   DoppelMaia, BookSmith)    │
│   UCI Client     │  │ Persona Fallback │     │ • DataStore (UCI Profiles,  │
│ • Square Control │  │        ▼         │     │   Ghost Mode, Font, i18n)   │
│   Heatmap Engine │  │ Sentence Chunker │     │ • App-Private Model Storage │
└──────────────────┘  │        ▼         │     │   (.litertlm/.gguf/.onnx)   │
                      │ Sherpa-ONNX /    │     └─────────────────────────────┘
                      │ Android TTS      │
                      └──────────────────┘
```

### Data Model & State

- **Chess & Evaluation State (`StateFlow`)**:
  - `ChessPosition`: Full board state, variant type (`Standard`, `Chess960`, `Crazyhouse`, `Atomic`, `ThreeCheck`, `KingOfTheHill`, `Horde`, `Antichess`, `RacingKings`), FEN, move history (SAN/UCI), captured piece deltas, checks count, and legal moves.
  - `EngineEvaluation`: Active engine profile ID, depth, centipawn score or mate-in-N, `MultiPV` ranked candidate lines, move quality classification (`Brilliant`, `Best`, `Good`, `Inaccuracy`, `Mistake`, `Blunder`), square control map (`Safe`, `Contested`, `EnemyControlled`), and concurrent Maia human-predicted opponent reply.
- **Structured Coach Payload & Persona State**:
  - `CoachPayload`: Matches the exact Stockfish-to-LFM3 schema (`side_to_move`, `user_last_move`, `move_quality`, `eval_before_cp`, `eval_after_cp`, `best_move_san`, `best_move_spoken`, `pv_line_spoken`, `tactical_motifs`, `opponent_threat`, `maia_human_prediction`).
  - `NpcPersona`: Grandmaster Tactician, Club Mentor, Gambiteer Trickster, Endgame Stoic — each with system prompt directives, voice pitch/rate, and tool-calling capabilities (`highlight_arrow`, `mark_threat_square`, `toggle_ghost_mode`, `explain_pv`).
- **Local Room Entities**:
  - `ArchivedGameEntity`: ID, source (`Live Chess.com`, `Lichess`, `Pychess`, `Analysis`), variant, white/black labels, result, PGN, final FEN, accuracy summary, timestamp.
  - `EloEyeSessionEntity`: ID, estimated ELO, Maia benchmark tier, accuracy %, blunders/brilliancies, moves tested, timestamp.
  - `DoppelMaiaProfileEntity`: ID, profile name, target ELO (1100–1900), aggression, sharpness, risk appetite, blunder realism, opening style.
  - `BookSmithEntryEntity`: ID, book name, position FEN key, UCI move, SAN move, weight, commentary.
- **DataStore Preferences**:
  - Fair play consent flag, active site URL, Ghost Mode toggle, Coach auto-speak toggle, active NPC persona ID, multi-engine UCI profiles (JSON), board theme, piece set, arrow palette, selected font (`Mona Sans`, `IBM Plex Sans`, `Rubik`), and i18n language code.

### Interactive Component & State Mapping

- **Fair Play Onboarding Modal** → Requires checking the acknowledgment box before enabling "Enter A.C.A.S Arena", persisting consent to DataStore and routing directly to Live Arena.
- **Live Site WebView + CommLink Bridge** → Selecting Chess.com / Lichess / Pychess loads the site, injects `acas_bridge.js` on page finish, listens for board `MutationObserver` FEN/move/orientation messages via `@JavascriptInterface`, triggers concurrent engine evaluation, pushes MultiPV arrows & heatmaps back to `universal_board_drawer.js` (respecting Ghost Mode), and updates the Live Tactical HUD & spoken Coach queue.
- **Analysis Studio Board** → Tap or drag-to-move validates legal moves for the selected variant, updates move history & captured piece delta, checks BookSmith first, runs active engines, animates MultiPV arrows + square control heatmap, classifies move quality, and feeds the Coach drawer.
- **Engines & Models Hub** → Adjusting any UCI slider/toggle immediately updates the active `EngineProfile` in DataStore and re-evaluates the current board; clicking Download on `LFM3-1.7B` or a `Sherpa-ONNX` voice pack streams files via OkHttp into app-private storage with cancellable progress; clicking Import launches `ActivityResultContracts.OpenDocument` (SAF) to load local `.litertlm`, `.gguf`, or `.onnx` files.
- **Floating HUD Overlay** → Tapping "System Overlay" checks `Settings.canDrawOverlays(context)`, guides the user to grant `SYSTEM_ALERT_WINDOW` if needed, and starts the foreground overlay service rendering a draggable compact pill (Eval, Best Move, Ghost toggle, Mute toggle). Tapping "In-App HUD" toggles a draggable overlay card inside the app with zero extra permissions.
- **A.C.A.S Tools Tabs** → EloEye runs interactive/automated sparring rounds against Maia tiers and saves ELO estimates to Room; DoppelMaia saves/activates custom personality profiles; BookSmith adds/merges repertoire moves and immediately activates them in engine lookup; Archive exports PGN/FEN and Settings exports/imports full JSON config snapshots via SAF.

### Key Sequences & Integrations

1. **Position Change → Concurrent Eval → Hybrid Coach → Sentence-Streaming TTS**:
   - `Board Move / WebView Mutation` → `BookSmith Lookup` + `Concurrent Engine Profiles (Objective + Maia + Optional WebSocket UCI)` → `Tactical Motif Extractor` builds `CoachPayload` JSON → `LiteRT-LM (LFM3-1.7B .litertlm)` streams tokens (or Instant Tactical Persona Fallback emits concise alert) → `Sentence Chunker` dispatches each completed sentence to `Sherpa-ONNX / Android TTS` queue.
2. **External A.C.A.S Server Integration (`ws://`)**:
   - OkHttp WebSocket client speaks UCI-over-WebSocket compatible with A.C.A.S `appServer` on localhost or LAN, with live connection status badge, reconnect control, and automatic fallback to built-in native evaluation if disconnected.
3. **Visual Polish Assets**:
   - Custom adaptive launcher icon (obsidian shield + glowing emerald chess knight crest), onboarding tactical hero art, and custom avatar art for the 4 NPC Coach personas generated and bundled cleanly in `res/drawable/`.
