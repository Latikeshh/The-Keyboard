package com.laki.keyboard.ui.activity;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.laki.keyboard.calci.CalculatorEvaluator;
import com.laki.keyboard.ui.components.LakiEditText;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiView;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;

public class CalculatorActivity extends BaseActivity {

    private EditText input;
    private TextView resultText;
    private TextView expressionPreview;
    private boolean isKeyboardVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = LakiLayout.vertical(this, LakiLayout.MATCH, LakiLayout.MATCH);
        root.setBackgroundColor(Color.BLACK);

        // Custom Toolbar with Keyboard Toggle
        View toolbar = createLakiToolbar("Smart Calculator", "Solve expressions & equations", true, null, null);
        ImageView kbToggle = new ImageView(this);
        kbToggle.setImageResource(android.R.drawable.ic_menu_edit);
        kbToggle.setColorFilter(Color.WHITE);
        int p = Method.dpToPx(this, 12);
        kbToggle.setPadding(p, p, p, p);
        kbToggle.setOnClickListener(v -> toggleKeyboard());
        
        // Find the inner layout of the toolbar to add the toggle
        if (toolbar instanceof LinearLayout) {
            LinearLayout tl = (LinearLayout) toolbar;
            if (tl.getChildCount() > 0 && tl.getChildAt(0) instanceof LinearLayout) {
                ((LinearLayout)tl.getChildAt(0)).addView(kbToggle, new LinearLayout.LayoutParams(Method.dpToPx(this, 48), Method.dpToPx(this, 48)));
            }
        }
        root.addView(toolbar);

        // Result Card (Top Section) - Fixed at top
        LinearLayout resultCard = LakiLayout.add(root, LakiLayout.vertical(this, LakiLayout.MATCH, LakiLayout.WRAP), LakiLayout.MATCH, LakiLayout.WRAP);
        resultCard.setBackground(getCardDrawable(0x1AFFFFFF, 0));
        LakiView.padding(resultCard, 32, 40, 32, 40);
        resultCard.setGravity(Gravity.END);

        expressionPreview = LakiLayout.add(resultCard, new TextView(this), LakiLayout.WRAP, LakiLayout.WRAP);
        expressionPreview.setTextColor(Color.GRAY);
        expressionPreview.setTextSize(18);
        expressionPreview.setText("");

        resultText = LakiLayout.add(resultCard, new TextView(this), LakiLayout.WRAP, LakiLayout.WRAP);
        resultText.setTextColor(Variables.COLOR_ACCENT);
        resultText.setTextSize(38);
        resultText.setTypeface(null, Typeface.BOLD);
        resultText.setText("0");
        LakiParams.margin(resultText, 0, 4, 0, 0);

        // Input & Controls (Bottom Section)
        ScrollView scroll = LakiLayout.add(root, LakiLayout.scroll(this, LakiLayout.MATCH, 0), LakiLayout.MATCH, 0);
        LakiParams.weight(scroll, 1.0f);
        scroll.setFillViewport(true);

        LinearLayout content = LakiLayout.add(scroll, LakiLayout.vertical(this, LakiLayout.MATCH, LakiLayout.WRAP), LakiLayout.MATCH, LakiLayout.WRAP);
        LakiView.padding(content, 20, 20, 20, 20);

        input = LakiLayout.add(content, LakiEditText.create(this, "Type or use buttons..."), LakiLayout.MATCH, LakiLayout.WRAP);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        input.setInputType(InputType.TYPE_NULL); // Prevent keyboard by default
        input.setOnClickListener(v -> {
            // Do nothing on click to prevent auto-keyboard, use toggle instead
        });
        LakiParams.margin(input, 0, 0, 0, 20);

        // Control Buttons (AC, DEL)
        LinearLayout controlRow = createShortcutRow(new String[]{"AC", "DEL", "(", ")", "^", "="});
        LakiLayout.add(content, controlRow, LakiLayout.MATCH, LakiLayout.WRAP);
        LakiParams.margin(controlRow, 0, 0, 0, 10);

        // Math Rows
        String[][] rows = {
            {"7", "8", "9", "/", "sqrt"},
            {"4", "5", "6", "*", "x^2"},
            {"1", "2", "3", "-", "x^3"},
            {"0", ".", "x", "+", "pi"}
        };

