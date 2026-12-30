# Professional Context-Aware Suggestion Pipeline Plan (No Feature Compromise)

## Problem Analysis
Currently, when Indic language mode (`English - Hindi` / `English - Marathi`) is active, English dictionary database items, chat shortcuts, and raw user-typed Latin text bleed into the suggestion strip alongside Devanagari transliteration variants.
To achieve professional Gboard-style behavior without compromising any features (English mode, shortcuts, email/phone, 1-letter transliteration, cursor editing), we need a strict Context-Aware Suggestion Pipeline that isolates suggestion sources based on the active language.

## Proposed Changes

### [AI Engine & Suggestion Orchestration]
#### [MODIFY] [AIEngine.java](file:///C:/Users/Latikesh/Desktop/LakiKeyboard/app/src/main/java/com/laki/keyboard/ai/engine/AIEngine.java)
- Restructure `getSuggestions()` into clean language branches:
  - **Indic Mode (`en-hi` / `en-marathi`)**:
    - Run 1-letter / multi-letter Indic transliteration (`devanagariEngine.transliterate(currentWord)`).
    - Query Indic dictionary prefix items (if applicable) and user learned words.
    - **Exclude** English SymSpell lexicon lookups, English typo search, and English chat shortcuts (`omw`, `brb`, etc.) to guarantee 100% pure Hindi/Marathi suggestions.
  - **English Mode**:
    - Retain full English dictionary, SymSpell spellcheck, auto-correction, and chat shortcuts.

#### [MODIFY] [KeyboardImprovementAdapter.java](file:///C:/Users/Latikesh/Desktop/LakiKeyboard/app/src/main/java/com/laki/keyboard/managers/KeyboardImprovementAdapter.java)
- Ensure suggestion improvement logic respects language context:
  - In English mode, prepend exact/prefix shortcuts and user text cleanly.
  - In Indic mode, prioritize Devanagari transliteration variants as top suggestions without injecting raw English/Latin words into the suggestion strip.

## Verification Plan

### Automated Tests
- Gradle build verification (`app:assembleDebug`).

### Manual Verification
- Test pure English mode: verify shortcuts, spellcheck, and English suggestions work normally.
- Test Hindi/Marathi mode: verify instant 1-letter Devanagari suggestions appear, with zero English dictionary words or shortcuts bleeding into the suggestion strip.
