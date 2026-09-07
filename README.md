# Context Flow Lab

> A real-time conversational AI playground and diagnostic laboratory showcasing multi-turn context tracking, anaphora/pronoun resolution, and transparent state visualization in Jetpack Compose and Gemini.

[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Kotlin-2.0+-purple.svg)](https://kotlinlang.org)
[![UI](https://img.shields.io/badge/Jetpack%20Compose-Material%203-blue.svg)](https://developer.android.com/jetpack/compose)
[![AI](https://img.shields.io/badge/Gemini%20API-2.5%20Flash-orange.svg)](https://ai.google.dev/)

---

## Overview

In traditional conversational interfaces, users frequently encounter "context amnesia"—where the model loses track of pronouns, active subjects, or prior constraints across successive dialogue turns.

**Context Flow Lab** addresses this by pairing large language models with a transparent **Context Resolution Engine** and an interactive **Context Inspector**. Users can observe how conversational context evolves in real time:
- Tracking named entities across turns
- Disambiguating references and pronouns (*"which one is lighter"*, *"how about battery life"*, *"where should we stay there"*)
- Monitoring dialogue intents and active topic shifts
- Inspecting the raw resolved query sent downstream before response generation

---

## Key Features

### 🔍 Transparent Context Engine & State Inspector
- **Real-Time State Tracking**: Monitors `Turn Number`, `Active Topic`, `Tracked Entities`, `Last User Intent`, and `Unresolved References`.
- **Context Delta & Diagnostics**: Shows exactly why and how an ambiguous or elliptical follow-up was rewritten into a fully qualified query.
- **Inspect Drawer / Split-Pane**: View the conversation and context telemetry side-by-side on wide screens/tablets, or toggle the Inspector on mobile devices.

### 🧠 Dual-Engine Resolution Architecture
- **Cloud AI (Gemini 2.5 Flash / 1.5 Flash)**: When an API key is configured, uses Gemini structured JSON generation to extract entities, resolve elliptical queries, and synthesize contextual answers.
- **High-Fidelity On-Device Fallback Engine**: If offline or without an API key, the built-in heuristic context engine executes entity extraction, intent classification, pronoun resolution, and factual responses seamlessly without failing.
- **Instant Math & Expression Evaluator**: Immediate zero-latency evaluation for arithmetic, percentages, and numerical comparisons.

### 🎯 Pre-Loaded Benchmark Scenarios
Quick-launch common multi-turn conversational challenges to test context retention:
1. **Headphones Comparison**: Resolves comparative pronouns and elliptical questions (*"Comparing Sony WH-1000XM5 and Bose QC Ultra"* $\rightarrow$ *"Which one is lighter?"* $\rightarrow$ *"How about battery life?"* $\rightarrow$ *"Does the first one fold flat?"*).
2. **Kyoto Trip Planning**: Resolves spatial constraints and itineraries (*"5-day trip to Kyoto"* $\rightarrow$ *"Best neighborhood to stay?"* $\rightarrow$ *"Are there traditional ryokans with private onsens there?"* $\rightarrow$ *"How do we get to Nara from there?"*).
3. **Mac Bluetooth Diagnostics**: Troubleshoots device connectivity with negative constraint accumulation (*"Headphones won't connect to MacBook"* $\rightarrow$ *"Already tried restarting and turning Bluetooth off"* $\rightarrow$ *"LED blinks blue twice"*).
4. **EV Comparison**: Compares electric vehicles, range, charging speeds, and federal incentives.

### 🎨 Clean Material Design 3 Experience
- **Adaptive Layout**: Responsive single-pane or dual-column list-detail split view adapting to compact phones, foldables, and large screens.
- **IME & Keyboard Handling**: Edge-to-edge layout with `windowSoftInputMode="adjustResize"` to ensure the message input bar docks naturally above the virtual keyboard.
- **Theme Support**: Seamless Dynamic Dark Mode and Light Mode with high-contrast typography and accessible touch targets.

---

## Architecture

The project follows modern Android architecture (MVVM, Clean Architecture, Jetpack Compose):

```
app/src/main/java/com/example/
├── MainActivity.kt               # Entry point, Adaptive Scaffold & Window Insets
├── engine/
│   └── ContextFlowEngine.kt      # Core context extraction, query resolution & on-device engine
├── model/
│   ├── ChatMessage.kt            # Message entity & role modeling
│   ├── ContextState.kt           # Tracked state (turn, topic, entities, intents)
│   └── ScenarioPreset.kt         # Pre-configured test scenarios
├── network/
│   └── GeminiApiClient.kt       # Retrofit service client for Gemini 2.5 Flash & 1.5 Flash
└── ui/
    ├── ContextFlowViewModel.kt   # UI state holder & state flow management
    ├── components/
    │   ├── ChatView.kt           # Bubble stream, resolved query tags, & turn history
    │   ├── ContextInspector.kt   # Live state telemetry cards & chip lists
    │   ├── InputBar.kt           # Dynamic input field with send & preset launchers
    │   └── TopBar.kt             # Status indicators, theme switch, & reset controls
    └── theme/
        ├── Color.kt              # M3 color tokens
        ├── Theme.kt              # MaterialTheme definition with dark/light palettes
        └── Type.kt               # Typography scale
```

---

## Getting Started

### Prerequisites
- **Android Studio**: Ladybug (2024.2.1) or newer
- **Android SDK**: Compile SDK `35`, Target SDK `35`, Min SDK `26`
- **JDK**: Java 17+

### Configuration (Gemini API Key)

The app works completely out of the box with its built-in on-device context resolution engine. To enable live cloud responses via Gemini:

1. Obtain a Gemini API key from [Google AI Studio](https://aistudio.google.com/).
2. Create a `.env` file in the root directory (or use the AI Studio Secrets panel):
   ```bash
   cp .env.example .env
   ```
3. Add your key to `.env`:
   ```properties
   GEMINI_API_KEY=your_actual_api_key_here
   ```
4. Sync and build the project in Android Studio or using Gradle.

### Building & Running

Run the debug build via Gradle:
```bash
gradle assembleDebug
```

To run local unit and Robolectric tests:
```bash
gradle :app:testDebugUnitTest
```

---

## How Context Flow Works

Here is a standard example of multi-turn dialogue tracking in action:

| Turn | User Raw Input | Resolved Query (Sent to LLM) | Tracked Entities | Detected Intent |
|:---:|:---|:---|:---|:---:|
| **1** | *"I'm comparing the Sony WH-1000XM5 and Bose QuietComfort Ultra."* | *Same* | `[Sony WH-1000XM5, Bose QuietComfort Ultra]` | `compare` |
| **2** | *"Which one is lighter?"* | *"Which device is lighter: Sony WH-1000XM5 vs Bose QuietComfort Ultra?"* | `[Sony WH-1000XM5, Bose QuietComfort Ultra]` | `compare` |
| **3** | *"And the battery life?"* | *"What is the battery life and charging speed for Sony WH-1000XM5 and Bose QuietComfort Ultra?"* | `[Sony WH-1000XM5, Bose QuietComfort Ultra]` | `follow_up` |
| **4** | *"Does the first one fold flat for travel?"* | *"Does the Sony WH-1000XM5 fold completely flat for travel?"* | `[Sony WH-1000XM5, Bose QuietComfort Ultra]` | `follow_up` |

---

## License

This project is licensed under the Apache License 2.0. See the `LICENSE` file for details.
