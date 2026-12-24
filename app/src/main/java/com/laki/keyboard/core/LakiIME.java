package com.laki.keyboard.core;

import android.view.View;

import com.laki.keyboard.ime.BaseKeyboardService;
import com.laki.keyboard.ui.views.RootLayoutKeyboard;
import com.laki.keyboard.utils.ui.icon.IconType;

/**
 * Main Input Method Service for Laki Keyboard.
 * Extends BaseKeyboardService to keep the file size manageable.
 * Core logic is inherited from BaseKeyboardService.
 */
public class LakiIME extends BaseKeyboardService {

    @Override
    public View onCreateInputView() {
        rootLayout = new RootLayoutKeyboard(this);
        rootLayout.getKeyboardView().setOnKeyEventListener(this);
        rootLayout.getNumberKeyboardView().setOnNumberEventListener(this);
        rootLayout.getTextEditCanvas().setOnTextEditEventListener(this);
        rootLayout.getEmojiView().setOnEmojiEventListener(this);
        rootLayout.getClipboardView().setOnClipboardEventListener(this);
        rootLayout.getTopToolbar().getCustomToolbar().setOnCustomToolbarEventListener(this);
        rootLayout.setOnParentToolbarEventListener(this);

        clipboardHelper.setListener(hasText -> {
            if (rootLayout != null) {
                rootLayout.getTopToolbar().setPasteButtonVisible(hasText);
            }
        });

        clipboardManager.addPrimaryClipChangedListener(() -> {
            if (clipboardManager.hasPrimaryClip()) {
                android.content.ClipData clipData = clipboardManager.getPrimaryClip();
                if (clipData != null && clipData.getItemCount() > 0) {
                    CharSequence text = clipData.getItemAt(0).getText();
                    if (text != null && text.length() > 0) {
                        rootLayout.getClipboardView().addItem(text.toString());
                    }
                }
            }
        });

        return rootLayout;
    }

    @Override
    public void onIconDroppedOut(IconType icon, float x, float y) {

    }
}

