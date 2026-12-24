package com.laki.keyboard.ai.languages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Hindi phonetic rules for real-time transliteration.
 */
public class HindiRules {
    private final Map<String, String[]> vowelRules = new LinkedHashMap<>();
    private final Map<String, String[]> consonantRules = new LinkedHashMap<>();
    private final Sanscript sanscript = new Sanscript();

    public HindiRules() {

        // ================= CONSONANTS =================

// CH FAMILY (VERY IMPORTANT)
        consonantRules.put("chh", new String[]{"chh", "ch"});
        consonantRules.put("ch", new String[]{"ch", "chh", "c"});
        consonantRules.put("c", new String[]{"c", "ch"});

// JH FAMILY
        consonantRules.put("jh", new String[]{"jh", "j"});
        consonantRules.put("j", new String[]{"j", "jh", "z"});
        consonantRules.put("z", new String[]{"z", "j"});

// T / TH / THH
        consonantRules.put("thh", new String[]{"thh", "th"});
        consonantRules.put("th", new String[]{"th", "t"});
        consonantRules.put("t", new String[]{"t", "th", "T", "Th"});

// D / DH
        consonantRules.put("dh", new String[]{"dh", "d"});
        consonantRules.put("d", new String[]{"d", "dh", "D", "Dh"});

// P / PH / F
        consonantRules.put("p", new String[]{"p", "ph", "f"});
        consonantRules.put("ph", new String[]{"ph", "f"});
        consonantRules.put("f", new String[]{"f", "ph"});

// B / BH
        consonantRules.put("bh", new String[]{"bh", "b"});
        consonantRules.put("b", new String[]{"b", "bh"});

// K / KH / Q
        consonantRules.put("ksh", new String[]{"ksh", "x"});
        consonantRules.put("kh", new String[]{"kh", "k"});
        consonantRules.put("k", new String[]{"k", "kh", "q"});

// G / GH
        consonantRules.put("gh", new String[]{"gh", "g"});
        consonantRules.put("g", new String[]{"g", "gh"});

// S / SH
        consonantRules.put("sh", new String[]{"sh", "s"});
        consonantRules.put("s", new String[]{"s", "sh"});

// V / W
        consonantRules.put("v", new String[]{"v", "w"});
        consonantRules.put("w", new String[]{"v", "w"});

// NASAL
        consonantRules.put("n", new String[]{"n", "m", "M"});
        consonantRules.put("m", new String[]{"m", "n", "M"});

        // A. Vowel Rules
        vowelRules.put("a", new String[]{"a", "aa"});
        vowelRules.put("i", new String[]{"i", "ee", "ii"});
        vowelRules.put("u", new String[]{"u", "oo", "uu"});
        vowelRules.put("e", new String[]{"e", "ai"});
        vowelRules.put("o", new String[]{"o", "au"});

    }

    public Map<String, String[]> getRules() {
        Map<String, String[]> allRules = new LinkedHashMap<>(consonantRules);
        allRules.putAll(vowelRules);
        return allRules;
    }

    public List<String> getPhoneticVariants(String input) {
        return expand(input);
    }

    public String normalize(String input) {
        if (input == null) return "";
        String s = input.toLowerCase().trim();
        // Handle repeated letters (kaaa -> kaa)
        s = s.replaceAll("(.)\\1{2,}", "$1$1");
        return s;
    }

    public List<String> expand(String input) {
        Set<String> variants = new LinkedHashSet<>();
        variants.add(input);

        // STEP 1: Normalize phonetic base
        String base = input.replace("dh", "d").replace("th", "t").replace("kh", "k")
                          .replace("gh", "g").replace("sh", "s").replace("ee", "i")
                          .replace("oo", "u").replace("aa", "a");
        variants.add(base);

        // STEP 2: Apply Phonetic Expansion Rules
        applyRuleSet(input, variants);
        applyRuleSet(base, variants);

        // STEP 3: Advanced Rules - Handle missing vowels (krna -> karna)
        if (input.length() >= 2) {
            for (int i = 0; i < input.length() - 1; i++) {
                if (isConsonant(input.charAt(i)) && isConsonant(input.charAt(i+1))) {
                    variants.add(input.substring(0, i + 1) + "a" + input.substring(i + 1));
                }
            }
        }

        // STEP 4: Swapped letters (small distance typo)
        if (input.length() > 1 && input.length() < 6) {
            char[] chars = input.toCharArray();
            for (int i = 0; i < chars.length - 1; i++) {
                char temp = chars[i]; chars[i] = chars[i+1]; chars[i+1] = temp;
                variants.add(new String(chars));
                chars[i+1] = chars[i]; chars[i] = temp; // Restore
            }
        }

        // Single letter expansion
        if (input.length() == 1) {
            String c = input;
            if (consonantRules.containsKey(c)) {
                for (String v : consonantRules.get(c)) {
                    variants.add(v);
                    variants.add(v + "a");
                }
            }
        }

        return new ArrayList<>(variants);
    }

    private void applyRuleSet(String word, Set<String> variants) {
        for (Map.Entry<String, String[]> entry : consonantRules.entrySet()) {
            if (word.contains(entry.getKey())) {
                for (String v : entry.getValue()) variants.add(word.replace(entry.getKey(), v));
            }
        }
        for (Map.Entry<String, String[]> entry : vowelRules.entrySet()) {
            if (word.contains(entry.getKey())) {
                for (String v : entry.getValue()) variants.add(word.replace(entry.getKey(), v));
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

        // Primary transliteration
        results.add(sanscript.t(normalized, Sanscript.itrans, Sanscript.devanagari));

        // Phonetic variants
        List<String> variants = expand(normalized);
        for (String variant : variants) {
            results.add(sanscript.t(variant, Sanscript.itrans, Sanscript.devanagari));
        }

        return new ArrayList<>(results);
    }
}


