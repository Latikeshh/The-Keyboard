package com.laki.keyboard.ai.spellcheck;

import android.content.Context;
import com.laki.keyboard.ai.spellcheck.apis.Bigram;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class SymSpellSetupK {
    private Map<Bigram, Long> bigrams = new HashMap<>();
    private Map<String, Long> unigrams = new HashMap<>();
    
    public SymSpellSetupK(Context context) {
        loadAllWordFiles(context);
    }

    /**
     * Automatically scans the assets folder and loads all files matching the pattern "words*.txt"
     * (e.g., words.txt, words1.txt, words2.txt, etc.)
     */
    private void loadAllWordFiles(Context context) {
        try {
            String[] files = context.getAssets().list("");
            if (files != null) {
                for (String file : files) {
                    if (file.startsWith("words") && file.endsWith(".txt")) {
                        loadUnigrams(context, file);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadBigrams(Context context, String filename) {
        try (InputStream inputStream = context.getAssets().open(filename);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            bigrams = reader.lines()
                    .map(line -> line.split(","))
                    .filter(tokens -> tokens.length >= 2)
                    .collect(Collectors.toMap(
                            tokens -> new Bigram(tokens[0], tokens[0]),
                            tokens -> {
                                try {
                                    return Long.parseLong(tokens[1]);
                                } catch (Exception e) {
                                    return 0L;
                                }
                            },
                            (existing, replacement) -> existing
                    ));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadUnigrams(Context context, String filename) {
        try (InputStream inputStream = context.getAssets().open(filename);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            Map<String, Long> fileUnigrams = reader.lines()
                    .map(line -> line.split(","))
                    .filter(tokens -> tokens.length >= 2)
                    .collect(Collectors.toMap(
                            tokens -> tokens[0].toLowerCase(Locale.ROOT).trim(),
                            tokens -> {
                                try {
                                    return Long.parseLong(tokens[1]);
                                } catch (Exception e) {
                                    return 0L;
                                }
                            },
                            (existing, replacement) -> existing
                    ));
            unigrams.putAll(fileUnigrams);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Map<Bigram, Long> getBigrams() {
        return bigrams;
    }

    public Map<String, Long> getUnigrams() {
        return unigrams;
    }
}


