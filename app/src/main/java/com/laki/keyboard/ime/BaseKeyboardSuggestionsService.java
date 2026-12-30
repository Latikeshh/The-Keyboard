package com.laki.keyboard.ime;

import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import com.laki.keyboard.ai.correction.CorrectionLearner;
import com.laki.keyboard.ai.emoji.EmojiIntelligence;
import com.laki.keyboard.ai.engine.AIEngine;
import com.laki.keyboard.ai.suggestions.SuggestionScorer;
import com.laki.keyboard.calci.CalculatorEvaluator;
import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.managers.OverallShared;
import com.laki.keyboard.managers.StatsManager;
import com.laki.keyboard.ui.activity.AboutActivity;
import com.laki.keyboard.ui.activity.HelpActivity;
import com.laki.keyboard.ui.activity.MainActivity;
import com.laki.keyboard.ui.activity.PlayActivity;
import com.laki.keyboard.ui.activity.ThemeActivity;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.helpers.Navigator;
import com.laki.keyboard.utils.ui.icon.IconType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Suggestion strip logic, word extraction, and toolbar icon actions.
 */
abstract class BaseKeyboardSuggestionsService extends BaseKeyboardLifecycleService {

    @Override
    public void onSuggestionClick(String word) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;

        CorrectionLearner correctionLearner = AIEngine.getInstance().getCorrectionLearner();
        if (correctionLearner != null) {
            correctionLearner.onSuggestionUsed(word);
        }

        if (isEmoji(word) && !lastCurrentWord.isEmpty()) {
            EmojiIntelligence.getInstance().learnEmojiUsage(lastCurrentWord, word);
        }
        CharSequence before = ic.getTextBeforeCursor(50, 0);
        CharSequence after = ic.getTextAfterCursor(50, 0);
        String b = (before != null) ? before.toString() : "";
        String a = (after != null) ? after.toString() : "";
        int left = b.length() - 1;
        while (left >= 0 && !isDelimiter(b.charAt(left))) left--;
        int leftLen = b.length() - (left + 1);
        int right = 0;
        while (right < a.length() && !isDelimiter(a.charAt(right))) right++;
        int rightLen = right;

