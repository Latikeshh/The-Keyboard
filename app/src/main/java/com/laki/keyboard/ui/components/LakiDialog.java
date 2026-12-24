package com.laki.keyboard.ui.components;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.cardview.widget.CardView;

import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.IconView;

/**
 * Enhanced LakiDialog Builder. Optimized for minimum LOC via deep chaining.
 */
public class LakiDialog {

    private final Context context;
    private String title, message, posText, negText;
    private IconType icon;
    private View customView;
    private View.OnClickListener posListener, negListener;
    private boolean cancelable = true;

    private Dialog dialog;

    public LakiDialog(Context context) { this.context = context; }
    public LakiDialog setTitle(String t) { this.title = t; return this; }
    public LakiDialog setMessage(String m) { this.message = m; return this; }
    public LakiDialog setIcon(IconType i) { this.icon = i; return this; }
    public LakiDialog setCustomView(View v) { this.customView = v; return this; }
    public LakiDialog setCancelable(boolean c) { this.cancelable = c; return this; }
    public LakiDialog setPositiveButton(String t, View.OnClickListener l) { this.posText = t; this.posListener = l; return this; }
    public LakiDialog setNegativeButton(String t, View.OnClickListener l) { this.negText = t; this.negListener = l; return this; }

    public Dialog show() {
        LinearLayout root = LakiLayout.vertical(context, MATCH, WRAP);
        LakiView.padding(LakiView.gravity(root, Gravity.CENTER_HORIZONTAL), 16, 24, 16, 24);

        if (icon != null) LakiParams.margin(LakiLayout.add(root, LakiIcon.accent(context, icon), 64, 64), 0, 0, 0, 20);
        if (title != null) LakiParams.margin(setupText(LakiLayout.add(root, LakiText.header(context, title), MATCH, WRAP)), 0, 0, 0, 12);
        if (message != null) LakiParams.margin(setupText(LakiLayout.add(root, LakiText.body(context, message), MATCH, WRAP)), 0, 0, 0, 24);

        if (customView != null) {
            if (customView.getParent() != null) ((ViewGroup) customView.getParent()).removeView(customView);
            LakiLayout.add(root, customView, MATCH, WRAP);
        }

        if (posText != null || negText != null) {
            LinearLayout bl = LakiParams.margin(LakiLayout.add(root, LakiLayout.horizontal(context, MATCH, WRAP), MATCH, WRAP), 0, 16, 0, 0);
            if (negText != null) setupBtn(LakiLayout.add(bl, LakiButton.secondary(context, negText), 0, 52), negListener, true);
            if (posText != null) setupBtn(LakiLayout.add(bl, LakiButton.primary(context, posText), 0, 52), posListener, false);
        }

        dialog = createBaseDialog(context, root);
        dialog.setCancelable(cancelable);
        dialog.show();
        return dialog;
    }

    private TextView setupText(TextView tv) { tv.setGravity(Gravity.CENTER); return tv; }

    private void setupBtn(View v, View.OnClickListener l, boolean margin) {
        LakiParams.weight(v, 1f);
        if (margin) LakiParams.margin(v, 0, 0, 8, 0);
        v.setOnClickListener(view -> {
            if (l != null) l.onClick(view);
            if (dialog != null) dialog.dismiss();
        });
    }

