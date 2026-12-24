package com.laki.keyboard.ui.activity;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.laki.keyboard.models.Key;
import com.laki.keyboard.ui.components.LakiButton;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.views.QwertyCanvasKeyboardView;
import com.laki.keyboard.ui.views.RootLayoutKeyboard;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.helpers.Navigator;
import com.laki.keyboard.utils.ui.icon.IconType;

/**
 * Interactive Keyboard Playground Activity.
 * Allows live previewing and testing of QWERTY, Numbers, Emojis, Text Editing,
 * Clipboard, Quick Menu, and Theme switching (Liquid Glass, RGB Glow, Dark, Light).
 */
public class TestKeyboardActivity extends BaseActivity {

    private EditText outputEditText;
    private RootLayoutKeyboard rootLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout mainContainer = LakiLayout.vertical(this, MATCH, MATCH);
        mainContainer.setBackgroundColor(0xFF0F1015);

        // 1. Output Text Area
        outputEditText = new EditText(this);
        outputEditText.setHint("Tap keys below to test live typing...");
        outputEditText.setHintTextColor(0x80FFFFFF);
        outputEditText.setTextColor(Color.WHITE);
        Method.applyRoundedBg(outputEditText, 0xFF1F222B, 12);
        outputEditText.setTextSize(16);
        outputEditText.setGravity(Gravity.TOP | Gravity.START);
        outputEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        outputEditText.setPadding(Method.dpToPx(this, 14), Method.dpToPx(this, 12), Method.dpToPx(this, 14), Method.dpToPx(this, 12));
        
        LinearLayout.LayoutParams lpEdit = new LinearLayout.LayoutParams(MATCH, Method.dpToPx(this, 90));
        lpEdit.setMargins(Method.dpToPx(this, 12), Method.dpToPx(this, 12), Method.dpToPx(this, 12), Method.dpToPx(this, 8));
        mainContainer.addView(outputEditText, lpEdit);

        // Scrollable Control Panel
        ScrollView scrollControls = LakiLayout.scroll(this, MATCH, WRAP);
        scrollControls.setVerticalScrollBarEnabled(false);
        LinearLayout controlsLayout = LakiLayout.vertical(this, MATCH, WRAP);
        scrollControls.addView(controlsLayout);
        mainContainer.addView(scrollControls, new LinearLayout.LayoutParams(MATCH, WRAP));

        // 2. Layout Mode Switcher Section
        TextView tvModeHeader = LakiText.body(this, "KEYBOARD LAYOUT VIEWS", 0xB3FFFFFF);
        tvModeHeader.setTextSize(11);
        LakiParams.margin(tvModeHeader, 16, 4, 16, 4);
        controlsLayout.addView(tvModeHeader);

        HorizontalScrollView modeScroll = new HorizontalScrollView(this);
        modeScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout modeRow = LakiLayout.horizontal(this, WRAP, WRAP);
        modeScroll.addView(modeRow);
        controlsLayout.addView(modeScroll, new LinearLayout.LayoutParams(MATCH, WRAP));

        addControlButton(modeRow, "QWERTY", v -> rootLayout.showKeyboard());
        addControlButton(modeRow, "Numbers & Math", v -> rootLayout.showNumberKeyboard());
        addControlButton(modeRow, "Emojis Grid", v -> rootLayout.showEmojiView());
        addControlButton(modeRow, "Text Editing", v -> rootLayout.showTextEdit());
        addControlButton(modeRow, "Clipboard", v -> rootLayout.showClipboard());
        addControlButton(modeRow, "Quick Menu", v -> rootLayout.showMenuCanvas());
        addControlButton(modeRow, "Notification Test", v -> Navigator.launch(this, NotificationTestActivity.class));

        // 3. Live Theme Switcher Section
        TextView tvThemeHeader = LakiText.body(this, "LIVE THEME SWITCHER", 0xB3FFFFFF);
        tvThemeHeader.setTextSize(11);
        LakiParams.margin(tvThemeHeader, 16, 8, 16, 4);
        controlsLayout.addView(tvThemeHeader);

