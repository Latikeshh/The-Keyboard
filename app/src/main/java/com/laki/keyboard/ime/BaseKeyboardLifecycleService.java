package com.laki.keyboard.ime;

import android.content.Context;
import android.content.res.Configuration;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import androidx.core.view.ViewCompat;

import com.laki.keyboard.ai.ContactSyncManager;
import com.laki.keyboard.ai.dictionaries.ngram.PhraseEngine;
import com.laki.keyboard.ai.engine.AIEngine;
import com.laki.keyboard.core.SymSpellSingleton;
import com.laki.keyboard.managers.AppThemeManager;
import com.laki.keyboard.managers.EmailManager;
import com.laki.keyboard.managers.KeyboardAnalyticsTracker;
import com.laki.keyboard.managers.KeyboardImprovementAdapter;
import com.laki.keyboard.managers.OverallShared;
import com.laki.keyboard.managers.PhoneNoManager;
import com.laki.keyboard.managers.StatsManager;
import com.laki.keyboard.ui.toolbar.CustomToolbar;
import com.laki.keyboard.ui.toolbar.LanguagePopup;
import com.laki.keyboard.ui.toolbar.ParentToolbar;
import com.laki.keyboard.ui.views.CanvasClipboardView;
import com.laki.keyboard.ui.views.EmojiCanvasView;
import com.laki.keyboard.ui.views.NumberCanvasView;
import com.laki.keyboard.ui.views.QwertyCanvasKeyboardView;
import com.laki.keyboard.ui.views.RootLayoutKeyboard;
import com.laki.keyboard.ui.views.TextEditCanvasView;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.helpers.ClipboardHelper;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.validators.InputValidator;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Lifecycle + shared keyboard state and low-level utilities.
 */
