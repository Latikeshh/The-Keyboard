# The Keyboard ⌨️✨

[![Android CI](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Language-Java%20%7C%20C%2B%2B%20%7C%20Kotlin%20DSL-blue.svg)](https://developer.android.com/guide/components/fundamentals)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-27%20%28Android%208.1%29-orange.svg)](https://developer.android.com/about/versions/oreo)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-36-blue.svg)](https://developer.android.com/about/versions/16)
[![NDK](https://img.shields.io/badge/NDK-C%2B%2B20%20%7C%20NEON-red.svg)](https://developer.android.com/ndk)
[![License](https://img.shields.io/badge/License-MIT-lightgrey.svg)](LICENSE)

**The Keyboard** is an advanced, privacy-first, offline-ready Android Input Method Editor (IME). Built specifically with modern Indian multilingual context in mind, it provides zero-latency (< 1ms) auto-correction, phrase prediction, Hinglish-to-Devanagari transliteration, custom shortcuts, GitHub dictionary dataset integration, real-time C++/Shader visual effects, custom canvas controls, typing analytics, and built-in interactive mini-games.

---

## 🌟 Key Features

### 🧠 1. Strict Offline AI Suggestion & Shortcut Engine
* **Sub-Millisecond (< 1ms) Suggestion Pipeline**: Zero-latency in-memory RAM caching (`ConcurrentHashMap`) offloaded to background threads for instant keystroke rendering.
* **Top-Priority Shortcut Hoisting**: Automatically resolves exact and partial text shortcuts (e.g., `brb` ➔ `Be right back!`, `idc` ➔ `I don't care`, `omw` ➔ `On my way!`) and hoists expansions to position #1 on top of the candidate bar.
* **GitHub Remote Dictionary Sync (`GitHubDictionaryDownloader`)**: Asynchronously downloads and updates the optimized SQLite dictionary database (`dictionary.db`) directly from [Latikeshh/dictionary](https://github.com/Latikeshh/dictionary).
* **SymSpell Spellchecking**: Symmetric Delete algorithm providing sub-millisecond edit distance lookup and spell correction.
* **N-Gram & Phrase Engine**: Contextual phrase prediction supporting English and Indic/Hinglish phrase models (`PhraseEngine`).
* **Smart Auto-Correct & Reranker**:
  * Multi-stage decision engine combining `WordShapeAnalyzer`, `SuggestionScorer`, and lightweight `NeuralEngine` candidate reranking.
  * Person Name Dictionaries partitioned from A–Z for accurate Indian name suggestions.
* **Strict Offline Safety Guard**: `WordSafetyGate` enforces strict rules (vowels presence, consonant cluster verification, mash detection, length heuristics) ensuring suggestions remain clean, safe, and accurate offline without leaking keystrokes.
* **Multilingual & Transliteration Support**:
  * **English**, **Hinglish**, **Hindi** (Devanagari), and **Marathi** script rules.
  * Real-time **Sanscript Transliteration** converting Hinglish inputs directly to Devanagari characters.
* **Emoji Intelligence**: Contextual and keyword-driven emoji lookup engine in English, Hindi, and Marathi.

---

### 🎨 2. Real-Time Hardware-Accelerated Rendering & UI System
* **Hardware-Accelerated Blur & Effects**:
  * Native C++ NDK layer (`boxblur`, `gauss_iir`, ARM NEON optimizations).
* **Standardized Laki UI Component Architecture**:
  * Uniform dark-mode theme system built with `BaseActivity`, `BaseSettingsActivity`, `LakiToolbar`, and `LakiText`.
  * Grouped preference sections and clean settings lists (`SettingsItemUI`, `DictionaryStatsViewBuilder`).
  * Edge-to-Edge window insets (`applyEdgeToEdgeInsets`) providing top padding below the system status bar.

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
* **Developer Secret Menu**: Hidden developer settings dashboard featuring real-time dictionary stats, language breakdowns, and component testing tools.
* **Quick Tools**: Built-in floating calculator activity, notification quick-reply testing, and custom font usages.
* **RGB & Custom Themes**: Real-time theme generator, height adjusters, highlight keys, spacebar text customizer, and night mode support.

---

## 🏗️ Architecture & Technology Stack

```
   ┌───────────────────────────────────────────────────────────────┐
   │                       Android System                          │
   └───────────────────────────────┬───────────────────────────────┘
                                   │
                         [ InputMethodService ]
                                   │
         ┌─────────────────────────┼─────────────────────────┐
         ▼                         ▼                         ▼
 ┌───────────────┐        ┌─────────────────┐       ┌─────────────────┐
 │   AI Engine   │        │   UI & Views    │       │   Native NDK    │
 ├───────────────┤        ├─────────────────┤       ├─────────────────┤
 │ • SymSpell    │        │ • Canvas Views  │       │ • C++ Gauss Blur│
 │ • RAM Cache   │        │ • LakiToolbar   │       │ • NEON Vector   │
 │ • Neural Rank │        │ • ListView UI   │       │ • Native Lib    │
 └───────┬───────┘        └─────────────────┘       └─────────────────┘
         │
         ▼
 ┌─────────────────┐
 │ Offline Datasets│
 ├─────────────────┤
 │ • SQLite DB     │
 │ • GitHub Sync   │
 │ • User DB       │
 └─────────────────┘
```

| Domain | Technology / Library |
| :--- | :--- |
| **Language** | Java 11, C++20, Kotlin DSL (Build Scripts) |
| **UI Framework** | Custom Android Canvas, Programmatic Laki Component Architecture |
| **Graphics & Drawing** | Android Canvas 2D, Palette API, Vector Icon Path Engine (`Icons.java`) |
| **Native Optimization** | CMake, NDK, ARM NEON SIMD |
| **Build System & CI** | Gradle Kotlin DSL (`build.gradle.kts`), AGP, GitHub Actions (`android.yml`) |
| **Data Persistence** | SQLite (`dictionary.db`, `user_dictionary.db`), SharedPreferences |
| **Remote Sync & Config** | GitHub Raw Repository Downloader (`GitHubDictionaryDownloader`) |

---

## 📁 Repository Structure

```
The-Keyboard/
├── .github/workflows/
│   └── android.yml                    # GitHub Actions CI build & verification workflow
├── app/
│   ├── build.gradle.kts                # Module build configuration (Kotlin DSL)
│   ├── proguard-rules.pro              # Release obfuscation & keep rules
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml    # App & IME manifest configuration
│       │   ├── cpp/                   # C++ Native NDK source files
│       │   │   ├── CMakeLists.txt     # CMake compilation script
│       │   │   ├── boxblur.cpp        # Native box blur algorithm
│       │   │   ├── gauss_iir.cpp      # Gaussian IIR filter
│       │   │   ├── gauss_iir_neon.cpp # ARM NEON accelerated Gaussian filter
│       │   │   └── native-lib.cpp     # JNI bindings
│       │   ├── assets/                # Local datasets & fallback asset files
│       │   ├── java/com/laki/keyboard/
│       │   │   ├── ai/                # SymSpell, N-Grams, Safety Gate, Neural Reranker, Loaders
│       │   │   ├── calci/             # Embedded Floating Calculator Evaluator
│       │   │   ├── core/              # InputMethodService (`LakiIME`) & Singleton Helpers
│       │   │   ├── games/             # WordBoard, AmazingBrick, Particle Systems
│       │   │   ├── ime/               # Keyboard Services (`BaseKeyboardSuggestionsService`)
│       │   │   ├── managers/          # UserDictionaryDatabase, KeyboardImprovementAdapter, Stats, Themes
│       │   │   ├── models/            # SettingsItem, KeyShow data models
│       │   │   ├── ui/                # Activities (`MainActivity`, `SecretMenu`, `AboutActivity`), Canvas & Components
│       │   │   └── utils/             # Helpers, DB Handlers, Adapters, Icon Path Generator (`Icons.java`)
│       │   └── res/                   # Layouts, Themes, Values, Drawables
├── DICTIONARY_GUIDE.md                # Guide for integrating Latikeshh/dictionary dataset
├── build.gradle.kts                   # Top-level build script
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
   * Enable **The Keyboard**.
   * Switch your active keyboard input method to **The Keyboard**.

---

## 📖 External Dataset Integration

This keyboard works seamlessly with the **`Latikeshh/dictionary`** dataset repository:
* Core dataset repo: [https://github.com/Latikeshh/dictionary](https://github.com/Latikeshh/dictionary)
* Detailed integration walkthrough: Check [DICTIONARY_GUIDE.md](DICTIONARY_GUIDE.md).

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
