package com.laki.keyboard.ime;

import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import com.laki.keyboard.ai.correction.CorrectionLearner;
import com.laki.keyboard.ai.engine.AIEngine;
import com.laki.keyboard.ai.suggestions.SuggestionScorer;
import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.managers.StatsManager;
import com.laki.keyboard.models.Key;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.ui.icon.IconType;

import java.util.ArrayList;
import java.util.List;

/**
 * Input and action handling layer, built on top of lifecycle and suggestion services.
 */
public abstract class BaseKeyboardService extends BaseKeyboardSuggestionsService {

    @Override
    public void onKey(Key key) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;

        if (key.type != Key.Type.BACKSPACE) {
            CorrectionLearner correctionLearner = AIEngine.getInstance().getCorrectionLearner();
            if (correctionLearner != null) {
                correctionLearner.cancelAutoCorrectionBackspaceUndo();
            }
        }

        KeyboardAnalyticsTracker.getInstance().recordKeyPress(key.label);
        if (key.type == Key.Type.BACKSPACE) {
            KeyboardAnalyticsTracker.getInstance().recordBackspace();
        }
        if (key.type == Key.Type.CHARACTER || key.type == Key.Type.SPACE) {
            StatsManager.getInstance().recordKeyPress(key.label);
        }
        switch (key.type) {
            case CHARACTER:
                handleCharacterInput(ic, key.label);
                break;
            case SPACE:
                boolean autoCorrected = handleAutoCorrect(ic);
                commitComposingText(ic);
                commitAndLearn(ic, " ");
                if (autoCorrected) {
                    CorrectionLearner correctionLearner = AIEngine.getInstance().getCorrectionLearner();
                    if (correctionLearner != null) {
                        correctionLearner.armAutoCorrectionBackspaceUndo();
                    }
                }
                break;
            case BACKSPACE:
                handleBackspace(ic);
                break;
            case ENTER:
                handleAutoCorrect(ic);
                commitComposingText(ic);
                emailManager.onInputCompleted(ic, getCurrentInputEditorInfo());
                phoneNoManager.onInputCompleted(ic, getCurrentInputEditorInfo());
                commitAndLearn(ic, "\n");
                break;
            case EMOJI:
                commitComposingText(ic);
                if (rootLayout != null) rootLayout.showEmojiView();
                break;
            default:
                break;
        }
    }

    protected void handleCharacterInput(InputConnection ic, String label) {
        if (ic == null || label == null) return;
        boolean isIndic = "English - Hindi".equals(currentLanguage) || "English - Marathi".equals(currentLanguage);
        try {
            if (isIndic) {
                composingText.append(label);
                List<SuggestionScorer.ScoredSuggestion> suggestions = AIEngine.getInstance().getSuggestions(composingText.toString(), 0);
                if (suggestions != null && !suggestions.isEmpty()) {
                    ic.setComposingText(suggestions.get(0).word, 1);
                } else {
                    ic.setComposingText(composingText.toString(), 1);
                }
                updateSuggestions();
                if (rootLayout != null) rootLayout.showSuggestions();
            } else {
                ic.commitText(label, 1);
                updateSuggestions();
                if (label.length() == 1 && Character.isLetterOrDigit(label.charAt(0))) {
                    if (rootLayout != null) rootLayout.showSuggestions();
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Error handling character input", e);
            try {
                ic.commitText(label, 1);
            } catch (Exception ignored) {}
        }
    }

    protected void handleBackspace(InputConnection ic) {
        if (handleAutoCorrectionBackspaceUndo(ic)) {
            checkAutoCaps();
            return;
        }

        if (composingText.length() > 0) {
            composingText.deleteCharAt(composingText.length() - 1);
            if (composingText.length() > 0) {
                List<SuggestionScorer.ScoredSuggestion> suggestions = AIEngine.getInstance().getSuggestions(composingText.toString(), 0);
                if (suggestions != null && !suggestions.isEmpty()) {
                    ic.setComposingText(suggestions.get(0).word, 1);
                } else {
                    ic.setComposingText(composingText.toString(), 1);
                }
            } else {
                ic.setComposingText("", 1);
            }
            updateSuggestions();
        } else {
            String currentWord = getCurrentWord(ic);
            AIEngine.getInstance().onBackspace(currentWord);
            Method.deleteLastChar(ic);
            updateSuggestions();
        }
        checkAutoCaps();
    }

    protected boolean handleAutoCorrect(InputConnection ic) {
        if (!Method.isAutoCorrectEnabled() || isNumericInput) return false;
        if (composingText.length() > 0) return false;

        String currentWord = getCurrentWord(ic);
        if (currentWord.isEmpty() || currentWord.length() < 2) return false;

        String correction = AIEngine.getInstance().getAutoCorrection(currentWord);
        if (correction != null && !correction.equalsIgnoreCase(currentWord)) {
            CharSequence before = ic.getTextBeforeCursor(50, 0);
            String b = (before != null) ? before.toString() : "";
            int left = b.length() - 1;
            while (left >= 0 && !isDelimiter(b.charAt(left))) left--;
            int leftLen = b.length() - (left + 1);

            ic.deleteSurroundingText(leftLen, 0);
            ic.commitText(correction, 1);
            StatsManager.getInstance().recordCorrection();
            return true;
        }
        return false;
    }

    protected boolean handleAutoCorrectionBackspaceUndo(InputConnection ic) {
        CorrectionLearner correctionLearner = AIEngine.getInstance().getCorrectionLearner();
        if (correctionLearner == null) return false;

        CharSequence selectedText = ic.getSelectedText(0);
        CharSequence before = ic.getTextBeforeCursor(120, 0);
        String beforeText = (before != null) ? before.toString() : "";
        boolean hasSelection = selectedText != null && selectedText.length() > 0;
        String originalTypedWord = correctionLearner.consumeAutoCorrectionBackspaceUndoCandidate(
                beforeText,
                hasSelection,
                composingText.length() > 0
        );
        if (originalTypedWord == null || originalTypedWord.isEmpty()) return false;

        ic.deleteSurroundingText(1, 0);
        showSuggestionsForTypedWord(originalTypedWord);
        return true;
    }

    protected void showSuggestionsForTypedWord(String typedWord) {
        if (typedWord == null || typedWord.isEmpty()) return;

        lastCurrentWord = "";
        executorService.execute(() -> {
            List<String> suggestionStrings = new ArrayList<>();
            suggestionStrings.add(typedWord);

            if (AIEngine.getInstance().isReady()) {
                EditorInfo editorInfo = getCurrentInputEditorInfo();
                final int inputType = (editorInfo != null) ? editorInfo.inputType : EditorInfo.TYPE_CLASS_TEXT;
                List<SuggestionScorer.ScoredSuggestion> scored = AIEngine.getInstance().getSuggestions(typedWord, inputType);
                for (SuggestionScorer.ScoredSuggestion ss : scored) {
                    if (!suggestionStrings.contains(ss.word)) {
                        suggestionStrings.add(ss.word);
                    }
                }
            }

            mainHandler.post(() -> {
                if (rootLayout != null) {
                    rootLayout.showSuggestions();
                    rootLayout.getTopToolbar().setSuggestions(
                            improvementAdapter.improveSuggestions(suggestionStrings, typedWord)
                    );
                }
            });
        });
    }

    protected void commitComposingText(InputConnection ic) {
        if (composingText.length() > 0) {
            List<SuggestionScorer.ScoredSuggestion> suggestions = AIEngine.getInstance().getSuggestions(composingText.toString(), 0);
            String wordToCommit;
            if (Method.isAutoCorrectEnabled() && suggestions != null && !suggestions.isEmpty()) {
                wordToCommit = suggestions.get(0).word;
            } else {
                wordToCommit = composingText.toString();
            }
            ic.commitText(wordToCommit, 1);
            AIEngine.getInstance().onWordCommitted(wordToCommit);
            composingText.setLength(0);
        }
    }

    protected void commitAndLearn(InputConnection ic, String separator) {
        String lastWord = extractLastWord(ic);
        if (!lastWord.isEmpty()) {
            if (inputValidator.shouldSave(lastWord)) {
                AIEngine.getInstance().onWordCommitted(lastWord);
                StatsManager.getInstance().recordWord(lastWord);
                KeyboardAnalyticsTracker.getInstance().recordWord(lastWord);
            } else {
                LakiLogger.w("InputValidator: Rejected word from saving: " + lastWord);
            }
        }
        if ("\n".equals(separator)) {
            EditorInfo ei = getCurrentInputEditorInfo();
            int actionId = EditorInfo.IME_ACTION_NONE;
            if (ei != null) {
                if (ei.actionId != EditorInfo.IME_ACTION_NONE && ei.actionId != EditorInfo.IME_ACTION_UNSPECIFIED) {
                    actionId = ei.actionId;
                } else {
                    actionId = ei.imeOptions & EditorInfo.IME_MASK_ACTION;
                }
            }
            if (actionId != EditorInfo.IME_ACTION_NONE && actionId != EditorInfo.IME_ACTION_UNSPECIFIED) {
                boolean actionHandled = false;
                try {
                    actionHandled = ic.performEditorAction(actionId);
                } catch (Exception e) {
                    LakiLogger.e("Error performing editor action: " + actionId, e);
                }
                if (!actionHandled) {
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);
                }
            } else {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);
            }
            clearSuggestions();
        } else {
            try {
                ic.commitText(separator, 1);
            } catch (Exception e) {
                LakiLogger.e("Error committing separator: " + separator, e);
            }
            updateSuggestions();
        }
        checkAutoCaps();
    }

    @Override
    public void onCursorMove(int direction) {}

    @Override
    public void onMenuClick() {}

    @Override
    public void onMenuLongClick() {}

    @Override
    public void onPasteClick() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null && clipboardHelper.hasCopiedText()) {
            ic.commitText(clipboardHelper.getCopiedText(), 1);
            clipboardHelper.markAsConsumed();
            if (rootLayout != null) rootLayout.getTopToolbar().setPasteButtonVisible(false);
            checkAutoCaps();
        }
    }

    @Override
    public void onAction(String action) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        switch (action) {
            case "select_all":
                ic.performContextMenuAction(android.R.id.selectAll);
                break;
            case "copy":
                CharSequence selected = ic.getSelectedText(0);
                if (selected != null) clipboardManager.setText(selected);
                break;
            case "paste":
                CharSequence pasted = clipboardManager.getText();
                if (pasted != null) ic.commitText(pasted, 1);
                checkAutoCaps();
                break;
            case "cut":
                ic.performContextMenuAction(android.R.id.cut);
                break;
            case "up":
                sendDownUpKeyEvents(android.view.KeyEvent.KEYCODE_DPAD_UP);
                break;
            case "down":
                sendDownUpKeyEvents(android.view.KeyEvent.KEYCODE_DPAD_DOWN);
                break;
            case "left":
                sendDownUpKeyEvents(android.view.KeyEvent.KEYCODE_DPAD_LEFT);
                break;
            case "right":
                sendDownUpKeyEvents(android.view.KeyEvent.KEYCODE_DPAD_RIGHT);
                break;
            case "backspace":
                handleBackspace(ic);
                break;
            case "abc":
                backToKeyboard();
                break;
            default:
                break;
        }
    }

    @Override
    public void onItemClick(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.commitText(text, 1);
            backToKeyboard();
            checkAutoCaps();
        }
    }

    @Override
    public void onActionClick(String action) {
        if ("clear_all".equals(action) && rootLayout != null) {
            rootLayout.getClipboardView().clearAll();
        }
    }

    @Override
    public void onEmojiClick(String emoji) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(emoji, 1);
    }

    @Override
    public void onBackToAbc() {
        backToKeyboard();
    }

    @Override
    public void onBackspace() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) handleBackspace(ic);
    }

    @Override
    public void onBackspaceLongPress() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.deleteSurroundingText(1000, 0);
            updateSuggestions();
        }
    }

    @Override
    public void onNumberKey(Key key) {
        onKey(key);
    }

    @Override
    public void onIconDroppedOut(IconType icon, float x, float y) {
        // Default no-op. Subclasses may override.
    }
}