    public static void showTestKeyboardDialog(Context context) {
        LinearLayout root = LakiLayout.vertical(context, MATCH, WRAP);
        LakiView.padding(LakiView.gravity(root, Gravity.CENTER_HORIZONTAL), 12);
        LakiLayout.add(root, LakiText.header(context, "Test Your Keyboard"), WRAP, WRAP).setGravity(Gravity.CENTER);

        EditText et = LakiEditText.multiLine(context, "Start typing here...", 3);
        Method.applyRoundedBg(et, 0xFF1F222B, 12);
        et.setPadding(Method.dpToPx(context, 14), Method.dpToPx(context, 12), Method.dpToPx(context, 14), Method.dpToPx(context, 12));
        LinearLayout cc = LakiParams.gravity(LakiLayout.add(root, LakiLayout.horizontal(context, WRAP, WRAP), WRAP, WRAP), Gravity.CENTER_HORIZONTAL);
        
        LinearLayout sc = LakiParams.margin(LakiView.padding(LakiLayout.add(cc, LakiLayout.horizontal(context, WRAP, WRAP), WRAP, WRAP), 16, 8, 16, 8), 0, 4, 8, 4);
        Method.applyRoundedBg(sc, 0x1AFFFFFF, 12);
        IconView iv = LakiParams.margin(LakiLayout.add(sc, LakiIcon.custom(context, IconType.INFO, 20, Color.WHITE), WRAP, WRAP), 0, 0, 8, 0);
        TextView tv = LakiLayout.add(sc, LakiText.status(context, "Detecting...", Color.WHITE), WRAP, WRAP);

        LinearLayout ts = LakiView.padding(LakiLayout.add(cc, LakiLayout.horizontal(context, WRAP, WRAP), WRAP, WRAP), 4, 4, 4, 4);
        Method.applyRoundedBg(ts, 0x1AFFFFFF, 12);
        TextView mText = styleMode(LakiLayout.add(ts, LakiText.status(context, " A ", Color.WHITE), WRAP, WRAP), true);
        TextView mNum = styleMode(LakiLayout.add(ts, LakiText.status(context, " 1 ", 0x80FFFFFF), WRAP, WRAP), false);

        mText.setOnClickListener(v -> switchMode(et, mText, mNum, true));
        mNum.setOnClickListener(v -> switchMode(et, mText, mNum, false));

        LakiParams.margin(LakiLayout.add(root, et, MATCH, 90), 8, 8, 8, 8);

        LinearLayout btnRow = LakiLayout.horizontal(context, MATCH, WRAP);
        Button notifTest = LakiLayout.add(btnRow, LakiButton.secondary(context, "NOTIFICATION TEST"), 0, 52);
        notifTest.setTextSize(12);
        notifTest.setPadding(Method.dpToPx(context, 4), 0, Method.dpToPx(context, 4), 0);
        ((LinearLayout.LayoutParams) notifTest.getLayoutParams()).weight = 1.3f;
        LakiParams.margin(notifTest, 0, 0, 4, 0);

        Button done = LakiLayout.add(btnRow, LakiButton.primary(context, "DONE"), 0, 52);
        done.setTextSize(13);
        done.setPadding(Method.dpToPx(context, 4), 0, Method.dpToPx(context, 4), 0);
        ((LinearLayout.LayoutParams) done.getLayoutParams()).weight = 0.7f;
        LakiParams.margin(done, 4, 0, 0, 0);

        LakiParams.margin(LakiLayout.add(root, btnRow, MATCH, WRAP), 0, 8, 0, 0);

        Dialog d = createBaseDialog(context, root);
        Handler h = new Handler(Looper.getMainLooper());
        Runnable task = new Runnable() { @Override public void run() { updateStatus(context, iv, tv); h.postDelayed(this, 1000); } };
        d.setOnShowListener(di -> { et.requestFocus(); h.post(task); });
        d.setOnDismissListener(di -> h.removeCallbacks(task));
        done.setOnClickListener(v -> d.dismiss());
        notifTest.setOnClickListener(v -> {
            d.dismiss();
            com.laki.keyboard.utils.helpers.Navigator.launch(context, com.laki.keyboard.ui.activity.NotificationTestActivity.class);
        });
        d.show();
    }

    private static TextView styleMode(TextView tv, boolean active) {
        LakiView.padding(tv, 12, 4, 12, 4);
        if (active) Method.applyRoundedBg(tv, 0x33FFFFFF, 8);
        return tv;
    }

    private static void switchMode(EditText et, TextView t, TextView n, boolean text) {
        et.setInputType(text ? (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE) : InputType.TYPE_CLASS_NUMBER);
        t.setTextColor(text ? Color.WHITE : 0x80FFFFFF);
        n.setTextColor(text ? 0x80FFFFFF : Color.WHITE);
        Method.applyRoundedBg(t, text ? 0x33FFFFFF : 0, 8);
        Method.applyRoundedBg(n, text ? 0 : 0x33FFFFFF, 8);
        et.setSelection(et.getText().length());
    }

    public static Dialog createBaseDialog(Context context, View view) {
        Dialog d = new Dialog(context);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        CardView cv = new CardView(context);
        cv.setRadius(Method.dpToPx(context, 32f));
        cv.setCardBackgroundColor(Variables.COLOR_DIALOG_BG);
        cv.setUseCompatPadding(true);
        LinearLayout c = new LinearLayout(context);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(Method.dpToPx(context, 8), Method.dpToPx(context, 16), Method.dpToPx(context, 8), Method.dpToPx(context, 16));
        if (view.getParent() != null) ((ViewGroup) view.getParent()).removeView(view);
        c.addView(view);
        cv.addView(c);
        d.setContentView(cv);
        Window w = d.getWindow();
        if (w != null) {
            w.setLayout(-1, -2);
            w.setBackgroundDrawable(new ColorDrawable(0));
            w.setDimAmount(0.75f);
        }
        return d;
    }

    private static void updateStatus(Context c, IconView i, TextView t) {
        String id = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
        boolean active = id != null && id.contains(c.getPackageName());
        if (i != null) { i.setIcon(active ? IconType.CHECK : IconType.CROSS); i.setIconColor(active ? 0xFF4CAF50 : 0xFFF44336); }
        if (t != null) { t.setText(active ? "Keyboard Active" : "Not Active"); t.setTextColor(active ? 0xFF4CAF50 : 0xFFF44336); }
    }
}
