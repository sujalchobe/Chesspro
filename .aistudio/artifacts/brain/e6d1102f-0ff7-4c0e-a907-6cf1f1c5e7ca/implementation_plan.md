# A.C.A.S Mobile — Polish, Chess.com Visual Fidelity & PocketPal-Grade Advanced Studio

A targeted refinement and capability upgrade that fixes cross-screen theming and layout bugs, sharpens the existing color palette without overhauling screen layouts, loads authentic Chess.com HD piece sets (with offline vector fallback) and Chess.com-style character avatars for bots and coaches, and adds an Advanced Settings Hub with PocketPal-style local LLM hardware/sampling tweaks, optional cloud Gemini coaching via Firebase AI Logic, and a complete Voice/TTS Studio.

---

## User Review & Critical Decisions

> [!IMPORTANT]
> **Confirmed Phase 1 Preferences**
> - **Visual Polish Scope**: Refine colors, contrast, and visual rough spots while keeping the existing app layout and navigation structure intact.
> - **Chess.com Piece Sets**: Load official Chess.com HD piece artwork online (cached locally) with automatic offline vector fallback for all 8 styles (`Neo`, `Classic`, `Wood`, `Glass`, `Alpha`, `Metal`, `Gothic`, `Icy Sea`).
> - **LLM & Voice Architecture**: Keep full offline local LLM + device/Sherpa TTS controls, and add an optional **Gemini AI Coach** mode powered by Firebase AI Logic.
> - **Advanced Tweaks**: Include full PocketPal-inspired `llama.cpp` inference parameters (`CPU Threads`, `GPU Offload & Layers`, `Flash Attention`, `Context Size`, `Batch / Micro-Batch`, `KV Cache Quantization`, `mmap/mlock`, sampling controls, custom system prompt), a full Voice Studio, and Engine/Board power tweaks.

> [!NOTE]
> **Firebase AI Logic Setup Gate**: When you approve this plan and we move to implementation, enabling the optional **Gemini AI Coach** will briefly display the Firebase setup confirmation dialog once (no manual API key required; secured via Firebase App Check). If you ever choose to decline Firebase, the offline local LLM coach and all PocketPal/Voice tweaks still work 100% locally.

---

## 1. Overview & Core Concept

- **What It Does**: Eliminates visual inconsistencies and functional bugs across the app, upgrades board pieces and Bot/Coach avatars to match Chess.com's crisp visual identity, and introduces a dedicated **Advanced Settings Hub** where power users can tune every aspect of local LLM inference (modeled on PocketPal AI), optional Gemini cloud coaching, TTS voice synthesis, and chess engine/board behavior.
- **Target Audience / Persona**: Serious mobile chess players and tinkerers who want Chess.com-grade visual clarity on the board alongside deep, transparent control over their on-device engines, AI coach runtime, and voice feedback.
- **Key Value**: Transforms the app from feeling visually inconsistent into a cohesive, high-contrast chess companion while unlocking pro-grade PocketPal LLM performance knobs, system voice customization, and authentic Chess.com piece & character visuals.

---

## 2. User Experience & Visual Design

### Bug Hunt & Visual Roughness Audit (To Fix Immediately)
1. **Broken Theme Reactivity**: The Engines & Models screen and Onboarding screen currently hardcode dark-only color tokens, breaking readability in Alabaster Light and clashing with Espresso Walnut, Nordic Slate, Midnight Forest, and Burgundy Stone. Every screen will read exclusively from the active theme token set.
2. **Clashing Hardcoded Accents**: Hardcoded neon-magenta premove chips (`#E040FB`) collide with the matte palette and fail contrast checks in light themes. Premove accents will become a dedicated semantic theme token (`premoveAccent` / `premoveContainer` / `onPremoveContainer`) harmonized per theme.
3. **Muddy Surface Separation & Shadow Overhead**: Elevated cards, recessed wells, and background layers sit too close in luminance and allocate native blur paints per frame. We will recalibrate surface luminance steps, tighten hairline borders, and cache draw brushes/paints for crisp, clean depth without changing the layout.
4. **Compact Screen Clipping & Drag Bounds**:
   - Play Mode segmented pills (`Analyze` / `Play Bot` / `Coach Match`) can crowd on narrow screens — we will tighten internal spacing and use adaptive short labels with proper 48dp touch targets.
   - The Live Arena floating tactical pill currently clamps drag offsets to fixed pixel constants instead of actual viewport dimensions — we will bind drag clamping dynamically to measured container bounds.
   - The Live Arena vertical eval bar retains stale evaluation values when switching sites — we will reset cleanly to `0.0` until the new board FEN syncs.
