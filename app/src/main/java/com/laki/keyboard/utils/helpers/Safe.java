package com.laki.keyboard.utils.helpers;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A "Safe Mechanism" to prevent NullPointerExceptions and handle errors gracefully.
 * Provides functional helpers to check for nulls and execute code in an error-proof way.
 */
public class Safe {

    /**
     * Returns the provided value, or the defaultValue if the value is null.
     */
    public static <T> T value(T value, T defaultValue) {
        return value != null ? value : defaultValue;
    }

    /**
     * Executes an action only if the target object is NOT null.
     * Prevents NullPointerExceptions when calling methods on an object.
     */
    public static <T> void use(T target, Consumer<T> action) {
        if (target != null) {
            try {
                action.accept(target);
            } catch (Exception e) {
                LakiLogger.e("Error during Safe.use action", e);
            }
        }
    }

    /**
     * Safely transforms a value using a mapper function if the value is not null.
     * If the value is null or an error occurs, returns the defaultValue.
     */
    public static <T, R> R call(T target, Function<T, R> mapper, R defaultValue) {
        if (target != null) {
            try {
                R result = mapper.apply(target);
                return result != null ? result : defaultValue;
            } catch (Exception e) {
                LakiLogger.e("Error during Safe.call mapping", e);
                return defaultValue;
            }
        }
        return defaultValue;
    }

    /**
     * Runs a supplier task and returns its result. 
     * If the task throws an exception or returns null, it returns the defaultValue.
     */
    public static <R> R run(Supplier<R> task, R defaultValue) {
        try {
            R result = task.get();
            return result != null ? result : defaultValue;
        } catch (Exception e) {
            LakiLogger.e("Error during Safe.run execution", e);
            return defaultValue;
        }
    }

    /**
     * Utility for Strings to ensure they are never null.
     */
    public static String str(String s) {
        return s == null ? "" : s;
    }
}

