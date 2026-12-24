package com.laki.keyboard.games.wordboard;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiToolbar;
import com.laki.keyboard.ui.components.LakiView;
import com.laki.keyboard.utils.Method;

public class WordBoardUI {
    public LinearLayout root;
    public TextView tvScore, tvMode, tvTimer, tvCurrentWord;
    public WordTargetView wordTargetView;
    public WordBoardGridView gridView;

    public static WordBoardUI build(Context c) {
        WordBoardUI ui = new WordBoardUI();
        ui.root = LakiLayout.vertical(c, MATCH, MATCH);
        ui.root.setBackgroundColor(0xFF0F0F12);

        LakiLayout.add(ui.root, LakiToolbar.create(c, "Word Board", null, true, null, null), MATCH, WRAP);

        LinearLayout stats = LakiLayout.add(ui.root, LakiLayout.horizontal(c, MATCH, WRAP), MATCH, WRAP);
        LakiView.padding(stats, 16, 12, 16, 12);

        ui.tvScore = LakiLayout.add(stats, LakiText.create(c, "Score: 0", 0xFF00B0FF, 15, true), 0, WRAP);
        LakiParams.weight(ui.tvScore, 1f);

        ui.tvMode = LakiLayout.add(stats, LakiText.create(c, "", 0xFFFFD740, 12, true), WRAP, WRAP);
        ui.tvMode.setVisibility(View.GONE);
        LakiView.padding(ui.tvMode, 10, 3, 10, 3);
        Method.applyRoundedBg(ui.tvMode, 0x1A000000, 12);

        ui.tvTimer = LakiLayout.add(stats, LakiText.create(c, "00:00", 0xFFE0E0E0, 15, true), 0, WRAP);
        LakiParams.weight(ui.tvTimer, 1f);
        ui.tvTimer.setGravity(Gravity.END);

        ui.wordTargetView = LakiLayout.add(ui.root, new WordTargetView(c), MATCH, WRAP);
        LakiParams.margin(ui.wordTargetView, 12, 4, 12, 0);

        LinearLayout gridBox = LakiLayout.add(ui.root, LakiLayout.vertical(c, MATCH, 0), MATCH, 0);
        LakiParams.weight(gridBox, 1f);
        LakiView.gravity(gridBox, Gravity.CENTER);

        ui.gridView = LakiLayout.add(gridBox, new WordBoardGridView(c), MATCH, WRAP);
        LakiParams.margin(ui.gridView, 16, 16, 16, 16);

        ui.tvCurrentWord = LakiLayout.add(ui.root, LakiText.create(c, "", 0xFF00B0FF, 28, true), MATCH, 52);
        ui.tvCurrentWord.setGravity(Gravity.CENTER);
        ui.tvCurrentWord.setLetterSpacing(0.1f);

        return ui;
    }
}
