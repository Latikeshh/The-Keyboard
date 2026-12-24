package com.laki.keyboard.ui.views;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.laki.keyboard.managers.AppThemeManager;
import com.laki.keyboard.managers.OverallShared;
import com.laki.keyboard.models.KeyShow;
import com.laki.keyboard.ui.canvas.ToolbarCanvasView;
import com.laki.keyboard.ui.toolbar.ParentToolbar;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.ui.icon.IconType;

public class RootLayoutKeyboard extends FrameLayout {

    private ParentToolbar topToolbar;
    private QwertyCanvasKeyboardView keyboard;
    private NumberCanvasView numberKeyboard;
    private TextEditCanvasView textEditCanvas;
    private EmojiCanvasView emojiView;
    private CanvasClipboardView clipboardView;
    private MenuCanvasView menuCanvasView;
    private KeyShow keyShow;
    private LinearLayout mainLayout;
    private FrameLayout mainContent;

    private int topHeight;
    private int keyboardHeight;
    private boolean isNumericMode = false;

    private ParentToolbar.OnParentToolbarEventListener externalListener;
    private ResizeKeyboardView resizeOverlay;

    public RootLayoutKeyboard(Context context) {
        super(context);
        try {
            init(context);
        } catch (Exception e) {
            LakiLogger.e("Error in KeyboardRootLayout constructor", e);
        }
    }

    public RootLayoutKeyboard(Context context, AttributeSet attrs) {
        super(context, attrs);
        try {
            init(context);
        } catch (Exception e) {
            LakiLogger.e("Error in KeyboardRootLayout constructor with attrs", e);
        }
    }

