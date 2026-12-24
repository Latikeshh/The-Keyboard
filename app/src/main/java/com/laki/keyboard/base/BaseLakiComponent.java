package com.laki.keyboard.base;

import static com.laki.keyboard.utils.helpers.LakiLogger.e;
import static com.laki.keyboard.utils.helpers.LakiLogger.i;

/**
 * A flexible super-class for any non-activity Java file in the Laki Keyboard project.
 * It provides easy methods to log errors and handle nulls/errors safely.
 */
public abstract class BaseLakiComponent {

    /**
     * Functional interface that allows running code that throws checked exceptions.
     */
    @FunctionalInterface
    protected interface ThrowingRunnable {
        void run() throws Exception;
    }

    /**
     * Records an error with class-specific context. 
     */
    public void recordError(String actionDescription, Throwable t) {
        String className = getClass().getSimpleName();
        String message = "[" + className + "] Error during: " + actionDescription;
        e(message, t);
    }

    /**
     * A helper to run code safely. 
     */
    protected void runSafely(String actionDescription, ThrowingRunnable task) {
        try {
            task.run();
        } catch (Exception e) {
            recordError(actionDescription, e);
        }
    }

    /**
     * Records an info message.
     */
    protected void recordInfo(String message) {
        i("[" + getClass().getSimpleName() + "] " + message);
    }

}