        for (String[] rowItems : rows) {
            LinearLayout row = createShortcutRow(rowItems);
            LakiLayout.add(content, row, LakiLayout.MATCH, LakiLayout.WRAP);
            LakiParams.margin(row, 0, 0, 0, 10);
        }

        // Functions Expandable/Scrollable
        LakiLayout.add(content, LakiText.subtitle(this, "Functions & Units"), LakiLayout.MATCH, LakiLayout.WRAP);
        HorizontalScrollView hScroll = LakiLayout.add(content, new HorizontalScrollView(this), LakiLayout.MATCH, LakiLayout.WRAP);
        hScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout funcRow = LakiLayout.horizontal(this, LakiLayout.WRAP, LakiLayout.WRAP);
        hScroll.addView(funcRow);
        
        String[] funcs = {"sin(", "cos(", "tan(", "log(", "ln(", "abs(", "ceil(", "floor(", "kg to lb", "m to ft", "c to f", "mb to gb"};
        for (String f : funcs) {
            TextView tv = new TextView(this);
            tv.setText(f);
            tv.setTextColor(Color.WHITE);
            tv.setBackground(getCardDrawable(0x26FFFFFF, Method.dpToPx(this, 12)));
            LakiView.padding(tv, 24, 12, 24, 12);
            LakiParams.margin(tv, 0, 10, 12, 10);
            tv.setOnClickListener(v -> insertText(f.contains("(") ? f : (f + " ")));
            funcRow.addView(tv);
        }

        setContentView(root);

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String val = s.toString();
                expressionPreview.setText(val);
                String res = CalculatorEvaluator.evaluate(val);
                if (res != null) {
                    resultText.setText(res);
                } else {
                    resultText.setText(val.isEmpty() ? "0" : "...");
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void toggleKeyboard() {
        if (input.getInputType() == InputType.TYPE_NULL) {
            input.setInputType(InputType.TYPE_CLASS_TEXT);
            input.requestFocus();
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
        } else {
            input.setInputType(InputType.TYPE_NULL);
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
        }
    }

    private void insertText(String text) {
        int start = Math.max(input.getSelectionStart(), 0);
        int end = Math.max(input.getSelectionEnd(), 0);
        input.getText().replace(Math.min(start, end), Math.max(start, end), text, 0, text.length());
    }

    private LinearLayout createShortcutRow(String[] items) {
        LinearLayout row = LakiLayout.horizontal(this, LakiLayout.MATCH, LakiLayout.WRAP);
        row.setWeightSum(items.length);
        for (String s : items) {
            TextView btn = new TextView(this);
            btn.setText(s);
            btn.setTextColor(Color.WHITE);
            btn.setGravity(Gravity.CENTER);
            btn.setTextSize(16);
            btn.setTypeface(null, Typeface.BOLD);
            
            int color = 0x33FFFFFF;
            if (s.equals("AC")) color = 0x4DFF5252; // Reddish
            if (s.equals("=")) color = Variables.COLOR_ACCENT;
            
            btn.setBackground(getCardDrawable(color, Method.dpToPx(this, 10)));
            LakiView.padding(btn, 0, 18, 0, 18);
            
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LakiLayout.WRAP, 1.0f);
            lp.rightMargin = Method.dpToPx(this, 6);
            btn.setLayoutParams(lp);
            
            btn.setOnClickListener(v -> {
                int pos = input.getSelectionStart();
                switch (s) {
                    case "AC": input.setText(""); break;
                    case "DEL":
                        if (pos > 0) input.getText().delete(pos - 1, pos);
                        break;
                    case "x^2": insertText("^2"); break;
                    case "x^3": insertText("^3"); break;
                    case "sqrt": insertText("sqrt("); break;
                    case "=":
                        String result = resultText.getText().toString();
                        if (!result.equals("...") && !result.equals("0")) {
                            input.setText(result.startsWith("x=") ? result.substring(2) : result);
                            input.setSelection(input.getText().length());
                        }
                        break;
                    default:
                        String toInsert = s;
                        if (s.matches("[0-9.]") || s.equals("x") || s.equals("pi") || s.equals("e")) {
                            // Single char
                        } else {
                            toInsert = s + " ";
                        }
                        insertText(toInsert);
                        break;
                }
            });
            row.addView(btn);
        }
        return row;
    }

    private GradientDrawable getCardDrawable(int color, int radius) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(radius);
        return gd;
    }
}
