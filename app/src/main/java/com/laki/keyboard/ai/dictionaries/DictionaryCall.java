package com.laki.keyboard.ai.dictionaries;

import android.content.Context;
import com.laki.keyboard.ai.loaders.SQLiteDictionaryHelper;

import java.util.HashMap;
import java.util.Map;

public class DictionaryCall {

    public static Map<String, Integer> getDictionaryByLetter(Context context, char letter) {
        if (context != null) {
            Map<String, Integer> sqliteDict = SQLiteDictionaryHelper.getInstance(context).getWordsByLetter(letter);
            if (sqliteDict != null) {
                return sqliteDict;
            }
        }
        return new HashMap<>();
    }

    public static Map<String, Integer> getDictionaryByLetter(char letter) {
        // Disabled legacy hardcoded Java English/Hinglish/PersonName dictionaries.
        // Use getDictionaryByLetter(Context context, char letter) to query SQLite/GitHub dictionary.
        return new HashMap<>();
    }
}


