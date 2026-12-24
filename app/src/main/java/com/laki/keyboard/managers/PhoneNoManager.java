package com.laki.keyboard.managers;

import android.content.Context;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.InputConnection;

import com.laki.keyboard.utils.database.PhoneNoDatabaseHelper;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PhoneNoManager {
    // Basic regex for phone numbers (adjust as needed for specific regions)
    private static final String PHONE_REGEX = "(\\+?\\d{1,4}[\\s-]?)?(\\d{10}|\\d{3}[\\s-]?\\d{3}[\\s-]?\\d{4})";
    private static final Pattern PHONE_PATTERN = Pattern.compile(PHONE_REGEX);
    
    private final PhoneNoDatabaseHelper dbHelper;
    private static PhoneNoManager instance;

    private PhoneNoManager(Context context) {
        this.dbHelper = PhoneNoDatabaseHelper.getInstance(context);
    }

    public static synchronized PhoneNoManager getInstance(Context context) {
        if (instance == null) {
            instance = new PhoneNoManager(context);
        }
        return instance;
    }

    public void learnPhoneFromInput(InputConnection ic) {
        if (ic == null) return;

        ExtractedText extractedText = ic.getExtractedText(new android.view.inputmethod.ExtractedTextRequest(), 0);
        String text = null;
        if (extractedText != null && extractedText.text != null) {
            text = extractedText.text.toString();
        } else {
            CharSequence before = ic.getTextBeforeCursor(1024, 0);
            CharSequence after = ic.getTextAfterCursor(1024, 0);
            text = (before != null ? before.toString() : "") + (after != null ? after.toString() : "");
        }

        if (text != null && !text.isEmpty()) {
            Matcher matcher = PHONE_PATTERN.matcher(text);
            while (matcher.find()) {
                String phone = matcher.group();
                // Filter out short numbers that might just be random digits
                if (phone.replaceAll("[\\s-]", "").length() >= 7) {
                    dbHelper.insertPhone(phone.trim());
                }
            }
        }
    }

    public List<String> getSuggestions(String prefix) {
        if (prefix == null || prefix.isEmpty()) {
             // If prefix is empty and we are in a phone field, maybe suggest most frequent
             return dbHelper.getMostFrequentPhones(5);
        }

        // Standard prefix search
        return dbHelper.getPhonesByPrefix(prefix);
    }

    public void onInputCompleted(InputConnection ic, EditorInfo attribute) {
        // We can check if it's a phone field to be more aggressive, 
        // but the user wants to save from any field.
        learnPhoneFromInput(ic);
    }
}



