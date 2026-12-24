package com.laki.keyboard.ui.activity;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.laki.keyboard.R;
import com.laki.keyboard.managers.ThemeManager;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiToolbar;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

/**
 * Enhanced Base activity using centralized LakiToolbar for consistent design.
 */
public abstract class BaseActivity extends AppCompatActivity {

    protected final String TAG = getClass().getSimpleName();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        
        Method.init(this);
        LakiLogger.init(this);

        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            logE("Uncaught Exception", throwable);
            if (getHandler() != null) {
                getHandler().handleError(throwable);
            }
        });
    }

    /**
     * Programmatically creates and returns a professional Laki Toolbar using LakiToolbar component.
     */
    protected View createLakiToolbar(String title, @Nullable String subtitle, boolean showBack, @Nullable IconType rightIcon, @Nullable View.OnClickListener rightListener) {
        return LakiToolbar.create(this, title, subtitle, showBack, rightIcon, rightListener);
    }

    /**
     * Sets the activity content with an automatic standardized toolbar.
     */
    protected void setLakiContentView(View content, String title, @Nullable String subtitle) {
        setLakiContentView(content, title, subtitle, null, null);
    }

    protected View toolbarView;
    protected View contentView;

    protected void setLakiContentView(View content, String title, @Nullable String subtitle, boolean showBack, @Nullable IconType rightIcon, @Nullable View.OnClickListener rightListener) {
        LinearLayout root = LakiLayout.vertical(this, MATCH, MATCH);
        boolean isGlassTheme = "liquid_glass".equalsIgnoreCase(Method.getKeyClr()) || "glass".equalsIgnoreCase(Method.getKeyClr()) || "#glass".equalsIgnoreCase(Method.getBgClr());
        if (isGlassTheme) {
            Method.applyBackground(root, "#glass");
        } else {
            root.setBackgroundColor(Color.BLACK);
        }
        
        // Add Standardized Toolbar
        toolbarView = createLakiToolbar(title, subtitle, showBack, rightIcon, rightListener);
        root.addView(toolbarView);
        
        // Add Content
        contentView = content;
        if (content.getLayoutParams() == null) {
            content.setLayoutParams(new LinearLayout.LayoutParams(MATCH, 0, 1.0f));
        } else if (content.getLayoutParams() instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) content.getLayoutParams();
            lp.weight = 1.0f;
            lp.height = 0;
            content.setLayoutParams(lp);
        }
        root.addView(content);

        setContentView(root);
    }

    protected void setLakiContentView(View content, String title, @Nullable String subtitle, @Nullable IconType rightIcon, @Nullable View.OnClickListener rightListener) {
        setLakiContentView(content, title, subtitle, true, rightIcon, rightListener);
    }

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        applyEdgeToEdgeInsets();
    }

    @Override
    public void setContentView(View view) {
        super.setContentView(view);
        applyEdgeToEdgeInsets();
    }

    protected void applyEdgeToEdgeInsets() {
        View root = findViewById(android.R.id.content);
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
                
                if (toolbarView != null) {
                    toolbarView.setPadding(toolbarView.getPaddingLeft(), systemBars.top, toolbarView.getPaddingRight(), toolbarView.getPaddingBottom());
                }
                
                if (contentView != null) {
                    contentView.setPadding(contentView.getPaddingLeft(), contentView.getPaddingTop(), contentView.getPaddingRight(), systemBars.bottom);
                }
                
                return insets;
            });
        }
    }

    protected void setupBackButton() {
        ImageView ivBack = findViewById(R.id.ivBack);
        if (ivBack != null) {
            ivBack.setImageDrawable(Icons.getDrawable(IconType.BACK, 24, Color.WHITE));
            // Ensure proper icon height and touch target
            ViewGroup.LayoutParams lp = ivBack.getLayoutParams();
            if (lp != null) {
                lp.height = Method.dpToPx(this, 48);
                lp.width = Method.dpToPx(this, 48);
                ivBack.setLayoutParams(lp);
            }
            ivBack.setOnClickListener(v -> finish());
        }
    }

    protected void logD(String message) {
        LakiLogger.d("[" + TAG + "] " + message);
    }

    protected void logE(String message) {
        LakiLogger.e("[" + TAG + "] " + message);
    }

    protected void logE(String message, Throwable t) {
        LakiLogger.e("[" + TAG + "] " + message, t);
    }

    protected ErrorHandler getHandler() {
        return null;
    }

    public interface ErrorHandler {
        void handleError(Throwable t);
    }
}
