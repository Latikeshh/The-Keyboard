package com.laki.keyboard.ai.loaders;

import com.laki.keyboard.utils.helpers.LakiLogger;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Automatically discovers and loads generated CommunityDictionary classes using reflection.
 * This ensures the AI Engine can scale as more dictionary files are added.
 */
public class CommunityDictionaryLoader {

    public static List<DictionarySource> loadAll() {
        List<DictionarySource> sources = new ArrayList<>();
        int index = 1;
        
        while (true) {
            try {
                String className = "com.laki.keyboard.ai.dictionaries.CommunityDictionary" + index;
                Class<?> clazz = Class.forName(className);

                Field wordsField = clazz.getField("WORDS");
                Field freqField = clazz.getField("FREQUENCY");

                String[] words = (String[]) wordsField.get(null);
                int[] freqs = (int[]) freqField.get(null);
                
                sources.add(new CommunityDictionarySource("Community_" + index, words, freqs));
                LakiLogger.d("Loaded community dictionary: " + className);
                index++;
            } catch (ClassNotFoundException e) {
                // End of generated classes
                break;
            } catch (Exception e) {
                LakiLogger.e("Error loading community dictionary at index " + index, e);
                break;
            }
        }
        
        return sources;
    }
}


