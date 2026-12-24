package com.laki.keyboard.ai;

import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.ContactsContract;

import com.laki.keyboard.core.SymSpellSingleton;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.helpers.LakiLogger;

/**
 * Manages automatic syncing of contacts.
 * Registers a ContentObserver to detect contact changes and refreshes the AI dictionary.
 */
public class ContactSyncManager {
    private static ContactSyncManager instance;
    private final Context context;
    private ContentObserver contactObserver;
    private boolean isRegistered = false;

    private ContactSyncManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public static synchronized ContactSyncManager getInstance(Context context) {
        if (instance == null) {
            instance = new ContactSyncManager(context);
        }
        return instance;
    }

    public void startAutoSync() {
        if (isRegistered) return;
        
        if (Method.isContactPermissionGranted(context)) {
            LakiLogger.i("ContactSyncManager: Starting auto-sync observer.");
            registerObserver();
        } else {
            LakiLogger.w("ContactSyncManager: Cannot start auto-sync, permission not granted.");
        }
    }

    public void stopAutoSync() {
        if (!isRegistered) return;
        
        if (contactObserver != null) {
            context.getContentResolver().unregisterContentObserver(contactObserver);
            isRegistered = false;
            LakiLogger.i("ContactSyncManager: Auto-sync observer stopped.");
        }
    }

    private void registerObserver() {
        contactObserver = new ContentObserver(new Handler(Looper.getMainLooper())) {
            @Override
            public void onChange(boolean selfChange, Uri uri) {
                super.onChange(selfChange, uri);
                LakiLogger.i("ContactSyncManager: Contacts changed, re-initializing AI...");
                SymSpellSingleton.forceInit(context);
            }
        };

        try {
            context.getContentResolver().registerContentObserver(
                    ContactsContract.Contacts.CONTENT_URI,
                    true,
                    contactObserver
            );
            isRegistered = true;
        } catch (Exception e) {
            LakiLogger.e("ContactSyncManager: Failed to register observer", e);
        }
    }
    
    public void syncNow() {
        if (Method.isContactPermissionGranted(context)) {
            SymSpellSingleton.forceInit(context);
        }
    }
}