abstract class BaseKeyboardLifecycleService extends InputMethodService implements
        QwertyCanvasKeyboardView.OnKeyEventListener,
        NumberCanvasView.OnNumberEventListener,
        TextEditCanvasView.OnTextEditEventListener,
        EmojiCanvasView.OnEmojiEventListener,
        CanvasClipboardView.OnClipboardEventListener,
        CustomToolbar.OnCustomToolbarEventListener,
        ParentToolbar.OnParentToolbarEventListener {

    protected RootLayoutKeyboard rootLayout;
    protected android.content.ClipboardManager clipboardManager;
    protected ClipboardHelper clipboardHelper;
    protected AppThemeManager themeManager;
    protected EmailManager emailManager;
    protected PhoneNoManager phoneNoManager;
    protected InputValidator inputValidator;

    protected final Handler mainHandler = new Handler(Looper.getMainLooper());
    protected final ExecutorService executorService = Executors.newSingleThreadExecutor();

    protected String lastCurrentWord = "";
    protected boolean isNumericInput = false;
    protected boolean isNameField = false;
    protected String currentLanguage = "English";
    protected LanguagePopup languagePopup;
    protected StringBuilder composingText = new StringBuilder();
    protected KeyboardImprovementAdapter improvementAdapter;
    protected boolean isViewActive = false;

    protected static final int MAX_WORD_LENGTH_FOR_SUGGESTIONS = 25;

    @Override
    public void onCreate() {
        super.onCreate();
        LakiLogger.i(getClass().getSimpleName() + ".onCreate()");
        Method.init(this);
        clipboardManager = (android.content.ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        clipboardHelper = ClipboardHelper.getInstance(this);
        themeManager = new AppThemeManager(this);
        emailManager = EmailManager.getInstance(this);
        phoneNoManager = PhoneNoManager.getInstance(this);
        inputValidator = new InputValidator(false);

        PhraseEngine.getInstance().initialize(this);
        SymSpellSingleton.init(this);
        ContactSyncManager.getInstance(this).startAutoSync();
        StatsManager.init(this);
        KeyboardAnalyticsTracker.init(this);
        improvementAdapter = new KeyboardImprovementAdapter(this);

        com.laki.keyboard.ai.loaders.GitHubDictionaryDownloader.getInstance().addOnSyncListener(status -> {
            mainHandler.post(() -> {
                if (rootLayout != null) {
                    boolean isSyncing = (status == com.laki.keyboard.ai.loaders.GitHubDictionaryDownloader.SyncStatus.CHECKING || status == com.laki.keyboard.ai.loaders.GitHubDictionaryDownloader.SyncStatus.DOWNLOADING);
                    rootLayout.getTopToolbar().setLoading(isSyncing, "Syncing dictionary...");
                    if (!isSyncing) {
                        updateSuggestions();
                    }
                }
            });
        });

        currentLanguage = OverallShared.getInstance(this).getString("selected_lang", "English");
        AIEngine.getInstance().setLanguage(currentLanguage);
        AIEngine.getInstance().preloadDictionaries("adk");
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (rootLayout != null) {
            rootLayout.onOrientationChanged();
        }
    }

    @Override
    public boolean onEvaluateFullscreenMode() {
        return false;
    }

    @Override
    public boolean onEvaluateInputViewShown() {
        return super.onEvaluateInputViewShown() || isInputViewShown();
    }

    @Override
    public void onConfigureWindow(Window win, boolean isFullscreen, boolean isCandidateOnly) {
        super.onConfigureWindow(win, isFullscreen, isCandidateOnly);
        setupWindowEdgeToEdge(win);
    }

    private void setupWindowEdgeToEdge(Window win) {
        if (win != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            win.setDecorFitsSystemWindows(false);
        }
    }

    @Override
    public void onComputeInsets(InputMethodService.Insets outInsets) {
        super.onComputeInsets(outInsets);
        if (rootLayout != null && isInputViewShown()) {
            int topInset = Math.max(0, rootLayout.getTop());
            outInsets.contentTopInsets = topInset;
            outInsets.visibleTopInsets = topInset;
            outInsets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_VISIBLE;
        }
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        isViewActive = true;

        // Ensure IME window is configured for Edge-to-Edge
        if (getWindow() != null) {
            setupWindowEdgeToEdge(getWindow().getWindow());
        }

        StatsManager.getInstance().startUsageSession();
        KeyboardAnalyticsTracker.getInstance().startSession();

        if (clipboardHelper != null) {
            clipboardHelper.checkClipboard(true);
        }

        AIEngine.getInstance().preloadDictionaries("adk");

        if (com.laki.keyboard.utils.Method.isGitHubDictionaryEnabled()) {
            com.laki.keyboard.ai.loaders.GitHubDictionaryDownloader.getInstance().syncManifestAndCoreAsync(getApplicationContext());
        }

        if (!restarting) {
            AIEngine.getInstance().clearContext();
            composingText.setLength(0);
        }

        if (rootLayout != null) {
            ViewCompat.requestApplyInsets(rootLayout);
            isNumericInput = false;
            isNameField = false;

            int inputClass = (info != null) ? (info.inputType & EditorInfo.TYPE_MASK_CLASS) : EditorInfo.TYPE_CLASS_TEXT;
            if (inputClass == EditorInfo.TYPE_CLASS_NUMBER || inputClass == EditorInfo.TYPE_CLASS_PHONE) {
                isNumericInput = true;
                inputValidator.setAllowPureNumeric(true);
            } else {
                inputValidator.setAllowPureNumeric(false);
            }

            if (isNumericInput) {
                rootLayout.showNumberKeyboard();
            } else {
                rootLayout.getKeyboardView().resetLayout();
                rootLayout.showKeyboard();
                rootLayout.showSuggestions();
                checkAutoCaps();
            }

            if (info != null && info.packageName != null) {
                AppThemeManager.ThemeColors theme = themeManager.getThemeForApp(info.packageName);
                if (theme != null) {
                    rootLayout.applyAppTheme(theme);
                }
            }
            clearSuggestions();
        }
    }

    @Override
    public void onUpdateSelection(int oldSelStart, int oldSelEnd, int newSelStart, int newSelEnd, int candidatesStart, int candidatesEnd) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd);
        if (composingText.length() > 0 && (newSelStart != candidatesEnd || newSelEnd != candidatesEnd)) {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                try {
                    ic.commitText(composingText.toString(), 1);
                } catch (Exception ignored) {}
            }
            composingText.setLength(0);
        }
        updateSuggestions();
        checkAutoCaps();
    }

    @Override
    public void onFinishInput() {
        emailManager.onInputCompleted(getCurrentInputConnection(), getCurrentInputEditorInfo());
        phoneNoManager.onInputCompleted(getCurrentInputConnection(), getCurrentInputEditorInfo());
        super.onFinishInput();
    }

    @Override
    public void onFinishInputView(boolean finishingInput) {
        isViewActive = false;
        if (languagePopup != null) {
            languagePopup.dismissImmediately();
            languagePopup = null;
        }
        emailManager.onInputCompleted(getCurrentInputConnection(), getCurrentInputEditorInfo());
        phoneNoManager.onInputCompleted(getCurrentInputConnection(), getCurrentInputEditorInfo());
        super.onFinishInputView(finishingInput);
        StatsManager.getInstance().endUsageSession();
        KeyboardAnalyticsTracker.getInstance().endSession(0, 0);
    }

    @Override
    public void onDestroy() {
        isViewActive = false;
        super.onDestroy();
        ContactSyncManager.getInstance(this).stopAutoSync();
        executorService.shutdown();
        AIEngine.getInstance().close();
    }

    protected void checkAutoCaps() {
        try {
            InputConnection ic = getCurrentInputConnection();
            if (ic == null || rootLayout == null || isNumericInput) return;

            EditorInfo ei = getCurrentInputEditorInfo();
            if (ei == null) return;

            int capsMode = ic.getCursorCapsMode(ei.inputType);
            if (capsMode != 0) {
                rootLayout.getKeyboardView().setShiftState(QwertyCanvasKeyboardView.SHIFT_ON);
            } else if (rootLayout.getKeyboardView().getShiftState() == QwertyCanvasKeyboardView.SHIFT_ON) {
                rootLayout.getKeyboardView().setShiftState(QwertyCanvasKeyboardView.SHIFT_OFF);
            }
        } catch (Exception e) {
            LakiLogger.e("Error in checkAutoCaps", e);
        }
    }

    protected void backToKeyboard() {
        if (rootLayout != null) {
            if (isNumericInput) rootLayout.showNumberKeyboard();
            else rootLayout.showKeyboard();
        }
    }

    @Override
    public void sendDownUpKeyEvents(int keyCode) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, keyCode));
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, keyCode));
        }
    }

    protected boolean isPunctuation(char c) {
        return "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~".indexOf(c) != -1;
    }

    protected boolean isDelimiter(char c) {
        return Character.isWhitespace(c) || isPunctuation(c);
    }

    protected boolean isEmoji(String text) {
        if (text == null || text.isEmpty()) return false;
        int type = Character.getType(text.codePointAt(0));
        return type == Character.OTHER_SYMBOL || type == Character.SURROGATE ||
                (text.length() > 1 && !Character.isLetterOrDigit(text.charAt(0)));
    }

    protected abstract void clearSuggestions();

    protected abstract void updateSuggestions();
}
