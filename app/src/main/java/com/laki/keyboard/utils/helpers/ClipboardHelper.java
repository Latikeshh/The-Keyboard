package com.laki.keyboard.utils.helpers;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.laki.keyboard.managers.OverallShared;

public class ClipboardHelper {
    private static ClipboardHelper instance;
    private boolean hasCopiedText = false;
    private String copiedText = "";
    private final ClipboardManager clipboardManager;
    private OnClipboardChangeListener listener;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Context context;

    public interface OnClipboardChangeListener {
        void onClipboardChanged(boolean hasText);
    }

    private ClipboardHelper(Context context) {
        this.context = context;
        clipboardManager = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboardManager != null) {
            clipboardManager.addPrimaryClipChangedListener(() -> {
                // When system clipboard changes, clear the "seen" flag for the new text
                saveLastSeenText("");
                checkClipboard(false);
            });
        }
        checkClipboard(false);
    }

    public static ClipboardHelper getInstance(Context context) {
        if (instance == null) {
            instance = new ClipboardHelper(context.getApplicationContext());
        }
        return instance;
    }

    public void setListener(OnClipboardChangeListener listener) {
        this.listener = listener;
        if (listener != null) {
            listener.onClipboardChanged(hasCopiedText);
        }
    }

    public void checkClipboard(boolean isStartingInput) {
        if (clipboardManager == null) return;
        
        try {
            if (clipboardManager.hasPrimaryClip()) {
                ClipData clip = clipboardManager.getPrimaryClip();
                if (clip != null && clip.getItemCount() > 0) {
                    CharSequence text = clip.getItemAt(0).getText();
                    if (text != null && text.length() > 0) {
                        String currentText = text.toString();
                        String lastSeen = getLastSeenText();

                        if (isStartingInput) {
                            if (!currentText.equals(lastSeen)) {
                                hasCopiedText = true;
                                copiedText = currentText;
                                // Mark as seen for subsequent opens
                                saveLastSeenText(currentText);
                            } else {
                                hasCopiedText = false;
                                copiedText = "";
                            }
                        } else {
                            // On real-time change, we show it if it's not the last "processed" text
                            if (!currentText.equals(lastSeen)) {
                                hasCopiedText = true;
                                copiedText = currentText;
                            } else {
                                hasCopiedText = false;
                                copiedText = "";
                            }
                        }
                    } else {
                        hasCopiedText = false;
                        copiedText = "";
                    }
                } else {
                    hasCopiedText = false;
                    copiedText = "";
                }
            } else {
                hasCopiedText = false;
                copiedText = "";
            }
        } catch (Exception e) {
            LakiLogger.e("Error checking clipboard", e);
            hasCopiedText = false;
            copiedText = "";
        }
        
        notifyListener();
    }

    private void notifyListener() {
        if (listener != null) {
            mainHandler.post(() -> {
                if (listener != null) {
                    listener.onClipboardChanged(hasCopiedText);
                }
            });
        }
    }

    private String getLastSeenText() {
        return OverallShared.getInstance(context).getString("last_seen_clip", "");
    }

    private void saveLastSeenText(String text) {
        OverallShared.getInstance(context).putString("last_seen_clip", text);
    }

    public boolean hasCopiedText() {
        return hasCopiedText;
    }

    public String getCopiedText() {
        return copiedText;
    }

    public void markAsConsumed() {
        if (hasCopiedText) {
            saveLastSeenText(copiedText); // Ensure it doesn't show again on next open
            hasCopiedText = false;
            copiedText = "";
            notifyListener();
        }
    }

    public void clearState() {
        hasCopiedText = false;
        copiedText = "";
        saveLastSeenText("");
        notifyListener();
    }
}