        if (composingText.length() > 0) {
            String typo = composingText.toString();
            if (!typo.equalsIgnoreCase(word)) {
                AIEngine.getInstance().learnCorrection(typo, word);
                AIEngine.getInstance().forgetWord(typo);
            }
            ic.commitText(word + (isNumericInput || isEmoji(word) ? "" : " "), 1);
            composingText.setLength(0);
        } else if (leftLen > 0 || rightLen > 0) {
            String typo = b.substring(left + 1) + a.substring(0, right);
            boolean isSpecial = typo.contains("@") || word.contains("@") || Character.isDigit(word.charAt(0)) || isEmoji(word);
            if (!typo.equalsIgnoreCase(word) && !isSpecial) {
                StatsManager.getInstance().recordCorrection();
                KeyboardAnalyticsTracker.getInstance().recordCorrection(typo, word);
                AIEngine.getInstance().learnCorrection(typo, word);
            }
            if (!typo.equalsIgnoreCase(word)) {
                AIEngine.getInstance().forgetWord(typo);
            }
            ic.deleteSurroundingText(leftLen, rightLen);
            ic.commitText(word + (isNumericInput || isEmoji(word) ? "" : " "), 1);
        } else {
            ic.commitText(word + (isNumericInput || isEmoji(word) ? "" : " "), 1);
        }
        AIEngine.getInstance().onWordCommitted(word);
        clearSuggestions();
        checkAutoCaps();
    }

    @Override
    public void onIconClick(IconType icon) {
        if (icon == IconType.CURSOR) {
            if (rootLayout != null) rootLayout.showTextEdit();
        } else if (icon == IconType.CLIPBOARD) {
            if (rootLayout != null) rootLayout.showClipboard();
        } else if (icon == IconType.SETTING) {
            Navigator.launch(this, MainActivity.class);
        } else if (icon == IconType.LANGUAGE) {
            handleLanguageSwitch();
        } else if (icon == IconType.RESIZER) {
            if (rootLayout != null) rootLayout.toggleResizeMode();
        } else if (icon == IconType.PALETTE) {
            Navigator.launch(this, ThemeActivity.class);
        } else if (icon == IconType.HELP) {
            Navigator.launch(this, HelpActivity.class);
        } else if (icon == IconType.GAMEICON) {
            Navigator.launch(this, PlayActivity.class);
        } else if (icon == IconType.INFO) {
            Navigator.launch(this, AboutActivity.class);
        }
    }

    private void handleLanguageSwitch() {
        if (languagePopup != null && languagePopup.isShowing()) return;
         languagePopup = new com.laki.keyboard.ui.toolbar.LanguagePopup(this, rootLayout, currentLanguage, lang -> {
            currentLanguage = lang;
            AIEngine.getInstance().setLanguage(lang);
            OverallShared.getInstance(this).putString("selected_lang", lang);
            LakiLogger.i("Language switched to: " + lang);
            updateSuggestions();
        });
        languagePopup.show(rootLayout);
    }

    @Override
    protected void clearSuggestions() {
        lastCurrentWord = "";
        if (rootLayout != null) {
            rootLayout.getTopToolbar().setSuggestions(new ArrayList<>());
        }
    }

    @Override
    protected void updateSuggestions() {
        executorService.execute(() -> {
            if (!isViewActive || rootLayout == null) return;
            InputConnection ic = getCurrentInputConnection();
            if (ic == null) return;

            CharSequence beforeForCalc = ic.getTextBeforeCursor(100, 0);
            if (beforeForCalc != null && Method.isCalculatorEnabled()) {
                String mathResult = CalculatorEvaluator.evaluate(beforeForCalc.toString());
                if (mathResult != null) {
                    mainHandler.post(() -> {
                        if (rootLayout != null) {
                            rootLayout.getTopToolbar().setSuggestions(Collections.singletonList(mathResult));
                        }
                    });
                    return;
                }
            }

            final String currentWord = getCurrentWord(ic);
            if (currentWord.isEmpty() && !isNumericInput) {
                lastCurrentWord = "";
                List<String> nextWords = new ArrayList<>();
                if (AIEngine.getInstance().isReady()) {
                    List<SuggestionScorer.ScoredSuggestion> predictions = AIEngine.getInstance().getNextWordPredictions();
                    for (SuggestionScorer.ScoredSuggestion ss : predictions) {
                        nextWords.add(ss.word);
                    }
                }
                mainHandler.post(() -> {
                    if (rootLayout != null) {
                        rootLayout.getTopToolbar().setSuggestions(nextWords);
                    }
                });
                return;
            }

            if (currentWord.equals(lastCurrentWord) && !isNumericInput) return;
            lastCurrentWord = currentWord;

            boolean isQuickFillTrigger = currentWord.equals("@") || (currentWord.isEmpty() && isAtSymbol(ic));
            if (!isNumericInput && !isQuickFillTrigger && (currentWord.isEmpty() || currentWord.length() > MAX_WORD_LENGTH_FOR_SUGGESTIONS)) {
                mainHandler.post(this::clearSuggestions);
                return;
            }

            List<String> suggestionStrings = new ArrayList<>();
            if (isNumericInput) {
                suggestionStrings.addAll(phoneNoManager.getSuggestions(currentWord));
            }
            if (!isNumericInput || currentWord.contains("@")) {
                List<String> emailSuggestions = emailManager.getSuggestions(currentWord);
                suggestionStrings.addAll(emailSuggestions);
            }
            if (!isNumericInput && !isQuickFillTrigger && AIEngine.getInstance().isReady()) {
                EditorInfo editorInfo = getCurrentInputEditorInfo();
                final int inputType = (editorInfo != null) ? editorInfo.inputType : EditorInfo.TYPE_CLASS_TEXT;
                List<SuggestionScorer.ScoredSuggestion> scored = AIEngine.getInstance().getSuggestions(currentWord, inputType);
                for (SuggestionScorer.ScoredSuggestion ss : scored) {
                    if (!suggestionStrings.contains(ss.word)) {
                        suggestionStrings.add(ss.word);
                    }
                }
            }
            final boolean isSyncing = com.laki.keyboard.ai.loaders.GitHubDictionaryDownloader.getInstance().isSyncing();
            final List<String> improved = improvementAdapter.improveSuggestions(suggestionStrings, currentWord);
            mainHandler.post(() -> {
                if (rootLayout != null) {
                    if (improved.isEmpty() && isSyncing) {
                        rootLayout.getTopToolbar().setLoading(true, "Syncing dictionary...");
                    } else {
                        rootLayout.getTopToolbar().setLoading(false);
                    }
                    rootLayout.getTopToolbar().setSuggestions(improved);
                }
            });
        });
    }

    protected String getCurrentWord(InputConnection ic) {
        if (ic == null) return "";
        if (composingText.length() > 0) return composingText.toString();
        CharSequence before = ic.getTextBeforeCursor(50, 0);
        String beforeStr = (before != null) ? before.toString() : "";
        CharSequence after = ic.getTextAfterCursor(50, 0);
        String afterStr = (after != null) ? after.toString() : "";
        int left = beforeStr.length() - 1;
        while (left >= 0 && !isDelimiter(beforeStr.charAt(left))) left--;
        String leftPart = beforeStr.substring(left + 1);
        int right = 0;
        while (right < afterStr.length() && !isDelimiter(afterStr.charAt(right))) right++;
        String rightPart = afterStr.substring(0, right);
        return leftPart + rightPart;
    }

    protected String extractLastWord(InputConnection ic) {
        CharSequence before = ic.getTextBeforeCursor(50, 0);
        if (before == null) return "";
        String text = before.toString();
        int lastSep = -1;
        for (int i = text.length() - 1; i >= 0; i--) {
            char c = text.charAt(i);
            if (Character.isWhitespace(c) || isPunctuation(c)) {
                lastSep = i;
                break;
            }
        }
        return text.substring(lastSep + 1).trim();
    }

    protected boolean isAtSymbol(InputConnection ic) {
        CharSequence before = ic.getTextBeforeCursor(1, 0);
        return before != null && before.toString().equals("@");
    }
}
