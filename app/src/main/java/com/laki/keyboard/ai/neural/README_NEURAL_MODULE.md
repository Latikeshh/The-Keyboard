Neural Module (Optional, Easy Disable)
======================================

Purpose
-------
Provide optional neural-style reranking for suggestions while keeping core logic safe.

Feature Flag
------------
- Neural module is now built-in and enabled by default.
- No settings toggle is exposed in UI.

Disable Path
------------
- No user-facing toggle.
- If needed for debugging, disable in code by changing `NeuralFeatureFlags.isNeuralEnabled(...)`.

Package Layout
--------------
- `config`: feature flags
- `core`: neural engine facade
- `model`: neural input/output models
- `features`: extracted signals
- `inference`: lightweight inference
- `ranking`: reranking logic
- `storage`: profile/weights loader
- `eval`: internal metrics
