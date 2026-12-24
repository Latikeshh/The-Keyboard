package com.laki.keyboard.ui.activity;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.laki.keyboard.R;
import com.laki.keyboard.ui.views.BubbleView;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

public class BubbleFontUsageActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bubble_font_usage);

        setupBackButton();
        bindPreviewData();
    }

    @Override
    protected void setupBackButton() {
        ImageView ivBack = findViewById(R.id.ivBack);
        if (ivBack != null) {
            ivBack.setImageDrawable(Icons.getDrawable(IconType.BACK, 24, Color.WHITE));
            ivBack.setOnClickListener(v -> finish());
        }
    }

    private void bindPreviewData() {
        TextView subtitle = findViewById(R.id.tvBubbleSubtitle);
        if (subtitle != null) {
            subtitle.setText("SVG bubble preview for alphabets (A-Z) and numbers (0-9), with cleaned outer-frame removal.");
        }

        TextView section2 = findViewById(R.id.tvSectionLetters2);
        TextView section3 = findViewById(R.id.tvSectionLetters3);
        TextView section4 = findViewById(R.id.tvSectionDigits1);
        TextView section5 = findViewById(R.id.tvSectionDigits2);

        BubbleView lettersRow1 = findViewById(R.id.previewLettersRow1);
        BubbleView lettersRow2 = findViewById(R.id.previewLettersRow2);
        BubbleView lettersRow3 = findViewById(R.id.previewLettersRow3);
        BubbleView digitsRow1 = findViewById(R.id.previewDigitsRow1);
        BubbleView digitsRow2 = findViewById(R.id.previewDigitsRow2);

        if (lettersRow1 != null) {
            lettersRow1.setPreviewText("ABCDEFGHI");
            lettersRow1.setVisibility(View.VISIBLE);
        }
        if (lettersRow2 != null) {
            lettersRow2.setPreviewText("JKLMNOPQR");
            lettersRow2.setVisibility(View.VISIBLE);
        }
        if (lettersRow3 != null) {
            lettersRow3.setPreviewText("STUVWXYZ");
            lettersRow3.setVisibility(View.VISIBLE);
        }
        if (section2 != null) section2.setVisibility(View.VISIBLE);
        if (section3 != null) section3.setVisibility(View.VISIBLE);
        if (section4 != null) section4.setVisibility(View.VISIBLE);
        if (section5 != null) section5.setVisibility(View.VISIBLE);

        if (digitsRow1 != null) {
            digitsRow1.setPreviewText("12345678");
            digitsRow1.setVisibility(View.VISIBLE);
        }
        if (digitsRow2 != null) {
            digitsRow2.setPreviewText("34567890");
            digitsRow2.setVisibility(View.VISIBLE);
        }
    }
}
