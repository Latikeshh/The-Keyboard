Smart AutoCorrect Module
========================

Goals
-----
- Improve typo correction quality without breaking suggestion flow.
- Prevent aggressive wrong corrections (for example, typo -> unrelated word).
- Use strict confidence + margin checks before auto-correcting.

Design
------
- `AutoCorrectDecisionEngine`: final accept/reject logic.
- `AutoCorrectScorer`: ranks correction candidates.
- `WordShapeAnalyzer`: typo-shape compatibility checks.
- `AutoCorrectPolicy`: centralized thresholds.

Safety Features
---------------
- Dynamic max edit distance by word length.
- First-character compatibility (exact or keyboard-neighbor).
- Length delta limit.
- Score threshold and winner-margin threshold.
- Learned corrections require minimum repetition count before use.