        HorizontalScrollView themeScroll = new HorizontalScrollView(this);
        themeScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout themeRow = LakiLayout.horizontal(this, WRAP, WRAP);
        themeScroll.addView(themeRow);
        controlsLayout.addView(themeScroll, new LinearLayout.LayoutParams(MATCH, WRAP));

        addControlButton(themeRow, "Liquid Glass", v -> applyTheme("#glass", "liquid_glass", "#FFFFFF"));
        addControlButton(themeRow, "RGB Glow", v -> applyTheme("#000000", "rgb", "#FFFFFF"));
        addControlButton(themeRow, "Default Dark", v -> applyTheme(Variables.COLOR_DEFAULT_BG, Variables.COLOR_DEFAULT_KEY, Variables.COLOR_DEFAULT_TEXT));
        addControlButton(themeRow, "Light White", v -> applyTheme("#F1F3F4", "#FFFFFF", "#202124"));

        // 4. Keyboard View Container with Light Color Mixed Image Background
        android.widget.FrameLayout keyboardContainer = new android.widget.FrameLayout(this);
        keyboardContainer.setBackgroundResource(com.laki.keyboard.R.drawable.system_home_screen_light);
        keyboardContainer.setPadding(0, Method.dpToPx(this, 8), 0, Method.dpToPx(this, 8));

        rootLayout = new RootLayoutKeyboard(this);
        keyboardContainer.addView(rootLayout, new android.widget.FrameLayout.LayoutParams(MATCH, WRAP));

        LinearLayout.LayoutParams lpKbd = new LinearLayout.LayoutParams(MATCH, WRAP);
        lpKbd.setMargins(0, Method.dpToPx(this, 8), 0, 0);
        mainContainer.addView(keyboardContainer, lpKbd);

        // Connect Key Events to Output Text Field
        rootLayout.getKeyboardView().setOnKeyEventListener(new QwertyCanvasKeyboardView.OnKeyEventListener() {
            @Override
            public void onKey(Key key) {
                handleKeyboardInput(key);
            }

            @Override
            public void onCursorMove(int direction) {
                int pos = outputEditText.getSelectionStart() + direction;
                if (pos >= 0 && pos <= outputEditText.getText().length()) {
                    outputEditText.setSelection(pos);
                }
            }

            @Override
            public void onBackspaceLongPress() {
                outputEditText.setText("");
            }
        });

        setLakiContentView(
            mainContainer,
            "Keyboard Playground",
            "Test QWERTY, Emojis, Numbers & Themes",
            true, // Enable back button
            IconType.INFO,
            v -> Navigator.launch(this, MainActivity.class)
        );
    }

    private void addControlButton(LinearLayout parent, String title, View.OnClickListener listener) {
        Button btn = LakiButton.secondary(this, title);
        btn.setTextSize(12);
        btn.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(WRAP, Method.dpToPx(this, 36));
        lp.setMargins(Method.dpToPx(this, 4), Method.dpToPx(this, 4), Method.dpToPx(this, 4), Method.dpToPx(this, 4));
        parent.addView(btn, lp);
    }

    private void applyTheme(String bg, String key, String text) {
        Method.setTheme(bg, key, text, true);
        rootLayout.setPreviewColors(bg, key, text);
        rootLayout.getKeyboardView().updateColors();
        rootLayout.showKeyboard();
    }

    private void handleKeyboardInput(Key key) {
        if (key == null) return;
        if (key.type == Key.Type.BACKSPACE) {
            int start = outputEditText.getSelectionStart();
            int end = outputEditText.getSelectionEnd();
            if (start != end) {
                outputEditText.getText().delete(start, end);
            } else if (start > 0) {
                outputEditText.getText().delete(start - 1, start);
            }
        } else if (key.type == Key.Type.ENTER) {
            outputEditText.append("\n");
        } else if (key.label != null) {
            outputEditText.append(key.label);
        }
    }
}
