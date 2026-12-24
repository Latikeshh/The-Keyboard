package com.laki.keyboard.ime;

import android.inputmethodservice.InputMethodService;

import com.laki.keyboard.utils.helpers.LakiLogger;

/**
 * A base InputMethodService that ensures LakiLogger is initialized and
 * captures uncaught exceptions for the keyboard process.
 */
public abstract class BaseInputMethodService extends InputMethodService {

    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize logger if not already done
        LakiLogger.init(this);
        
        // Setup uncaught exception handler for the keyboard service
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            LakiLogger.e("FATAL EXCEPTION in InputMethodService: " + getClass().getSimpleName(), throwable);
            // Optionally, we could let the default handler run too, but usually 
            // the system will just restart the service or the app process.
        });
    }

    /*      Helper to log non-fatal errors explicitly from subclasses.
     */
}