5. **Interactive Promotion & Premove Edge Cases**: Ensure pawn promotions can either auto-promote to Queen (configurable in Advanced Tweaks) or open a clean piece-picker dialog, and guarantee bot turns cancel cleanly when switching modes or resetting.

### Visual Identity & Theme Refinement (Colors Only — Same Layout)
- **Aesthetic Direction**: Refined, high-contrast **Matte Charcoal & Chess Green** default (inspired by Chess.com's calm `#262421` / `#312E2B` surfaces and `#81B64C` primary green) while preserving all 6 selectable app themes with harmonized, WCAG-compliant contrast ratios.
- **Refined Default Color Tokens**:
  - `--background`: Deep warm charcoal (`#1A1917` to `#141311`) — eliminates cold muddy gray.
  - `--surface` / `--card`: Distinct stepped slate-charcoal (`#252320` surface, `#2E2C28` raised container, `#1C1B18` recessed well) with crisp `1dp` hairline borders (`#3A3732`).
  - `--primary`: Authentic Chess.com tactical green (`#81B64C` fill, `#9AD164` highlight, `#0F1A07` on-primary).
  - `--secondary`: Calm tournament sky-slate (`#5BA4CF`) for secondary actions and bot highlights.
  - `--accent-premove`: Harmonized royal orchid (`#B469E8` dark / `#7D35B5` light) with soft translucent containers so premove chips feel native instead of jarring neon.
  - `--destructive`: Balanced crimson (`#D9534F`) for threats and blunders.
- **Chess.com HD Piece Sets & Character Avatars**:
  - **Pieces**: All 8 Chess.com sets (`Neo`, `Classic`, `Wood`, `Glass`, `Alpha`, `Metal`, `Gothic`, `Icy Sea`) fetch crisp 150px transparent Chess.com piece sprites cached to disk and memory for instant zero-flicker canvas rendering, seamlessly falling back to upgraded vector silhouettes when offline. Settings previews display actual loaded Chess.com sprites on the active board theme.
  - **Bot & Coach Portraits**: Generate vibrant, Chess.com-style illustrated character avatars (clean vector-editorial portraits on rich color-blocked circular backdrops) so every Bot (`Martin`, `Emir`, `Nelson`, `Wendy`, `Antonio`, `Komodo GM`) and Coach (`Coach Danny`, `GM Vektor`, `Blitz Viper`, `Prof. Korolev`, plus additional coaches) has an unmistakable, friendly Chess.com personality instead of gloomy dark stock art.

### Key User Flows
1. **Piece & Avatar Experience**: Open Board or Settings -> switch between `Neo`, `Classic`, `Wood`, `Glass`, `Alpha`, `Metal`, `Gothic`, and `Icy Sea` -> authentic Chess.com HD pieces load and cache immediately on both the board and the swatch strip -> switch to `Play Bot` or `Coach Match` to see crisp Chess.com-style character portraits.
2. **Advanced LLM & PocketPal Hardware Studio**: Navigate to **Settings -> Advanced** (or **Engines & AI -> Advanced LLM Tuning**) -> choose Coach Runtime (`Offline Local LLM` vs `Cloud Gemini AI`) -> adjust PocketPal local parameters (`CPU Threads` auto-capped to device cores, `GPU Offload` + `GPU Layers`, `Flash Attention`, `Context Size n_ctx`, `Batch / uBatch`, `KV Cache K/V quant`, `mmap/mlock`, `Temperature`, `Top-P`, `Top-K`, `Min-P`, `Repeat Penalty`, `Max Tokens`, `Custom System Prompt`) -> see live estimated RAM footprint and active backend status badge.
3. **Voice & TTS Studio**: Open **Advanced -> Voice Studio** -> browse real installed Android TTS voices (with language badge and 1-tap `Test Voice` preview), adjust `Pitch`, `Speed`, `Volume`, `Queue Mode` (Interrupt vs Queue), and `Auto-Speak Filters` (Blunders only, Best Move, Premoves, Opening names).
4. **Live Gemini Coach Streaming**: When `Cloud Gemini AI` is selected, tapping any Coach tool or asking a question in Analysis Studio streams real chess explanations grounded in the active FEN and engine Multi-PV evaluation via Firebase AI Logic, with automatic failover and clear error surfacing if offline.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1: Hybrid Online-Cached Chess.com Piece Loader + Offline Vector Fallback**
  - *Chosen Approach*: Load official 150px PNG sprites from Chess.com's piece theme CDN (`images.chesscomfiles.com/chess-themes/pieces/{theme}/150/{piece}.png`), persist them into an internal disk + LRU bitmap cache, and draw them directly onto the Compose `Canvas` with bilinear filtering; fall back instantaneously to our procedural vector renderer while downloading or when offline.
  - *Why*: Matches Chess.com 1:1 visually with zero layout jitter, works smoothly during drag-and-drop and spring piece animations, and never leaves blank squares offline.
  - *Alternatives Considered*: Hand-tracing 96 bespoke SVG paths (8 sets × 12 pieces) would still look slightly off compared to Chess.com's Wood/Glass/Metal/Icy Sea shading.

- **Decision 2: Dual-Mode Coach Runtime (Local PocketPal-Tuned Config + Optional Firebase AI Logic Gemini)**
  - *Chosen Approach*: Keep the zero-latency offline coach & imported local model runtime as the default, while offering an optional toggle to **Gemini AI** via **Firebase AI Logic** (`gemini-4-hydrogen` at `ThinkingLevel.LOW` with automatic 25s/35s split-timeout failover to `gemini-3.5-flash-lite` at `ThinkingLevel.MINIMAL`, protected by Firebase App Check).
  - *Why*: Gives users true generative Grandmaster chess coaching without managing API keys, while preserving 100% offline reliability and full PocketPal parameter portability for local GGUF/LiteRT model packs.
  - *Alternatives Considered*: Direct REST calls with manual user API keys (less secure and worse UX than Firebase AI Logic + App Check).

- **Decision 3: PocketPal-Grade Inference Configuration Schema**
  - *Chosen Approach*: Persist a complete `LlmRuntimeConfig` and `VoiceStudioConfig` in DataStore (also included in JSON Export/Restore), reflecting `llama.cpp`/`llama.rn` parameters (`n_ctx`, `n_batch`, `n_ubatch`, `n_threads`, `n_gpu_layers`, `flash_attn`, `cache_type_k`, `cache_type_v`, `use_mmap`, `use_mlock`, `temperature`, `top_p`, `top_k`, `min_p`, `repeat_penalty`, `max_tokens`, `custom_system_prompt`) alongside a live device RAM/CPU estimator and active application to Gemini `generationConfig` + local inference engine payloads.
  - *Why*: Matches the exact mental model and knobs PocketPal AI users expect, makes local model imports ready for hardware-tuned inference, and applies sampling/prompt settings live to both local and Gemini responses.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

### System Architecture & Component Diagram

```text
┌──────────────────────────────────────────────────────────────────────────────┐
│                         ACAS MOBILE UI SHELL (Compose)                       │
│  Unified Semantic Theme Tokens (6 Palettes, zero hardcoded dark constants)   │
├───────────────┬───────────────────┬─────────────────────┬────────────────────┤
│  Live Arena   │  Analysis Studio  │  Engines & AI Lab   │ Settings & Tools   │
│  - WebView    │  - Board Canvas   │  - Multi-Engine UCI │ - Themes & Boards  │
│  - Vert Eval  │  - Play Bot (6)   │  - Model Pack SAF   │ - 8 Chess.com Sets │
│  - Bound Pill │  - Coach Match    │  - PocketPal Quick  │ - Coaches Gallery  │
│  - Premoves   │  - Premove Chain  │    Hardware Status  │ - ADVANCED HUB (*) │
└───────┬───────┴─────────┬─────────┴──────────┬──────────┴─────────┬──────────┘
        │                 │                    │                    │
        ▼                 ▼                    ▼                    ▼
┌──────────────────────────────────────────────────────────────────────────────┐
│                     CENTRALIZED VIEWMODEL & STATE FLOWS                      │
│  StudioUiState │ LiveArenaUiState │ AcasSettings (DataStore) │ ModelStates   │
└───────┬───────────────────────┬──────────────────────────┬───────────────────┘
        │                       │                          │
        ▼                       ▼                          ▼
┌────────────────────┐ ┌────────────────────────┐ ┌────────────────────────────┐
│ CHESS.COM PIECE    │ │ HYBRID COACH RUNTIME   │ │ VOICE & TTS STUDIO         │
│ BITMAP CACHE       │ │                        │ │                            │
│ - OkHttp + Disk    │ │ [Offline Mode]         │ │ - Android TTS Voice Enum   │
│   LRU Cache        │ │  LFM3 / Local GGUF     │ │   (Locale + Name Picker)   │
│ - 8 Chess.com CDN  │ │  + PocketPal Config    │ │ - Sherpa-ONNX Backend      │
│   Sprite Sets      │ │  (Threads/GPU/FA/KV)   │ │ - Pitch / Rate / Volume    │
│ - Vector Fallback  │ │                        │ │ - Queue vs Interrupt Mode  │
│                    │ │ [Cloud Gemini Mode]    │ │ - Event Speak Filters      │
│ CHESS.COM AVATARS  │ │  Firebase AI Logic     │ │                            │
│ - Bundled Portrait │ │  + App Check           │ └────────────────────────────┘
│   Assets (Bots &   │ │  gemini-4-hydrogen LOW │
│   Coaches)         │ │  -> flash-lite MINIMAL │
└────────────────────┘ └────────────────────────┘
```

### Data Model & State Extensions
- **Theme Tokens (`AcasAppThemePalette`)**: Add semantic `premoveAccent`, `premoveContainer`, `onPremoveContainer`, and recalibrated stepped surface/outline values across all 6 palettes; remove direct references to static dark constants across all screens.
- **PocketPal LLM Config (`LlmAdvancedConfig`, persisted via DataStore & JSON Backup)**:
  - Backend: `coachBackendMode` (`LOCAL_OFFLINE` | `GEMINI_CLOUD`), `geminiModelId` (`gemini-4-hydrogen` | `gemini-3.5-flash-lite` | `gemini-3.8-flash`), `geminiThinkingLevel` (`LOW` | `MEDIUM` | `MINIMAL` validated per model).
  - Hardware & Context (PocketPal `llama.cpp` parity): `cpuThreads` (`1..Runtime.availableProcessors()`), `gpuOffloadEnabled`, `gpuLayers` (`0..99`), `flashAttentionMode` (`OFF` | `ON` | `AUTO`), `contextSize` (`512..8192`), `batchSize` (`128..1024`), `microBatchSize` (`64..512`), `kvCacheTypeK` & `kvCacheTypeV` (`f16` | `q8_0` | `q4_0`), `useMmap`, `useMlock`, `keepModelInMemory`, `autoOffloadLowMem`.
  - Sampling & Prompting: `temperature` (`0.0..1.5`), `topP` (`0.1..1.0`), `topK` (`1..100`), `minP` (`0.0..0.5`), `repeatPenalty` (`1.0..1.5`), `maxPredictTokens` (`64..2048`), `customSystemPrompt`.
- **Voice Studio Config (`VoiceAdvancedConfig`, persisted via DataStore)**:
  - `selectedSystemVoiceName` (real device TTS voice identifier or `"system_default"`), `voicePitch` (`0.6..1.5`), `voiceSpeed` (`0.6..1.8`), `voiceVolume` (`0.0..1.0`), `interruptPreviousSpeech`, `speakBestMove`, `speakBlundersOnly`, `speakOpeningNames`, `speakNaturalNotation`.
- **Engine & Board Power Tweaks (persisted via DataStore)**:
  - `autoPromoteQueen`, `evalBarMaxPawns` (`4 / 8 / 12`), `premoveSafetyThresholdCp`, `globalEngineContempt` (`-100..100`), `moveOverheadMs`, `defaultLiteShieldEnabled`.

### Interactive Component & State Mapping
- **Piece Sprite Loader**: When `selectedPieceStyleId` changes, `ChessComPieceSpriteCache` resolves all 12 `(color, pieceType)` bitmaps from memory -> disk cache -> Chess.com CDN (`images.chesscomfiles.com` with `www.chess.com` fallback), emitting a recomposition tick per loaded set so both the main board and the Settings 8-set preview cards smoothly swap from vector fallback to crisp Chess.com HD sprites with zero UI blocking.
- **Advanced Settings Hub**: Added as a dedicated **Advanced** sub-tab inside Settings (and reachable via a quick button from Engines & AI), organized into collapsible cards:
  1. **AI Coach Backend & Gemini Model** (Backend toggle, Gemini model & thinking level selector, live connection/App Check status).
  2. **PocketPal Local LLM Hardware** (CPU core gauge + thread slider, GPU offload switch & layers slider, Flash Attention 3-way selector, Context/Batch/uBatch chips, KV Cache K/V quant pills, mmap/mlock toggles, live RAM estimate).
  3. **LLM Sampling & Prompting** (Temperature, Top-P, Top-K, Min-P, Repeat Penalty, Max Tokens sliders + editable Custom System Prompt + Reset Preset button).
  4. **Voice & TTS Studio** (Live enumerated device TTS voice picker with search/filter + Test Voice button, Pitch/Rate/Volume sliders, Interrupt vs Queue toggle, Speech Event Filters).
  5. **Engine & Board Power Tweaks** (Auto-Promote Queen toggle + in-game Promotion Picker dialog when disabled, Eval Bar pawn cap, Contempt, Move Overhead, Premove Safety threshold, Reset All Defaults).
- **Firebase AI Logic Integration Flow**:
  - Provision `ai_logic` via Firebase RPC after user consent, wire `configureAppCheck(this, intent)` in `MainActivity.onCreate()` prior to `setContent`, initialize `Firebase.ai.generativeModel(...)` lazily with user-selected sampling (`temperature`, `topP`, `topK`, `maxOutputTokens`), validated `thinkingConfig`, and split-timeout failover (`25s -> 35s`), streaming chunks straight into the Coach chat drawer and TTS voice stream with full error propagation.
