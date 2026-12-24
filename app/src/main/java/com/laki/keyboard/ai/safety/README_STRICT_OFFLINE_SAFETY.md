Strict Offline Safety Pipeline
==============================

Purpose
-------
This package prevents accidental typo/noise words from being permanently saved
to the user dictionary.

How It Works
------------
1. `WordSafetyGate` runs strict rules (length, characters, repeats, mash patterns, vowel/consonant balance).
2. `StrictOfflineLearningGuard` stages new words in DB table `pending_words`.
3. A word is only promoted after `WordSafetyConfig.REQUIRED_CONFIRMATIONS` commits.
4. After promotion, `UserDictionaryDatabase.learnWord` persists it.

Integration Points
------------------
- `AIEngine.learnWord(...)` (primary learning flow)
- `UserDictionaryDatabase.learnWord(...)` (fallback guard, defensive layer)

Tables
------
- `learned_words`: final accepted words
- `pending_words`: staged candidates awaiting confirmations

