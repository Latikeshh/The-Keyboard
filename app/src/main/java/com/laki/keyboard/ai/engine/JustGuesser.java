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
        // --- 1. AI-Driven Tech & Brand Intelligence ---
        HARDCODED_TYPOS.put("googke", "google");
        HARDCODED_TYPOS.put("googlr", "google");
        HARDCODED_TYPOS.put("goggle", "google");
        HARDCODED_TYPOS.put("facbook", "facebook");
        HARDCODED_TYPOS.put("facebok", "facebook");
        HARDCODED_TYPOS.put("fcebook", "facebook");
        HARDCODED_TYPOS.put("amazn", "amazon");
        HARDCODED_TYPOS.put("amzon", "amazon");
        HARDCODED_TYPOS.put("amzn", "amazon");
        HARDCODED_TYPOS.put("microsft", "microsoft");
        HARDCODED_TYPOS.put("mircosoft", "microsoft");
        HARDCODED_TYPOS.put("msft", "microsoft");
        HARDCODED_TYPOS.put("applr", "apple");
        HARDCODED_TYPOS.put("appl", "apple");
        HARDCODED_TYPOS.put("netflx", "netflix");
        HARDCODED_TYPOS.put("netlix", "netflix");
        HARDCODED_TYPOS.put("twiter", "twitter");
        HARDCODED_TYPOS.put("twittr", "twitter");
        HARDCODED_TYPOS.put("instgram", "instagram");
        HARDCODED_TYPOS.put("insta", "instagram");
        HARDCODED_TYPOS.put("linkedn", "linkedin");
        HARDCODED_TYPOS.put("linkin", "linkedin");
        HARDCODED_TYPOS.put("whatspp", "whatsapp");
        HARDCODED_TYPOS.put("watsapp", "whatsapp");
        HARDCODED_TYPOS.put("youtub", "youtube");
        HARDCODED_TYPOS.put("yotube", "youtube");

        // --- 2. Smart Slang & Abbreviation Mapping (Fast Intelligence) ---
        HARDCODED_TYPOS.put("hallo", "hello");
        HARDCODED_TYPOS.put("mornin", "morning");
        HARDCODED_TYPOS.put("nigt", "night");
        HARDCODED_TYPOS.put("thanks", "thanks");
        HARDCODED_TYPOS.put("thnks", "thanks");
        HARDCODED_TYPOS.put("thx", "thanks");
        HARDCODED_TYPOS.put("plz", "please");
        HARDCODED_TYPOS.put("pls", "please");
        HARDCODED_TYPOS.put("plese", "please");
        HARDCODED_TYPOS.put("tomorow", "tomorrow");
        HARDCODED_TYPOS.put("tommorrow", "tomorrow");
        HARDCODED_TYPOS.put("tmrw", "tomorrow");
        HARDCODED_TYPOS.put("becouse", "because");
        HARDCODED_TYPOS.put("bcause", "because");
        HARDCODED_TYPOS.put("bcz", "because");
        HARDCODED_TYPOS.put("recieve", "receive");
        HARDCODED_TYPOS.put("wierd", "weird");
        HARDCODED_TYPOS.put("definately", "definitely");
        HARDCODED_TYPOS.put("separate", "separate");
        HARDCODED_TYPOS.put("seperate", "separate");
        HARDCODED_TYPOS.put("achieve", "achieve");
        HARDCODED_TYPOS.put("acheive", "achieve");
        HARDCODED_TYPOS.put("calendar", "calendar");
        HARDCODED_TYPOS.put("calender", "calendar");
        HARDCODED_TYPOS.put("brb", "be right back");
        HARDCODED_TYPOS.put("omw", "on my way");
        HARDCODED_TYPOS.put("idk", "I don't know");

        // --- 3. Intelligent Pronouns & Contractions ---
        HARDCODED_TYPOS.put("dont", "don't");
        HARDCODED_TYPOS.put("cant", "can't");
        HARDCODED_TYPOS.put("wont", "won't");
        HARDCODED_TYPOS.put("im", "I'm");
        HARDCODED_TYPOS.put("ive", "I've");
        HARDCODED_TYPOS.put("id", "I'd");
        HARDCODED_TYPOS.put("youre", "you're");
        HARDCODED_TYPOS.put("theyre", "they're");
        HARDCODED_TYPOS.put("isnt", "isn't");
        HARDCODED_TYPOS.put("arent", "aren't");
        HARDCODED_TYPOS.put("wasnt", "wasn't");
        HARDCODED_TYPOS.put("werent", "weren't");

        // --- 4. Professional & Business Intelligence ---
        HARDCODED_TYPOS.put("schedul", "schedule");
        HARDCODED_TYPOS.put("meeting", "meeting");
        HARDCODED_TYPOS.put("meting", "meeting");
        HARDCODED_TYPOS.put("busines", "business");
        HARDCODED_TYPOS.put("buisness", "business");
        HARDCODED_TYPOS.put("colleague", "colleague");
        HARDCODED_TYPOS.put("colleage", "colleague");
        HARDCODED_TYPOS.put("professional", "professional");
        HARDCODED_TYPOS.put("profesional", "professional");
        HARDCODED_TYPOS.put("asap", "as soon as possible");
        HARDCODED_TYPOS.put("fyi", "for your information");
        
        // --- 5. Domain & Context Intelligence ---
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


