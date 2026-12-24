package com.laki.keyboard.core;

import android.content.Context;

import com.laki.keyboard.ai.engine.AIEngine;
import com.laki.keyboard.ai.loaders.CommunityDictionaryLoader;
import com.laki.keyboard.ai.loaders.ContactDictionaryLoader;
import com.laki.keyboard.ai.loaders.DictionarySource;
import com.laki.keyboard.ai.spellcheck.SymSpell;
import com.laki.keyboard.ai.spellcheck.SymSpellSetupK;
import com.laki.keyboard.base.BaseLakiComponent;
import com.laki.keyboard.managers.UserDictionaryDatabase;
import com.laki.keyboard.utils.helpers.LakiLogger;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A legacy-compatible loader that initializes the new AIEngine.
 */
public class SymSpellSingleton extends BaseLakiComponent {
    private static boolean isInitialized = false;
    private static final Set<String> systemWords = new HashSet<>();
    private static final SymSpellSingleton logger = new SymSpellSingleton();

    public static void init(Context context) {
        if (isInitialized) return;
        performInitialization(context);
    }

    /**
     * Re-initializes the AI engine. Use this when permissions (like Contacts) are granted
     * to ensure the dictionary is updated immediately.
     */
    public static void forceInit(Context context) {
        performInitialization(context);
    }

    private static void performInitialization(Context context) {
        LakiLogger.i("SymSpellSingleton: Initializing AI Engine...");
        try {
            UserDictionaryDatabase db = UserDictionaryDatabase.getInstance(context);
            SymSpellSetupK setup = new SymSpellSetupK(context);
            
            // Clear system words to avoid duplicates on re-init
            systemWords.clear();

            // 1. Load system unigrams (words.txt, words1.txt, etc.)
            Map<String, Long> allUnigrams = setup.getUnigrams();
            systemWords.addAll(allUnigrams.keySet());

            // 2. Load Community Dictionaries
            List<DictionarySource> communitySources = CommunityDictionaryLoader.loadAll();
            for (DictionarySource source : communitySources) {
                Map<String, Long> communityUnigrams = source.getUnigrams();
                for (Map.Entry<String, Long> entry : communityUnigrams.entrySet()) {
                    systemWords.add(entry.getKey());
                    allUnigrams.put(entry.getKey(), allUnigrams.getOrDefault(entry.getKey(), 0L) + entry.getValue());
                }
            }

            // 3. Load Contact Names (If permission granted)
            Set<String> contactNames = ContactDictionaryLoader.loadContactNames(context);
            for (String name : contactNames) {
                systemWords.add(name);
                // Contacts get a significant frequency boost
                allUnigrams.put(name, allUnigrams.getOrDefault(name, 0L) + 1000L);
            }
            
            // Register all system/contact words with AIEngine to prevent redundant learning
            AIEngine.getInstance().setSystemWords(systemWords);

            // 4. Intelligence Cleanup: Remove words from SQLite that already exist in system dictionaries
            Map<String, Long> learnedWords = db.getLearnedWords();
            Set<String> wordsToRemove = new HashSet<>();
            for (String word : learnedWords.keySet()) {
                if (systemWords.contains(word)) {
                    wordsToRemove.add(word);
                }
            }
            
            if (!wordsToRemove.isEmpty()) {
                db.removeLearnedWords(wordsToRemove);
                LakiLogger.i("AI Cleaned " + wordsToRemove.size() + " redundant words from user database.");
                // Refresh learned words after removal
                learnedWords = db.getLearnedWords();
            }

            // 5. Merge remaining User-Learned words into the master lexicon
            for (Map.Entry<String, Long> entry : learnedWords.entrySet()) {
                allUnigrams.put(entry.getKey(), allUnigrams.getOrDefault(entry.getKey(), 0L) + entry.getValue());
            }

            // Centralized Initialization
            AIEngine.getInstance().init(context, allUnigrams);
            
            isInitialized = true;
            LakiLogger.i("AI Engine backend ready with " + allUnigrams.size() + " unigrams.");
        } catch (Exception e) {
            logger.recordError("SymSpell Initialization", e);
        }
    }

    /**
     * @deprecated Use AIEngine.getInstance().learnWord(word)
     */
    @Deprecated
    public static void learnWord(String word) {
        AIEngine.getInstance().learnWord(word);
    }

    /**
     * @deprecated Use AIEngine.getInstance().learnCorrection(typo, correction)
     */
    @Deprecated
    public static void learnCorrection(String typo, String correction) {
        AIEngine.getInstance().learnCorrection(typo, correction);
    }

    public static boolean isReady() {
        return AIEngine.getInstance().isReady();
    }
    
    /**
     * @deprecated Access symspell via AIEngine.getInstance().getSymSpell()
     */
    @Deprecated
    public static SymSpell get() {
        return AIEngine.getInstance().getSymSpell();
    }
}

