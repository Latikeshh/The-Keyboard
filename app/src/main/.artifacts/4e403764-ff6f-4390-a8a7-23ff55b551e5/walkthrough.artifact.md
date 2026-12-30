# Walkthrough - Professional Context-Aware Suggestion Pipeline

## Changes

### AI Engine & Suggestion Orchestration
#### [AIEngine.java](file:///C:/Users/Latikesh/Desktop/LakiKeyboard/app/src/main/java/com/laki/keyboard/ai/engine/AIEngine.java)
- Restructured `getSuggestions()` with strict language branching at the top. When an Indic language (`en-hi` or `en-marathi`) is active, it runs pure 1-letter / multi-letter Devanagari transliteration and bypasses English dictionary lookups, English SymSpell lookups, and English chat shortcuts entirely.
- Added `getCurrentLanguage()` getter.

#### [KeyboardImprovementAdapter.java](file:///C:/Users/Latikesh/Desktop/LakiKeyboard/app/src/main/java/com/laki/keyboard/managers/KeyboardImprovementAdapter.java)
- Updated improvement logic so that prepending raw user-typed text as suggestion #1 is strictly limited to English mode (`"English".equals(lang)`), keeping Indic suggestion strips 100% pure Hindi/Marathi.

## Verification Results

### Automated Tests
- Gradle build `app:assembleDebug` completed successfully (`Build finished successfully.`).
