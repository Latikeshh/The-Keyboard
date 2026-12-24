package com.laki.keyboard.ui.activity;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;

import com.laki.keyboard.ui.components.LakiButton;
import com.laki.keyboard.ui.components.LakiEditText;
import com.laki.keyboard.ui.components.LakiIcon;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiToast;
import com.laki.keyboard.ui.components.LakiToolbar;
import com.laki.keyboard.ui.components.LakiView;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.IconView;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReplaceActivity extends BaseActivity {

    private EditText etInputText;
    private LinearLayout pairContainer;
    private TextView tvResult;
    private final List<PairViews> pairViewsList = new ArrayList<>();

    private static class PairViews {
        EditText etFind;
        EditText etReplace;
        View root;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        LinearLayout root = LakiLayout.vertical(this, MATCH, MATCH);
        root.setBackgroundColor(Color.parseColor("#0F0F12"));

        root.addView(LakiToolbar.standard(this, "AI Text Replacer"));

        ScrollView scroll = LakiLayout.add(root, LakiLayout.scroll(this, MATCH, 0), MATCH, 0);
        LakiParams.weight(scroll, 1.0f);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout content = LakiLayout.add(scroll, LakiLayout.vertical(this, MATCH, WRAP), MATCH, WRAP);
        LakiView.padding(content, 20, 20, 20, 40);

        // Input Section
        LakiLayout.add(content, LakiText.sectionTitle(this, "Input Text"), MATCH, WRAP);
        etInputText = LakiEditText.multiLine(this, "Paste your text here...", 4);
        LakiLayout.add(content, etInputText, MATCH, 150);
        LakiParams.margin(etInputText, 0, 10, 0, 24);

        // Pairs Section
        LinearLayout pairsHeader = LakiLayout.add(content, LakiLayout.horizontal(this, MATCH, WRAP), MATCH, WRAP);
        LakiLayout.add(pairsHeader, LakiText.sectionTitle(this, "Replacement Rules"), 0, WRAP).setLayoutParams(new LinearLayout.LayoutParams(0, WRAP, 1.0f));
        
        TextView btnAdd = LakiText.status(this, "+ ADD RULE", Color.CYAN);
        LakiLayout.add(pairsHeader, btnAdd, WRAP, WRAP);
        btnAdd.setOnClickListener(v -> addReplacementPair("", ""));

        pairContainer = LakiLayout.add(content, LakiLayout.vertical(this, MATCH, WRAP), MATCH, WRAP);
        LakiParams.margin(pairContainer, 0, 10, 0, 10);

        // Add initial pair
        addReplacementPair("", "");

        // Actions
        Button btnReplace = LakiLayout.add(content, LakiButton.primary(this, "EXECUTE REPLACE"), MATCH, WRAP);
        LakiParams.margin(btnReplace, 0, 20, 0, 10);
        
        Button btnCopy = LakiLayout.add(content, LakiButton.secondary(this, "COPY TO CLIPBOARD"), MATCH, WRAP);
        LakiParams.margin(btnCopy, 0, 0, 0, 24);

        // Result Section
        LakiLayout.add(content, LakiText.sectionTitle(this, "Final Output"), MATCH, WRAP);
        tvResult = LakiLayout.add(content, LakiText.body(this, "Ready for transformation...", 0x66FFFFFF), MATCH, WRAP);
        tvResult.setBackground(createResultBg());
        LakiView.padding(tvResult, 18);
        LakiParams.margin(tvResult, 0, 10, 0, 0);

        setContentView(root);

        btnReplace.setOnClickListener(v -> smartReplace());
        btnCopy.setOnClickListener(v -> copyToClipboard());
    }

    private void addReplacementPair(String find, String replace) {
        LinearLayout row = LakiLayout.horizontal(this, MATCH, WRAP);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LakiView.padding(row, 0, 8, 0, 8);

        EditText ef = LakiEditText.normal(this, "Find...");
        ef.setText(find);
        LakiLayout.add(row, ef, 0, 50).setLayoutParams(new LinearLayout.LayoutParams(0, Method.dpToPx(this, 50), 1.0f));
        LakiParams.margin(ef, 0, 0, 4, 0);

        EditText er = LakiEditText.normal(this, "Replace...");
        er.setText(replace);
        LakiLayout.add(row, er, 0, 50).setLayoutParams(new LinearLayout.LayoutParams(0, Method.dpToPx(this, 50), 1.0f));
        LakiParams.margin(er, 4, 0, 4, 0);

        IconView ivDel = LakiIcon.premium(this, IconType.BACK, 36, Color.WHITE, 0x33FF0000, 10);
        ivDel.setRotation(45); // Make it look like an 'X'
        LakiLayout.add(row, ivDel, 36, 36);
        
        PairViews pv = new PairViews();
        pv.etFind = ef;
        pv.etReplace = er;
        pv.root = row;
        pairViewsList.add(pv);
        pairContainer.addView(row);

        ivDel.setOnClickListener(v -> {
            if (pairViewsList.size() > 1) {
                pairContainer.removeView(row);
                pairViewsList.remove(pv);
            } else {
                ef.setText("");
                er.setText("");
            }
        });
    }

    private void smartReplace() {
        String input = etInputText.getText().toString();
        if (input.isEmpty()) {
            LakiToast.showError(this, "Nothing to process");
            return;
        }

        String result = input;
        int count = 0;

        for (PairViews pv : pairViewsList) {
            String f = pv.etFind.getText().toString();
            String r = pv.etReplace.getText().toString();

            if (!f.isEmpty()) {
                // Escaping special characters to ensure symbolic data works
                String escapedFind = Pattern.quote(f);
                result = result.replaceAll(escapedFind, Matcher.quoteReplacement(r));
                count++;
            }
        }

        if (count == 0) {
            LakiToast.showInfo(this, "No valid rules defined");
        } else {
            tvResult.setText(result);
            tvResult.setTextColor(Color.WHITE);
            LakiToast.showSuccess(this, "Replacement Complete");
        }
    }

    private void copyToClipboard() {
        String text = tvResult.getText().toString();
        if (text.isEmpty() || text.equals("Ready for transformation...")) return;
        Method.copyToClipboard(this, text);
        LakiToast.showSuccess(this, "Result Copied!");
    }

    private GradientDrawable createResultBg() {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(0x14FFFFFF);
        gd.setCornerRadius(Method.dpToPx(this, 12));
        gd.setStroke(Method.dpToPx(this, 1), 0x26FFFFFF, Method.dpToPx(this, 4), Method.dpToPx(this, 4));
        return gd;
    }
}
