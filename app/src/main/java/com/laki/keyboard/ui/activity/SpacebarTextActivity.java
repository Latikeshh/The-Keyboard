package com.laki.keyboard.ui.activity;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.activity.EdgeToEdge;

import com.laki.keyboard.managers.OverallShared;
import com.laki.keyboard.ui.components.LakiButton;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiToast;
import com.laki.keyboard.ui.components.LakiView;
import com.laki.keyboard.ui.views.KeyboardPreviewView;
import com.laki.keyboard.utils.Method;

public class SpacebarTextActivity extends BaseActivity {

    private OverallShared prefs;
    private KeyboardPreviewView previewView;
    private EditText etSpacebar;
    private String currentText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        prefs = OverallShared.getInstance(this);
        currentText = prefs.getString("s_text", "SpaceBar");

        // Root Container
        LinearLayout root = LakiLayout.vertical(this, MATCH, MATCH);
        root.setBackgroundColor(Color.BLACK);

        // Standardized Toolbar
        root.addView(createLakiToolbar("Spacebar Text", "Customize your key label", true, null, null));

        // Scrollable Content
        ScrollView scroll = LakiLayout.add(root, LakiLayout.scroll(this, MATCH, 0), MATCH, 0);
        LakiParams.weight(scroll, 1.0f);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout content = LakiLayout.add(scroll, LakiLayout.vertical(this, MATCH, WRAP), MATCH, WRAP);
        LakiView.padding(content, 24, 0, 24, 24);

        // Keyboard Preview
        LakiLayout.add(content, LakiText.subtitle(this, "Keyboard Preview"), MATCH, WRAP);
        LakiParams.margin(content.getChildAt(content.getChildCount()-1), 0, 24, 0, 12);

        previewView = LakiLayout.add(content, new KeyboardPreviewView(this), MATCH, WRAP);

        // Input Field Section
        LakiLayout.add(content, LakiText.subtitle(this, "Enter Spacebar Name (1-10 chars)"), MATCH, WRAP);
        LakiParams.margin(content.getChildAt(content.getChildCount()-1), 0, 32, 0, 12);

        etSpacebar = createStyledEditText();
        LakiLayout.add(content, etSpacebar, MATCH, WRAP);

        // Action Button
        Button btnSave = LakiLayout.add(content, LakiButton.primary(this, "SAVE CHANGES"), MATCH, WRAP);
        LakiParams.margin(btnSave, 0, 24, 0, 0);

        setContentView(root);

        // Initial Setup
        etSpacebar.setText(currentText);
        updateKeyboardPreview();

        // Listeners
        etSpacebar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentText = s.toString();
                updateKeyboardPreview();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnSave.setOnClickListener(v -> {
            String text = etSpacebar.getText().toString().trim();
            if (text.isEmpty()) {
                LakiToast.showError(this, "Minimum 1 letter required");
                return;
            }
            prefs.putString("s_text", text);
            LakiToast.showSuccess(this, "Spacebar Text Saved!");
            finish();
        });
    }

    private EditText createStyledEditText() {
        EditText et = new EditText(this);
        et.setHint("SpaceBar");
        et.setHintTextColor(0x4DFFFFFF);
        et.setTextColor(Color.WHITE);
        et.setTextSize(18);
        int p = Method.dpToPx(this, 16);
        et.setPadding(p, p, p, p);
        
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(0x1AFFFFFF);
        gd.setCornerRadius(Method.dpToPx(this, 16));
        gd.setStroke(Method.dpToPx(this, 1), 0x33FFFFFF);
        et.setBackground(gd);
        
        et.setFilters(new android.text.InputFilter[] { new android.text.InputFilter.LengthFilter(10) });
        et.setInputType(android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        return et;
    }

    private void updateKeyboardPreview() {
        if (previewView != null) {
            previewView.getKeyboardView().setSpacebarText(currentText);
        }
    }
}
