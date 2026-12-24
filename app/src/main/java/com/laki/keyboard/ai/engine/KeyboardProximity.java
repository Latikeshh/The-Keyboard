package com.laki.keyboard.ai.engine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Provides physical keyboard proximity mapping for QWERTY layout
 * and advanced variant generation to help correct "fat-finger" errors.
 */
public class KeyboardProximity {
    private static final Map<Character, String> NEIGHBORS = new HashMap<>();

    static {
        // QWERTY Proximity Map (Commonly hit neighbors)
        NEIGHBORS.put('q', "wa");
        NEIGHBORS.put('w', "qeas");
        NEIGHBORS.put('e', "wrsd");
        NEIGHBORS.put('r', "etdf");
        NEIGHBORS.put('t', "ryfg");
        NEIGHBORS.put('y', "tugh");
        NEIGHBORS.put('u', "yijh");
        NEIGHBORS.put('i', "uokh");
        NEIGHBORS.put('o', "iplj");
        NEIGHBORS.put('p', "okl");
        NEIGHBORS.put('a', "qwsz");
        NEIGHBORS.put('s', "awedxz");
        NEIGHBORS.put('d', "serfcx");
        NEIGHBORS.put('f', "drtgvc");
        NEIGHBORS.put('g', "ftyhbv");
        NEIGHBORS.put('h', "gyujnb");
        NEIGHBORS.put('j', "hukimn");
        NEIGHBORS.put('k', "jilom");
        NEIGHBORS.put('l', "kopm");
        NEIGHBORS.put('z', "asx");
        NEIGHBORS.put('x', "zsdc");
        NEIGHBORS.put('c', "xdfv");
        NEIGHBORS.put('v', "cfgb");
        NEIGHBORS.put('b', "vghn");
        NEIGHBORS.put('n', "bhjm");
        NEIGHBORS.put('m', "njkl");
    }

    /**
     * Returns the physical neighbor keys for a given character on a QWERTY keyboard.
     */
    public static String getNeighbors(char c) {
        return NEIGHBORS.get(Character.toLowerCase(c));
    }

    /**
     * Generates likely variants of a word to handle various typing errors.
     * This is no longer limited to single-character swaps and works for any word length.
     */
    public static List<String> getProximityVariants(String word) {
        Set<String> variants = new LinkedHashSet<>();
        if (word == null || word.isEmpty()) return new ArrayList<>(variants);

        String lowerWord = word.toLowerCase();
        char[] chars = lowerWord.toCharArray();
        int len = chars.length;

        // 1. ADVANCED PROXIMITY SUBSTITUTION (Fat-finger wrong key)
        for (int i = 0; i < len; i++) {
            char original = chars[i];
            String neighbors = NEIGHBORS.get(original);
            if (neighbors != null) {
                for (char n : neighbors.toCharArray()) {
                    chars[i] = n;
                    variants.add(new String(chars));
                }
            }
            chars[i] = original; // Restore for next iteration
        }

        // 2. ADJACENT TRANSPOSITION (Swap error: "the" -> "teh")
        for (int i = 0; i < len - 1; i++) {
            char[] swapChars = lowerWord.toCharArray();
            char temp = swapChars[i];
            swapChars[i] = swapChars[i + 1];
            swapChars[i + 1] = temp;
            variants.add(new String(swapChars));
        }

        // 3. EXTRA CHARACTER DELETION (Fat-finger hit two keys: "hellpo" -> "hello")
        if (len > 3) {
            for (int i = 0; i < len; i++) {
                StringBuilder sb = new StringBuilder(lowerWord);
                sb.deleteCharAt(i);
                variants.add(sb.toString());
            }
        }

        // 4. DOUBLE-TAP / OMISSION (Missed a repeated key: "helo" -> "hello")
        for (int i = 0; i < len; i++) {
            StringBuilder sb = new StringBuilder(lowerWord);
            sb.insert(i, chars[i]);
            variants.add(sb.toString());
        }

        return new ArrayList<>(variants);
    }
}


