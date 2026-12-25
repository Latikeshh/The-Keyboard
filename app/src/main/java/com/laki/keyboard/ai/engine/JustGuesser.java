package com.laki.keyboard.ai.engine;

import android.view.inputmethod.EditorInfo;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Smart guesser for specific input types like emails, names, etc.
 * Handles common typos in domains and provides context-aware suggestions.
 * Includes a large mapping of hardcoded common typos for instant "intelligent" correction.
 */
public class JustGuesser {

    private static final List<String> EMAIL_DOMAINS = Arrays.asList(
            "gmail.com", "yahoo.com", "outlook.com", "hotmail.com", "icloud.com", "aol.com", "mail.com", "protonmail.com", "zoho.com", "yandex.com"
    );

    private static final List<String> COMMON_COMPANY_DOMAINS = Arrays.asList(
            "google.com", "facebook.com", "microsoft.com", "apple.com", "amazon.com", "netflix.com", "twitter.com", "linkedin.com", "instagram.com", "whatsapp.com"
    );

    private static final Map<String, String> HARDCODED_TYPOS = new HashMap<>();

    static {
      //  Domain & Context Intelligence ---
        HARDCODED_TYPOS.put("gmail", "gmail.com");
        HARDCODED_TYPOS.put("gmai", "gmail.com");
        HARDCODED_TYPOS.put("yaho", "yahoo.com");
        HARDCODED_TYPOS.put("outlok", "outlook.com");
        HARDCODED_TYPOS.put("hotmal", "hotmail.com");
    }

    /**
     * Guesses intended word based on input type and current typed text.
     */
    public List<String> guess(String currentWord, int inputType) {
        List<String> guesses = new ArrayList<>();
        if (currentWord == null || currentWord.isEmpty()) return guesses;

        String lowerWord = currentWord.toLowerCase();

        // 1. Check for hardcoded "intelligent" corrections first (instant match)
        for (Map.Entry<String, String> entry : HARDCODED_TYPOS.entrySet()) {
            if (lowerWord.equals(entry.getKey())) {
                guesses.add(entry.getValue());
            }
        }

        // 2. Field-specific logic
        if (isEmailType(inputType)) {
            guesses.addAll(guessEmail(currentWord));
        } else if (isNameType(inputType)) {
            guesses.addAll(guessName(currentWord));
        }

        return guesses;
    }

    private boolean isEmailType(int inputType) {
        int variation = inputType & EditorInfo.TYPE_MASK_VARIATION;
        return (inputType & EditorInfo.TYPE_MASK_CLASS) == EditorInfo.TYPE_CLASS_TEXT 
                && (variation == EditorInfo.TYPE_TEXT_VARIATION_EMAIL_ADDRESS 
                    || variation == EditorInfo.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS);
    }

    private boolean isNameType(int inputType) {
        int variation = inputType & EditorInfo.TYPE_MASK_VARIATION;
        return (inputType & EditorInfo.TYPE_MASK_CLASS) == EditorInfo.TYPE_CLASS_TEXT 
                && (variation == EditorInfo.TYPE_TEXT_VARIATION_PERSON_NAME);
    }

    private List<String> guessEmail(String word) {
        List<String> results = new ArrayList<>();
        
        // 1. Handle misclicks near '@' and '.'
        String fixed = word.replace(',', '.').replace(';', '.').replace(':', '.');
        
        // Fix common TLD typos
        if (fixed.endsWith(".con")) fixed = fixed.substring(0, fixed.length() - 3) + "com";
        if (fixed.endsWith(".co")) {
             if (!fixed.endsWith(".com")) results.add(fixed + "m");
        }
        if (fixed.endsWith(".ney")) fixed = fixed.substring(0, fixed.length() - 3) + "net";
        if (fixed.endsWith(".orgi")) fixed = fixed.substring(0, fixed.length() - 4) + "org";

        if (!fixed.equals(word)) {
            results.add(fixed);
        }

        // 2. Suggest domains if '@' is present
        if (word.contains("@")) {
            int atIndex = word.indexOf("@");
            String prefix = word.substring(0, atIndex + 1);
            String domainPart = word.substring(atIndex + 1).toLowerCase();

            if (domainPart.isEmpty()) {
                for (String domain : EMAIL_DOMAINS) {
                    results.add(prefix + domain);
                }
            } else {
                for (String domain : EMAIL_DOMAINS) {
                    if (domain.startsWith(domainPart)) {
                        results.add(prefix + domain);
                    } else if (levenshteinDistance(domainPart, domain) <= 2) {
                        results.add(prefix + domain);
                    }
                }
                for (String domain : COMMON_COMPANY_DOMAINS) {
                     if (domain.startsWith(domainPart)) {
                        results.add(prefix + domain);
                    }
                }
            }
        } else {
            for (String domain : EMAIL_DOMAINS) {
                if (word.endsWith(domain) && !word.contains("@")) {
                    results.add(word.replace(domain, "@" + domain));
                }
            }
        }

        return results;
    }

    private List<String> guessName(String word) {
        List<String> results = new ArrayList<>();
        if (word.length() > 0 && Character.isLowerCase(word.charAt(0))) {
            results.add(Character.toUpperCase(word.charAt(0)) + word.substring(1));
        }
        return results;
    }

    private int levenshteinDistance(String s1, String s2) {
        int[] costs = new int[s2.length() + 1];
        for (int i = 0; i <= s1.length(); i++) {
            int lastValue = i;
            for (int j = 0; j <= s2.length(); j++) {
                if (i == 0) costs[j] = j;
                else {
                    if (j > 0) {
                        int newValue = costs[j - 1];
                        if (s1.charAt(i - 1) != s2.charAt(j - 1))
                            newValue = Math.min(Math.min(newValue, lastValue), costs[j]) + 1;
                        costs[j - 1] = lastValue;
                        lastValue = newValue;
                    }
                }
            }
            if (i > 0) costs[s2.length()] = lastValue;
        }
        return costs[s2.length()];
    }
}


