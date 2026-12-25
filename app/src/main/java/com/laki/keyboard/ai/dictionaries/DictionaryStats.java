package com.laki.keyboard.ai.dictionaries;

import android.content.Context;
import com.laki.keyboard.ai.engine.AIEngine;
import com.laki.keyboard.ai.loaders.SQLiteDictionaryHelper;
import com.laki.keyboard.managers.UserDictionaryDatabase;

import java.io.File;
import java.util.Locale;
import java.util.Map;

public class DictionaryStats {

    public static long getTotalWordsCount(Context context) {
        if (context == null) return 0;
        return SQLiteDictionaryHelper.getInstance(context).getTotalWordCount();
    }

    public static long getTotalWordsCount() {
        return 0;
    }

    public static String getDetailedDictionaryInfo(Context context) {
        if (context == null) return "No context available";

        StringBuilder sb = new StringBuilder();
        SQLiteDictionaryHelper helper = SQLiteDictionaryHelper.getInstance(context);
        File dbFile = helper.getDbFile();

        long totalSqliteWords = helper.getTotalWordCount();
        Map<String, Integer> langBreakdown = helper.getLanguageBreakdown();

        sb.append("📊 GITHUB SQLITE DICTIONARY (dictionary.db)\n");
        sb.append("• Total Words: ").append(String.format(Locale.US, "%,d", totalSqliteWords)).append("\n");
        if (dbFile != null && dbFile.exists()) {
            double sizeMb = dbFile.length() / (1024.0 * 1024.0);
            sb.append("• Database File Size: ").append(String.format(Locale.US, "%.2f MB", sizeMb)).append("\n");
            sb.append("• Path: ").append(dbFile.getName()).append("\n");
        } else {
            sb.append("• Database File: Missing in local storage\n");
        }

        if (!langBreakdown.isEmpty()) {
            sb.append("• Languages: ");
            for (Map.Entry<String, Integer> entry : langBreakdown.entrySet()) {
                sb.append(entry.getKey().toUpperCase(Locale.US)).append(": ").append(String.format(Locale.US, "%,d", entry.getValue())).append("  ");
            }
            sb.append("\n");
        }

        sb.append("\n🧠 AI ENGINE MEMORY & USER DICTIONARY\n");
        boolean ready = AIEngine.getInstance().isReady();
        sb.append("• AI Engine Status: ").append(ready ? "Active / Ready" : "Initializing").append("\n");
        if (ready && AIEngine.getInstance().getSymSpell() != null) {
            int ramLexiconSize = AIEngine.getInstance().getSymSpell().getUnigramLexicon().size();
            sb.append("• Unigrams Loaded in RAM: ").append(String.format(Locale.US, "%,d", ramLexiconSize)).append("\n");
        }

        UserDictionaryDatabase db = UserDictionaryDatabase.getInstance(context);
        if (db != null) {
            int learnedCount = db.getLearnedWords().size();
            sb.append("• Custom User-Learned Words: ").append(String.format(Locale.US, "%,d", learnedCount)).append("\n");
        }

        return sb.toString();
    }
}

