package com.laki.keyboard.ui.activity;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.laki.keyboard.models.Key;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiToast;
import com.laki.keyboard.ui.views.NumberCanvasView;
import com.laki.keyboard.ui.views.RootLayoutKeyboard;
import com.laki.keyboard.utils.helpers.Navigator;

public class SecretPasswordActivity extends BaseActivity implements NumberCanvasView.OnNumberEventListener {

    private StringBuilder inputPassword = new StringBuilder();
    private TextView tvDisplay;
    private final String CORRECT_PASSWORD = "1234";
    private RootLayoutKeyboard rootLayout;
    private boolean isFirstResume = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout mainContainer = new LinearLayout(this);
        mainContainer.setOrientation(LinearLayout.VERTICAL);
        mainContainer.setBackgroundColor(Color.BLACK);
        mainContainer.setGravity(Gravity.CENTER_HORIZONTAL);

        // Header using LakiText
        tvDisplay = LakiText.bigHeader(this, "Enter Secret Code");
        tvDisplay.setGravity(Gravity.CENTER);
        mainContainer.addView(tvDisplay, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        rootLayout = new RootLayoutKeyboard(this);
        rootLayout.showNumberKeyboard();
        rootLayout.getNumberKeyboardView().setOnNumberEventListener(this);
        
        // Customizing the internal toolbar using existing views
        rootLayout.getTopToolbar().showCustomToolbar();
        rootLayout.getTopToolbar().getCustomToolbar().setTitle("Secure Login");

        mainContainer.addView(rootLayout, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(mainContainer);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isFirstResume) {
            Navigator.launch(this, CustomizationActivity.class);
            finish();
        }
        isFirstResume = false;
    }

    @Override
    public void onNumberKey(Key key) {
        if (key.type == Key.Type.CHARACTER) {
            inputPassword.append(key.label);
            updateDisplay();
        } else if (key.type == Key.Type.BACKSPACE) {
            if (inputPassword.length() > 0) {
                inputPassword.deleteCharAt(inputPassword.length() - 1);
                updateDisplay();
            }
        } else if (key.type == Key.Type.ENTER) {
            verifyPassword();
        }
    }

    private void updateDisplay() {
        StringBuilder masked = new StringBuilder();
        for (int i = 0; i < inputPassword.length(); i++) {
            masked.append("*");
        }
        tvDisplay.setText(masked.length() == 0 ? "Enter Secret Code" : masked.toString());
    }

    private void verifyPassword() {
        if (CORRECT_PASSWORD.equals(inputPassword.toString())) {
            LakiToast.showSuccess(this, "Access Granted");
            Navigator.launch(this, SecretMenu.class);
            finish();
        } else {
            LakiToast.showError(this, "Incorrect Password");
            inputPassword.setLength(0);
            updateDisplay();
        }
    }
}


