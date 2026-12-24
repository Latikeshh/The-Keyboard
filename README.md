# The Keyboard (LakiKeyboard) ⌨️✨

[![Android CI](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin%20%7C%20Java%20%7C%20C%2B%2B-blue.svg)](https://kotlinlang.org/)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-27%20%28Android%208.1%29-orange.svg)](https://developer.android.com/about/versions/oreo)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-36-blue.svg)](https://developer.android.com/about/versions/16)
[![NDK](https://img.shields.io/badge/NDK-C%2B%2B20%20%7C%20NEON-red.svg)](https://developer.android.com/ndk)
[![License](https://img.shields.io/badge/License-MIT-lightgrey.svg)](LICENSE)

**The Keyboard** is an advanced, privacy-first, offline-ready Android Input Method Editor (IME). Built specifically with modern Indian multilingual context in mind, it provides zero-latency auto-correction, phrase prediction, Hinglish-to-Devanagari transliteration, real-time C++/Shader visual effects, custom canvas controls, typing analytics, and built-in interactive mini-games.

---

## 🌟 Key Features

### 🧠 1. Strict Offline AI Suggestion & Correction Engine
* **SymSpell Spellchecking**: Symmetric Delete algorithm providing sub-millisecond edit distance lookup and spell correction.
* **N-Gram & Phrase Engine**: Contextual phrase prediction supporting English and Indic/Hinglish phrase models.
* **Smart Auto-Correct & Reranker**:
  * Multi-stage decision engine combining `WordShapeAnalyzer`, `SuggestionScorer`, and lightweight neural candidate reranking.
  * Person Name Dictionaries partitioned from A–Z for accurate Indian name suggestions.
* **Strict Offline Safety Guard**: `WordSafetyGate` enforces strict rules (vowels presence, consonant cluster verification, mash detection, length heuristics) ensuring suggestions remain clean, safe, and accurate offline without leaking keystrokes.
* **Multilingual & Transliteration Support**:
  * **English**, **Hinglish**, **Hindi** (Devanagari), and **Marathi** script rules.
  * Real-time **Sanscript Transliteration** converting Hinglish inputs directly to Devanagari characters.
* **Emoji Intelligence**: Contextual and keyword-driven emoji lookup engine in English, Hindi, and Marathi.

---

### 🎨 2. Real-Time Liquid Glass & Shader UI
* **Hardware-Accelerated Blur & Effects**:
  * Native C++ NDK layer (`boxblur`, `gauss_iir`, ARM NEON optimizations).
  * Android 14+ Runtime Shader integration (`Shaders.kt`, chromatic aberration, dispersion maps, displacement maps, edge highlighting).
* **Liquid Glass Design System**:
  * Customizable glass components including `LiquidGlassButton`, `LiquidGlassChip`, `LiquidGlassTabBar`, `LiquidGlassDialogBuilder`, `LiquidGlassToast`, `LiquidGlassView`, and `LiquidGlassFab`.
  * Seamless Compose-to-View bridge (`LiquidGlassComposeBridge.kt`).

---

### 📊 3. Interactive Typing Analytics & Graphs
Visualize typing performance with real-time custom canvas graphs:
* **Accuracy & Speed**: `AccuracyBarGraph`, `SpeedTrendGraph`, `StepGraph`.
* **Behavior & Rhythm**: `RhythmWaveGraph`, `HourlyUsageGraph`, `ErrorScatterGraph`, `HeatMapGraph`.
* **Vocabulary & Profile**: `LexiconChartGraph`, `RadarChartGraph`, `PieChartGraph`, `DnaGraphInfo`.

---

### 🎮 4. Built-in Keyboard Mini-Games
Play quick games directly on or above the keyboard area to improve finger dexterity and accuracy:
* **WordBoard**: Interactive word puzzle game with level progress and validation logic.
* **Amazing Brick**: Fast-paced arcade physics game integrated with custom canvas UI rendering.
* **Stats & Scoreboards**: Integrated `StatsManager`, `StatsActivity`, and screenshot scoreboard rendering.

---

### 🛠️ 5. Utility Suite & Customization
* **Clipboard Manager**: Local SQLite-backed clipboard (`KeyboardDatabaseHelper`) with quick-insert history.
* **Quick Tools**: Built-in floating calculator activity, notification quick-reply testing, and custom font usages.
* **RGB & Custom Themes**: Real-time theme generator, height adjusters, highlight keys, spacebar text customizer, and night mode support.

---

## 🏗️ Architecture & Technology Stack

```
   ┌───────────────────────────────────────────────────────────────┐
   │                       Android System                          │
   └───────────────────────────────┬───────────────────────────────┘
                                   │
                           [ LakiIME Service ]
                                   │
         ┌─────────────────────────┼─────────────────────────┐
         ▼                         ▼                         ▼
 ┌───────────────┐        ┌─────────────────┐       ┌─────────────────┐
 │   AI Engine   │        │   UI & Glass    │       │   Native NDK    │
 ├───────────────┤        ├─────────────────┤       ├─────────────────┤
 │ • SymSpell    │        │ • Canvas Views  │       │ • C++ Gauss Blur│
 │ • N-Gram Engine│        │ • Compose M3    │       │ • NEON Vector   │
 │ • Neural Rank │        │ • AGSL Shaders  │       │ • Chromatic Abs │
 └───────┬───────┘        └─────────────────┘       └─────────────────┘
         │
         ▼
 ┌─────────────────┐
 │ Offline Datasets│
 ├─────────────────┤
 │ • SQLite DB     │
 │ • Word JSONs    │
 │ • Person Names  │
 └─────────────────┘
```

| Domain | Technology / Library |
| :--- | :--- |
| **Language** | Kotlin, Java 11, C++20 |
| **UI Framework** | Custom Android Canvas, Jetpack Compose (Material 3) |
| **Graphics & Shaders** | Android AGSL RuntimeShader, Palette API |
| **Native Optimization** | CMake, NDK, ARM NEON SIMD |
| **Build System** | Gradle Kotlin DSL (`build.gradle.kts`), AGP |
| **Data Persistence** | SQLite, JSON Asset Partitioning, SharedPreferences |
| **Remote Sync & Config** | Firebase BOM (Remote Config & Analytics), GitHub Dataset Downloader |

---

## 📁 Repository Structure

```
The-Keyboard/
├── app/
│   ├── build.gradle.kts                # Gradle build script (Kotlin DSL)
│   ├── proguard-rules.pro              # Release obfuscation & keep rules
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml    # App & IME manifest configuration
│       │   ├── cpp/                   # C++ Native NDK source files
│       │   │   ├── CMakeLists.txt     # CMake compilation script
│       │   │   ├── boxblur.cpp        # Native box blur algorithm
│       │   │   ├── gauss_iir.cpp      # Gaussian IIR filter
│       │   │   ├── gauss_iir_neon.cpp # ARM NEON accelerated Gaussian filter
│       │   │   └── chromatic_aberration.cpp # Shader post-processing
│       │   ├── assets/                # Dictionary databases, datasets, & word lists
│       │   ├── java/com/laki/keyboard/
│       │   │   ├── ai/                # SymSpell, N-grams, Safety Gate, Neural Reranker
│       │   │   ├── core/              # LakiIME InputMethodService implementation
│       │   │   ├── games/             # WordBoard, AmazingBrick, Particle Systems
│       │   │   ├── managers/          # Theme, Contact, Email, Stats, Analytics
│       │   │   ├── ui/                # Activities, Canvas Views, Liquid Glass, Graphs
│       │   │   └── utils/             # Helpers, DB Handlers, Adapters, SVG parsers
│       │   └── res/                   # Layouts, Themes, Values, Drawables
├── DICTIONARY_GUIDE.md                # Guide for integrating Latikeshh/dictionary dataset
├── build.gradle.kts                   # Top-level build file
├── settings.gradle.kts                # Project settings
└── README.md                          # Project documentation
```

---

## 🚀 Getting Started

### Prerequisites
* **Android Studio**: Ladybug / 2024.2.1 or newer.
* **Android NDK**: NDK r25 or higher installed via Android Studio SDK Manager.
* **JDK**: OpenJDK 11 or 17.

### Building & Running

1. **Clone the repository**:
   ```bash
   git clone https://github.com/Latikeshh/The-Keyboard.git
   cd The-Keyboard
   ```

2. **Open in Android Studio**:
   * Open Android Studio and choose **Open an existing project**.
   * Select the `The-Keyboard` folder.

3. **Build the Project**:
   * Run Gradle sync: `./gradlew assembleDebug`
   * To build the release APK with Proguard/Minification enabled:
     ```bash
     ./gradlew assembleRelease
     ```

4. **Install on Device**:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

5. **Enable the Keyboard on Android**:
   * Open **Settings** → **System** → **Languages & Input** → **On-screen keyboard**.
   * Enable **The Keyboard / LakiKeyboard**.
   * Switch your active keyboard input method to **The Keyboard**.

---

## 📖 External Dataset Integration

This keyboard works seamlessly with the **`Latikeshh/dictionary`** dataset repository:
* Core dataset repo: [https://github.com/Latikeshh/dictionary](https://github.com/Latikeshh/dictionary)
* Detailed integration walkthrough: Check [DICTIONARY_GUIDE.md](file:///C:/Users/Latikesh/Desktop/LakiKeyboard/DICTIONARY_GUIDE.md).

---

## 🤝 Contributing

Contributions, bug reports, and feature requests are welcome!
1. Fork the project.
2. Create your feature branch (`git checkout -b feature/AmazingFeature`).
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`).
4. Push to the branch (`git push origin feature/AmazingFeature`).
5. Open a Pull Request.

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
