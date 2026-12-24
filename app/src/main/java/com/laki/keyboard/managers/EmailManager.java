package com.laki.keyboard.managers;

import android.content.Context;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.InputConnection;

import com.laki.keyboard.utils.database.EmailDatabaseHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EmailManager {
    private static final String EMAIL_REGEX = "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-z]{2,}";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);
    
    private static final List<String> COMMON_DOMAINS = Arrays.asList(
            "gmail.com", "yahoo.com", "outlook.com", "hotmail.com", "icloud.com"
    );

    private final EmailDatabaseHelper dbHelper;
    private static EmailManager instance;

    private EmailManager(Context context) {
        this.dbHelper = EmailDatabaseHelper.getInstance(context);
    }

    public static synchronized EmailManager getInstance(Context context) {
        if (instance == null) {
            instance = new EmailManager(context);
        }
        return instance;
    }

    public boolean isValidEmail(String email) {
        if (email == null) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public void learnEmailFromInput(InputConnection ic) {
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
            Matcher matcher = EMAIL_PATTERN.matcher(text);
            while (matcher.find()) {
                String email = matcher.group();
                dbHelper.insertEmail(email);
            }
        }
    }

    /**
     * Enhanced suggestions with Quick-Fill logic.
     */
    public List<String> getSuggestions(String prefix) {
        if (prefix == null || prefix.isEmpty()) return new ArrayList<>();

        List<String> suggestions = new ArrayList<>();

        // Quick-Fill Logic: If prefix is just "@", suggest common domains and frequent emails
        if (prefix.equals("@")) {
            // Suggest most frequent full emails first
            suggestions.addAll(dbHelper.getMostFrequentEmails(3));
            // Then suggest common domains
            for (String domain : COMMON_DOMAINS) {
                if (suggestions.size() < 5) suggestions.add("@" + domain);
            }
            return suggestions;
        }

        // If prefix ends with "@", suggest domains for that specific email
        if (prefix.endsWith("@")) {
            for (String domain : COMMON_DOMAINS) {
                suggestions.add(prefix + domain);
            }
            return suggestions;
        }

        // Standard prefix search
        return dbHelper.getEmailsByPrefix(prefix);
    }

    public void onInputCompleted(InputConnection ic, EditorInfo attribute) {
        learnEmailFromInput(ic);
    }
}



