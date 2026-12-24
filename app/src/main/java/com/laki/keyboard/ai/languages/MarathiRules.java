package com.laki.keyboard.ai.languages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MarathiRules {
    private final Map<String, String[]> vowels = new LinkedHashMap<>();
    private final Map<String, String[]> consonants = new LinkedHashMap<>();
    private final Sanscript sanscript = new Sanscript();

    public MarathiRules() {
        // Vowel Rules
        vowels.put("a", new String[]{"a", "aa"});
        vowels.put("i", new String[]{"i", "ee", "ii"});
        vowels.put("u", new String[]{"u", "oo", "uu"});
        vowels.put("e", new String[]{"e", "ai"});
        vowels.put("o", new String[]{"o", "au"});

        // CH FAMILY
        consonants.put("chh", new String[]{"chh", "ch"});
        consonants.put("ch", new String[]{"ch", "chh", "c"});
        consonants.put("c", new String[]{"c", "ch"});

// JH
        consonants.put("jh", new String[]{"jh", "j"});
        consonants.put("j", new String[]{"j", "jh"});

// TH / DH
        consonants.put("th", new String[]{"th", "t"});
        consonants.put("dh", new String[]{"dh", "d"});
        consonants.put("t", new String[]{"t", "th", "T", "Th"});
        consonants.put("d", new String[]{"d", "dh", "D", "Dh"});

// PH / F
        consonants.put("ph", new String[]{"ph", "f"});
        consonants.put("f", new String[]{"f", "ph"});

// BH
        consonants.put("bh", new String[]{"bh", "b"});

// KH / GH
        consonants.put("kh", new String[]{"kh", "k"});
        consonants.put("k", new String[]{"k", "kh"});
        consonants.put("gh", new String[]{"gh", "g"});
        consonants.put("g", new String[]{"g", "gh"});
// SH / S
        consonants.put("sh", new String[]{"sh", "s"});
        consonants.put("s", new String[]{"s", "sh"});

// Marathi special
        consonants.put("l", new String[]{"l", "L"});
        consonants.put("n", new String[]{"n", "N", "m", "M"});
        consonants.put("r", new String[]{"r", "R"});

// DNY
        consonants.put("dny", new String[]{"dny", "gy", "jn"});
        consonants.put("gy", new String[]{"gy", "dny", "jn"});
        consonants.put("jn", new String[]{"jn", "gy", "dny"});

        // Consonant Rules (Marathi Specific)
        consonants.put("ksh", new String[]{"ksh", "x"});
       }

    public Map<String, String[]> getRules() {
        Map<String, String[]> allRules = new LinkedHashMap<>(consonants);
        allRules.putAll(vowels);
        return allRules;
    }

    public List<String> getPhoneticVariants(String input) {
        return expand(input);
    }

    public String normalize(String input) {
        if (input == null) return "";
        String res = input.toLowerCase().trim();
        res = res.replaceAll("(.)\\1{2,}", "$1$1");
        return res;
    }

    public List<String> expand(String input) {
        Set<String> variants = new LinkedHashSet<>();
        variants.add(input);

        // Step 1: Base Phonetic Form
        String base = input.replace("dh", "d").replace("th", "t").replace("kh", "k")
                          .replace("gh", "g").replace("sh", "s").replace("ee", "i")
                          .replace("oo", "u").replace("aa", "a");
        variants.add(base);

        // Step 2: Phonetic Expansion
        applyRules(input, variants);
        applyRules(base, variants);

        // Step 3: Advanced Rules - Handle missing vowels (krna -> karna)
        if (input.length() > 2) {
            for (int i = 0; i < input.length() - 1; i++) {
                if (isConsonant(input.charAt(i)) && isConsonant(input.charAt(i + 1))) {
                    variants.add(input.substring(0, i + 1) + "a" + input.substring(i + 1));
                }
            }
        }

        // Handle small inputs
        if (input.length() == 1) {
            if (consonants.containsKey(input)) {
                for (String v : consonants.get(input)) {
                    variants.add(v);
                    variants.add(v + "a");
                }
            }
        }

        return new ArrayList<>(variants);
    }

    private void applyRules(String word, Set<String> variants) {
        for (Map.Entry<String, String[]> entry : consonants.entrySet()) {
            if (word.contains(entry.getKey())) {
                for (String v : entry.getValue()) {
                    variants.add(word.replace(entry.getKey(), v));
                }
            }
        }
        for (Map.Entry<String, String[]> entry : vowels.entrySet()) {
            if (word.contains(entry.getKey())) {
                for (String v : entry.getValue()) {
                    variants.add(word.replace(entry.getKey(), v));
                }
            }
        }
    }

    private boolean isConsonant(char c) {
        return "bcdfghjklmnpqrstvwxyz".indexOf(c) != -1;
    }

    public List<String> getSuggestions(String input) {
        if (input == null || input.isEmpty()) return Collections.emptyList();

        Set<String> results = new LinkedHashSet<>();
        String normalized = normalize(input);

        // Use Sanscript for primary transliteration
        String devanagari = sanscript.t(normalized, Sanscript.itrans, Sanscript.devanagari);
        results.add(devanagari);

        // Also try common phonetic variants
        List<String> variants = expand(normalized);
        for (String variant : variants) {
            results.add(sanscript.t(variant, Sanscript.itrans, Sanscript.devanagari));
        }

        return new ArrayList<>(results);
    }
}


