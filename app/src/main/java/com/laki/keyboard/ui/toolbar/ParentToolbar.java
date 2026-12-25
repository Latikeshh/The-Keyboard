package com.laki.keyboard.ui.toolbar;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import com.laki.keyboard.managers.AppThemeManager;
import com.laki.keyboard.ui.canvas.ToolbarCanvasView;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.ui.icon.IconType;

import java.util.List;

public class ParentToolbar extends LinearLayout {

    private MenuIconView menuIconView;
    private FrameLayout contentContainer;
    private ToolbarCanvasView toolbar;
    private SuggestionStripView suggestionStrip;
    private CustomToolbar customToolbar;

    public interface OnParentToolbarEventListener {
        void onSuggestionClick(String word);
        void onIconClick(IconType icon);
        void onMenuClick();
        void onMenuLongClick();
        void onPasteClick();
        void onIconDroppedOut(IconType icon, float x, float y);
    }

    private OnParentToolbarEventListener listener;

    public ParentToolbar(Context context) {
        super(context);
        try {
            init(context);
        } catch (Exception e) {
            LakiLogger.e("Error in ParentToolbar constructor", e);
        }
    }

    public ParentToolbar(Context context, AttributeSet attrs) {
        super(context, attrs);
        try {
            init(context);
        } catch (Exception e) {
            LakiLogger.e("Error in ParentToolbar constructor with attrs", e);
        }
    }

    private void init(Context context) {
        try {
            setOrientation(HORIZONTAL);
            
            menuIconView = new MenuIconView(context);
            // Menu area should be square and match toolbar height
            int menuWidth = (int) (Variables.topHeight);
            addView(menuIconView, new LayoutParams(menuWidth, LayoutParams.MATCH_PARENT));

            contentContainer = new FrameLayout(context);
            LayoutParams contentParams = new LayoutParams(0, LayoutParams.MATCH_PARENT, 1.0f);
            addView(contentContainer, contentParams);

            toolbar = new ToolbarCanvasView(context, null);
            suggestionStrip = new SuggestionStripView(context, null);
            customToolbar = new CustomToolbar(context, null);

            contentContainer.addView(toolbar, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            contentContainer.addView(suggestionStrip, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            contentContainer.addView(customToolbar, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

            showSuggestions();

            menuIconView.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        if (listener != null) {
                            listener.onMenuClick();
                        }
                    } catch (Exception e) {
                        LakiLogger.e("Error in menuIconView onClick", e);
                    }
                }
            });

            menuIconView.setOnLongClickListener(new OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    if (listener != null) {
                        listener.onMenuLongClick();
                        return true;
                    }
                    return false;
                }
            });

            toolbar.setOnToolbarEventListener(new ToolbarCanvasView.OnToolbarEventListener() {
                @Override
                public void onIconClick(IconType icon) {
                    try {
                        if (listener != null) {
                            listener.onIconClick(icon);
                        }
                    } catch (Exception e) {
                        LakiLogger.e("Error in toolbar onIconClick", e);
                    }
                }

            });

            suggestionStrip.setOnSuggestionEventListener(new SuggestionStripView.OnSuggestionEventListener() {
                @Override
                public void onSuggestionClick(String word) {
                    try {
                        if (listener != null) {
                            listener.onSuggestionClick(word);
                        }
                    } catch (Exception e) {
                        LakiLogger.e("Error in suggestionStrip onSuggestionClick", e);
                    }
                }

                @Override
                public void onPasteClick() {
                    if (listener != null) {
                        listener.onPasteClick();
                    }
                }
            });
            
            updateColors();
        } catch (Exception e) {
            LakiLogger.e("Error during ParentToolbar initialization", e);
        }
    }
    
    public void updateColors() {
        updateColors(null);
    }

    public void updateColors(AppThemeManager.ThemeColors theme) {
        try {
            toolbar.updateColors(theme);
            suggestionStrip.updateColors(theme);
            customToolbar.updateColors(theme);
            menuIconView.updateColors(theme);
        } catch (Exception e) {
            LakiLogger.e("Error in updateColors of ParentToolbar", e);
        }
    }
    
    public void setPasteButtonVisible(boolean visible) {
        suggestionStrip.setPasteButtonVisible(visible);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        try {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            int height = getMeasuredHeight();
            if (height > 0) {
                View menu = getChildAt(0);
                if (menu.getLayoutParams().width != height) {
                    menu.getLayoutParams().width = height;
                    requestLayout();
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Error in onMeasure of ParentToolbar", e);
        }
    }

    public void setOnParentToolbarEventListener(OnParentToolbarEventListener listener) {
        this.listener = listener;
    }

    public void showToolbar() {
        try {
            toolbar.setVisibility(View.VISIBLE);
            suggestionStrip.setVisibility(View.GONE);
            customToolbar.setVisibility(View.GONE);
            menuIconView.setMode(MenuIconView.MODE_MENU);
        } catch (Exception e) {
            LakiLogger.e("Error in showToolbar of ParentToolbar", e);
        }
    }

    public void showSuggestions() {
        try {
            toolbar.setVisibility(View.GONE);
            suggestionStrip.setVisibility(View.VISIBLE);
            customToolbar.setVisibility(View.GONE);
            menuIconView.setMode(MenuIconView.MODE_MENU);
        } catch (Exception e) {
            LakiLogger.e("Error in showSuggestions of ParentToolbar", e);
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        try {
            com.example.liquidglass.LightSourceController.INSTANCE.register(this);
        } catch (Exception ignored) {}
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        try {
            com.example.liquidglass.LightSourceController.INSTANCE.unregister(this);
        } catch (Exception ignored) {}
    }

    public void showCustomToolbar() {
        try {
            toolbar.setVisibility(View.GONE);
            suggestionStrip.setVisibility(View.GONE);
            customToolbar.setVisibility(View.VISIBLE);
            menuIconView.setMode(MenuIconView.MODE_BACK);
        } catch (Exception e) {
            LakiLogger.e("Error in showCustomToolbar of ParentToolbar", e);
        }
    }

    public void setSuggestions(List<String> suggestions) {
        try {
            suggestionStrip.setSuggestions(suggestions);
        } catch (Exception e) {
            LakiLogger.e("Error in setSuggestions of ParentToolbar", e);
        }
    }

    public void setLoading(boolean loading, String message) {
        try {
            suggestionStrip.setLoading(loading, message);
        } catch (Exception e) {
            LakiLogger.e("Error in setLoading of ParentToolbar", e);
        }
    }

    public void setLoading(boolean loading) {
        setLoading(loading, "Syncing dictionary...");
    }

    public ToolbarCanvasView getToolbar() {
        return toolbar;
    }

    public SuggestionStripView getSuggestionStrip() {
        return suggestionStrip;
    }

    public CustomToolbar getCustomToolbar() {
        return customToolbar;
    }
}