    private void init(Context context) {
        try {
            updateBackground();

            int p = (int) (5 * Variables.density);
            setPadding(p, 0, p, p); // Left, Top, Right, Bottom

            topHeight = Variables.topHeight;
            updateHeights();

            mainLayout = new LinearLayout(context);
            mainLayout.setOrientation(LinearLayout.VERTICAL);
            addView(mainLayout, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

            topToolbar = new ParentToolbar(context);
            mainLayout.addView(topToolbar, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, topHeight));
            
            mainContent = new FrameLayout(context);
            mainLayout.addView(mainContent, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, keyboardHeight));

            keyboard = new QwertyCanvasKeyboardView(context, null);
            numberKeyboard = new NumberCanvasView(context, null);
            textEditCanvas = new TextEditCanvasView(context, null);
            emojiView = new EmojiCanvasView(context, null);
            clipboardView = new CanvasClipboardView(context, null);
            menuCanvasView = new MenuCanvasView(context, null);
            
            mainContent.addView(keyboard, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            mainContent.addView(numberKeyboard, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            mainContent.addView(textEditCanvas, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            mainContent.addView(emojiView, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            mainContent.addView(clipboardView, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            mainContent.addView(menuCanvasView, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

            numberKeyboard.setVisibility(GONE);
            textEditCanvas.setVisibility(GONE);
            emojiView.setVisibility(GONE);
            clipboardView.setVisibility(GONE);
            menuCanvasView.setVisibility(GONE);

            // Initialize KeyShow (uses PopupWindow, so no need to addView)
            keyShow = new KeyShow(context);
            keyboard.setKeyShow(keyShow);

            // Disable clipping
            setClipChildren(false);
            setClipToPadding(false);
            mainLayout.setClipChildren(false);
            mainContent.setClipChildren(false);

            // Listeners for ParentToolbar
            topToolbar.setOnParentToolbarEventListener(new ParentToolbar.OnParentToolbarEventListener() {
                @Override
                public void onSuggestionClick(String word) {
                    try {
                        if (externalListener != null) externalListener.onSuggestionClick(word);
                    } catch (Exception e) {
                        LakiLogger.e("Error in onSuggestionClick listener", e);
                    }
                }

                @Override
                public void onIconClick(IconType icon) {
                    try {
                        if (icon == IconType.CURSOR) showTextEdit();
                        else if (icon == IconType.CLIPBOARD) showClipboard();
                        if (externalListener != null) externalListener.onIconClick(icon);
                    } catch (Exception e) {
                        LakiLogger.e("Error in onIconClick listener", e);
                    }
                }

                @Override
                public void onMenuClick() {
                    try {
                        if (textEditCanvas.getVisibility() == VISIBLE || emojiView.getVisibility() == VISIBLE || clipboardView.getVisibility() == VISIBLE || menuCanvasView.getVisibility() == VISIBLE) {
                            if (isNumericMode) {
                                showNumberKeyboard();
                            } else {
                                showKeyboard();
                            }
                        } else {
                            if (topToolbar.getSuggestionStrip().getVisibility() == VISIBLE) {
                                topToolbar.showToolbar();
                            } else {
                                topToolbar.showSuggestions();
                            }
                        }
                        if (externalListener != null) externalListener.onMenuClick();
                    } catch (Exception e) {
                        LakiLogger.e("Error in onMenuClick listener", e);
                    }
                }

                @Override
                public void onMenuLongClick() {
                    showMenuCanvas();
                    if (externalListener != null) externalListener.onMenuLongClick();
                }

                @Override
                public void onPasteClick() {
                    if (externalListener != null) externalListener.onPasteClick();
                }

                @Override
                public void onIconDroppedOut(IconType icon, float x, float y) {
                    if (menuCanvasView.getVisibility() == VISIBLE) {
                        menuCanvasView.handleToolbarDrop(icon);
                    }
                }
            });

            if (topToolbar.getToolbar() != null) {
                topToolbar.getToolbar().setOnToolbarEventListener(new ToolbarCanvasView.OnToolbarEventListener() {
                    @Override
                    public void onIconClick(IconType icon) {
                        if (externalListener != null) externalListener.onIconClick(icon);
                    }

                });
            }

            menuCanvasView.setOnMenuEventListener(new MenuCanvasView.OnMenuEventListener() {
                @Override
                public void onMenuItemClick(String action) {
                    handleMenuAction(action);
                }

            });

            // Handle Navigation Bar Insets for IME Edge-to-Edge window
            ViewCompat.setOnApplyWindowInsetsListener(this, (v, insets) -> {
                Insets navBars = insets.getInsets(WindowInsetsCompat.Type.navigationBars());
                Insets sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                int bottomInset = Math.max(navBars.bottom, sysBars.bottom);

                if (mainLayout != null && mainLayout.getPaddingBottom() != bottomInset) {
                    mainLayout.setPadding(
                        mainLayout.getPaddingLeft(),
                        mainLayout.getPaddingTop(),
                        mainLayout.getPaddingRight(),
                        bottomInset
                    );
                    mainLayout.requestLayout();
                }
                return insets;
            });
        } catch (Exception e) {
            LakiLogger.e("Error during KeyboardRootLayout initialization", e);
        }
    }

    private void handleMenuAction(String action) {
        if (externalListener == null) return;
        switch (action) {
            case "theme":
                externalListener.onIconClick(IconType.PALETTE);
                break;
            case "resize":
                externalListener.onIconClick(IconType.RESIZER);
                break;
            case "text_edit":
                showTextEdit();
                externalListener.onIconClick(IconType.CURSOR);
                break;
            case "clipboard":
                showClipboard();
                externalListener.onIconClick(IconType.CLIPBOARD);
                break;
            case "settings":
                externalListener.onIconClick(IconType.SETTING);
                break;
            case "help":
                externalListener.onIconClick(IconType.HELP);
                break;
            case "games":
                externalListener.onIconClick(IconType.GAMEICON);
                break;
            case "about":
                externalListener.onIconClick(IconType.INFO);
                break;
            case "share":
                externalListener.onIconClick(IconType.SHARE);
                break;
            case "emoji":
                showEmojiView();
                break;
        }
    }

    private void updateHeights() {
        try {
            keyboardHeight = (int) (Method.getKbdHeight(getContext()) * Variables.density);
        } catch (Exception e) {
            LakiLogger.e("Error in updateHeights", e);
        }
    }

    public void onOrientationChanged() {
        try {
            updateHeights();
            ViewCompat.requestApplyInsets(this);
            if (mainContent != null) {
                if (emojiView != null && emojiView.getVisibility() == VISIBLE) {
                    mainContent.getLayoutParams().height = keyboardHeight + topHeight;
                } else {
                    mainContent.getLayoutParams().height = keyboardHeight;
                }
                mainContent.requestLayout();
            }
            if (topToolbar != null) {
                topToolbar.getLayoutParams().height = topHeight;
                topToolbar.requestLayout();
            }
            
            // Notify children views to update their margins
            keyboard.updateMargins();
            numberKeyboard.updateMargins();
            emojiView.updateMargins();
            textEditCanvas.updateMargins();
            clipboardView.updateMargins();
            menuCanvasView.updateMargins();

        } catch (Exception e) {
            LakiLogger.e("Error in onOrientationChanged", e);
        }
    }

    public void applyAppTheme(AppThemeManager.ThemeColors theme) {
        try {
            updateBackground();
            keyboard.updateColors(theme);
            numberKeyboard.updateColors();
            emojiView.updateColors();
            topToolbar.updateColors(theme);
            textEditCanvas.updateColors();
            clipboardView.updateColors();
            menuCanvasView.updateColors();
        } catch (Exception e) {
            LakiLogger.e("Error in applyAppTheme", e);
        }
    }

    public void setPreviewColors(String bg, String key, String text) {
        try {
            updateBackground(bg);
            keyboard.setPreviewMode(true);
            keyboard.setPreviewColors(bg, key, text);
        } catch (Exception e) {
            LakiLogger.e("Error in setPreviewColors", e);
        }
    }

    public void setShowBorders(boolean show) {
        try {
            keyboard.setShowBorders(show);
        } catch (Exception e) {
            LakiLogger.e("Error in setShowBorders", e);
        }
    }

    private void updateBackground() {
        updateBackground(Method.getBgClr());
    }

    private void updateBackground(String colorStr) {
        try {
            Method.applyBackground(this, colorStr);
        } catch (Exception e) {
            LakiLogger.e("Error in updateBackground", e);
        }
    }

    public void showKeyboard() {
        try {
            isNumericMode = false;
            keyboard.setVisibility(VISIBLE);
            numberKeyboard.setVisibility(GONE);
            textEditCanvas.setVisibility(GONE);
            emojiView.setVisibility(GONE);
            clipboardView.setVisibility(GONE);
            menuCanvasView.setVisibility(GONE);
            topToolbar.setVisibility(VISIBLE);
            if (resizeOverlay != null) resizeOverlay.setVisibility(GONE);

            mainContent.getLayoutParams().height = keyboardHeight;
            mainContent.requestLayout();
            topToolbar.showSuggestions();
        } catch (Exception e) {
            LakiLogger.e("Error in showKeyboard", e);
        }
    }

    public void showNumberKeyboard() {
        try {
            isNumericMode = true;
            keyboard.setVisibility(GONE);
            numberKeyboard.setVisibility(VISIBLE);
            textEditCanvas.setVisibility(GONE);
            emojiView.setVisibility(GONE);
            clipboardView.setVisibility(GONE);
            menuCanvasView.setVisibility(GONE);
            topToolbar.setVisibility(VISIBLE);
            if (resizeOverlay != null) resizeOverlay.setVisibility(GONE);

            mainContent.getLayoutParams().height = keyboardHeight;
            mainContent.requestLayout();

            // Match QWERTY toolbar look (suggestions/icons instead of "Number Pad" title)
            topToolbar.showSuggestions();
        } catch (Exception e) {
            LakiLogger.e("Error in showNumberKeyboard", e);
        }
    }

    public void showTextEdit() {
        try {
            keyboard.setVisibility(GONE);
            numberKeyboard.setVisibility(GONE);
            emojiView.setVisibility(GONE);
            clipboardView.setVisibility(GONE);
            menuCanvasView.setVisibility(GONE);
            textEditCanvas.setVisibility(VISIBLE);
            topToolbar.setVisibility(VISIBLE);
            if (resizeOverlay != null) resizeOverlay.setVisibility(GONE);

            mainContent.getLayoutParams().height = keyboardHeight;
            mainContent.requestLayout();
            topToolbar.getCustomToolbar().setTitle("Text Editing");
            topToolbar.showCustomToolbar();
        } catch (Exception e) {
            LakiLogger.e("Error in showTextEdit", e);
        }
    }

    public void showClipboard() {
        try {
            keyboard.setVisibility(GONE);
            numberKeyboard.setVisibility(GONE);
            emojiView.setVisibility(GONE);
            textEditCanvas.setVisibility(GONE);
            menuCanvasView.setVisibility(GONE);
            clipboardView.setVisibility(VISIBLE);
            topToolbar.setVisibility(VISIBLE);
            if (resizeOverlay != null) resizeOverlay.setVisibility(GONE);

            mainContent.getLayoutParams().height = keyboardHeight;
            mainContent.requestLayout();
            topToolbar.getCustomToolbar().setTitle("Clipboard");
            topToolbar.showCustomToolbar();
        } catch (Exception e) {
            LakiLogger.e("Error in showClipboard", e);
        }
    }

    public void showEmojiView() {
        try {
            keyboard.setVisibility(GONE);
            numberKeyboard.setVisibility(GONE);
            textEditCanvas.setVisibility(GONE);
            clipboardView.setVisibility(GONE);
            menuCanvasView.setVisibility(GONE);
            emojiView.setVisibility(VISIBLE);
            topToolbar.setVisibility(GONE);
            if (resizeOverlay != null) resizeOverlay.setVisibility(GONE);

            mainContent.getLayoutParams().height = keyboardHeight + topHeight;
            mainContent.requestLayout();
        } catch (Exception e) {
            LakiLogger.e("Error in showEmojiView", e);
        }
    }

    public void showMenuCanvas() {
        try {
            keyboard.setVisibility(GONE);
            numberKeyboard.setVisibility(GONE);
            textEditCanvas.setVisibility(GONE);
            clipboardView.setVisibility(GONE);
            emojiView.setVisibility(GONE);
            menuCanvasView.setVisibility(VISIBLE);
            topToolbar.setVisibility(VISIBLE);
            if (resizeOverlay != null) resizeOverlay.setVisibility(GONE);

            mainContent.getLayoutParams().height = keyboardHeight;
            mainContent.requestLayout();
            topToolbar.showToolbar();
        } catch (Exception e) {
            LakiLogger.e("Error in showMenuCanvas", e);
        }
    }

    public void toggleResizeMode() {
        try {
            if (resizeOverlay == null) {
                resizeOverlay = new ResizeKeyboardView(getContext());
                resizeOverlay.setCurrentHeight(keyboardHeight);
                resizeOverlay.setOnResizeListener(new ResizeKeyboardView.OnResizeListener() {
                    @Override
                    public void onHeightChanged(int newHeight) {
                        keyboardHeight = newHeight;
                        mainContent.getLayoutParams().height = keyboardHeight;
                        mainContent.requestLayout();
                    }

                    @Override
                    public void onResizeDone() {
                        saveResizedHeight();
                        toggleResizeMode();
                    }

                    @Override
                    public void onResizeReset() {
                        resetHeight();
                    }
                });
                
                mainContent.addView(resizeOverlay, new FrameLayout.LayoutParams(
                        LayoutParams.MATCH_PARENT,
                        LayoutParams.MATCH_PARENT
                ));
                resizeOverlay.setVisibility(GONE);
            }

            if (resizeOverlay.getVisibility() == VISIBLE) {
                resizeOverlay.setVisibility(GONE);
                topToolbar.setVisibility(VISIBLE);
            } else {
                resizeOverlay.setVisibility(VISIBLE);
                resizeOverlay.setCurrentHeight(keyboardHeight);
                topToolbar.setVisibility(VISIBLE);
                resizeOverlay.bringToFront();
            }
        } catch (Exception e) {
            LakiLogger.e("Error in toggleResizeMode", e);
        }
    }

    private void resetHeight() {
        keyboardHeight = (int) (250 * Variables.density);
        mainContent.getLayoutParams().height = keyboardHeight;
        mainContent.requestLayout();
        if (resizeOverlay != null) {
            resizeOverlay.setCurrentHeight(keyboardHeight);
        }
    }

    private void saveResizedHeight() {
        float density = Variables.density;
        int heightDp = (int)(keyboardHeight / density);
        if (Method.isLandscape(getContext())) {
            heightDp = (int)(heightDp / 0.65f); // Reverse landscape factor
        }
        OverallShared.getInstance(getContext()).putString("height", String.valueOf(heightDp));
    }

    public void showToolbar() { topToolbar.showToolbar(); }
    public void showSuggestions() { topToolbar.showSuggestions(); }
    public QwertyCanvasKeyboardView getKeyboardView() { return keyboard; }
    public NumberCanvasView getNumberKeyboardView() { return numberKeyboard; }
    public ParentToolbar getTopToolbar() { return topToolbar; }
    public TextEditCanvasView getTextEditCanvas() { return textEditCanvas; }
    public EmojiCanvasView getEmojiView() { return emojiView; }
    public CanvasClipboardView getClipboardView() { return clipboardView; }

    public void setOnParentToolbarEventListener(ParentToolbar.OnParentToolbarEventListener listener) {
        this.externalListener = listener;
    }
}