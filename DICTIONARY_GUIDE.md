# How to Use the GitHub Dictionary Dataset (`latikeshh/dictionary`)

This guide explains step-by-step how to integrate and use the **`latikeshh/dictionary`** dataset repository in Android applications:
1. **Standard Android Dictionary / Search Applications**
2. **Android Keyboard (IME) Applications** using SQLite Database (`dictionary.db`), Async GitHub Sync, and Sub-Millisecond (< 1ms) In-Memory Caching.

---

## 1. Understanding the Dataset Structure

The remote repository is hosted at: **[https://github.com/Latikeshh/dictionary](https://github.com/Latikeshh/dictionary)**

Raw files and releases can be fetched directly via GitHub:
- **Manifest File (`manifest.json`)**: Contains versioning, file sizes, MD5 hashes, and download links for `dictionary.db`.
- **Pre-Built SQLite Database (`dictionary.db`)**: Indexed database containing 380k+ English words, 53k+ Hinglish entries, 22k+ names, and 2.8k+ text shortcuts.
- **JSON Letter Partition Files (`en/a.json` to `en/z.json`)**: Raw partitioned dictionary files.
- **Top Core Words (`en/core_top10k.json`)**: Top 10,000 common words.

### SQLite Database Schema (`dictionary.db`)

The SQLite database table is structured as follows:
```sql
CREATE TABLE dictionary (
    word TEXT PRIMARY KEY,
    frequency INTEGER,
    lang TEXT,
    first_char TEXT
);
```

- **`word`**: The vocabulary word or shortcut string (e.g. `"notification"` or `"brb:Be right back!"`).
- **`frequency`**: Usage weighting integer score (higher = higher priority).
- **`lang`**: Language category (`"en"`, `"hinglish"`, `"names"`, `"shortcuts"`).
- **`first_char`**: First character index for fast prefix lookups (`"a"` to `"z"`).

---

## Part 1: Using the Dictionary in a Standard Android Search App

### Step 1: Add Permissions
In `app/src/main/AndroidManifest.xml`:
```xml
<uses-permission android:name="android.permission.INTERNET" />
```

### Step 2: Create Data Model (`WordItem.java`)
```java
public class WordItem {
    private final String word;
    private final int frequency;

    public WordItem(String word, int frequency) {
        this.word = word;
        this.frequency = frequency;
    }

    public String getWord() { return word; }
    public int getFrequency() { return frequency; }
}
```

### Step 3: Fetch Data & Sort by Frequency (`DictionaryRepository.java`)
```java
import android.os.Handler;
import android.os.Looper;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Executors;

public class DictionaryRepository {

    private static final String BASE_URL = "https://raw.githubusercontent.com/Latikeshh/dictionary/main/en/";

    public interface Callback {
        void onSuccess(List<WordItem> words);
        void onError(Exception e);
    }

    public void searchWord(String query, Callback callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                String fileName = (query == null || query.isEmpty()) ? 
                    "core_top10k.json" : (query.toLowerCase().charAt(0) + ".json");
                
                URL url = new URL(BASE_URL + fileName);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder builder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }
                reader.close();

                JSONObject root = new JSONObject(builder.toString());
                JSONObject wordsObj = root.getJSONObject("words");

                List<WordItem> wordList = new ArrayList<>();
                Iterator<String> keys = wordsObj.keys();
                String filter = (query == null) ? "" : query.toLowerCase().trim();

                while (keys.hasNext()) {
                    String word = keys.next();
                    if (word.toLowerCase().contains(filter)) {
                        wordList.add(new WordItem(word, wordsObj.getInt(word)));
                    }
                }

                wordList.sort((a, b) -> Integer.compare(b.getFrequency(), a.getFrequency()));
                new Handler(Looper.getMainLooper()).post(() -> callback.onSuccess(wordList));

            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> callback.onError(e));
            }
        });
    }
}
```

---

## Part 2: High-Performance Integration for Android Keyboard (IME) Apps

Keyboards require sub-millisecond (< 1ms) zero-latency word predictions during typing.

### ⚡ 1. Sub-Millisecond (< 1ms) In-Memory RAM Caching (`SQLiteDictionaryHelper.java`)

To avoid UI jank, pre-load shortcuts and word frequency indices into a thread-safe `ConcurrentHashMap` in RAM:

```java
public class SQLiteDictionaryHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "dictionary.db";
    private final Map<String, String> shortcutRAMCache = new ConcurrentHashMap<>();
    private volatile boolean cacheLoaded = false;

    private synchronized void ensureShortcutCacheLoaded() {
        if (cacheLoaded) return;
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.rawQuery("SELECT word FROM dictionary WHERE lang = 'shortcuts'", null)) {
            while (cursor.moveToNext()) {
                String val = cursor.getString(0);
                if (val != null && val.contains(":")) {
                    int idx = val.indexOf(":");
                    String key = val.substring(0, idx).toLowerCase().trim();
                    String exp = val.substring(idx + 1).trim();
                    shortcutRAMCache.put(key, exp);
                }
            }
            cacheLoaded = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String getShortcutExpansion(String shortcut) {
        if (shortcut == null || shortcut.trim().isEmpty()) return null;
        ensureShortcutCacheLoaded();
        return shortcutRAMCache.get(shortcut.toLowerCase().trim()); // 0.005ms RAM lookup
    }
}
```

---

### 🔄 2. Background Remote Sync Engine (`GitHubDictionaryDownloader.java`)

Check for updated versions of `dictionary.db` on app launch or via settings without blocking the user:

```java
public class GitHubDictionaryDownloader {

    private static final String MANIFEST_URL = "https://raw.githubusercontent.com/Latikeshh/dictionary/main/manifest.json";

    public void syncManifestAndCoreAsync(Context context) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                // 1. Download manifest.json
                String manifestJsonStr = fetchUrlString(MANIFEST_URL);
                JSONObject manifest = new JSONObject(manifestJsonStr);
                String remoteUrl = manifest.getJSONObject("database").getString("download_url");

                // 2. Download dictionary.db to temporary file
                File tempFile = new File(context.getCacheDir(), "dictionary_temp.db");
                downloadFile(remoteUrl, tempFile);

                // 3. Atomically replace active database file
                SQLiteDictionaryHelper.getInstance(context).replaceDatabaseFile(tempFile);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
```

---

## 3. Best Practices Summary

1. **Zero UI Thread Database I/O**:
   - Run candidate scoring, shortcut lookups, and improvement adapters on background worker threads (`executorService`).
   - Post only the final pre-computed `List<String>` result to `MainHandler` for instant view rendering.

2. **In-Memory Caching for Microsecond Response Times**:
   - Store popular shortcuts and letter prefix indices in a `ConcurrentHashMap` RAM cache to achieve **< 1ms** response time on every keystroke.

3. **Shortcut Priority Hoisting**:
   - Place exact shortcut expansions (`brb` ➔ `Be right back!`, `idc` ➔ `I don't care`) at position #1 (index 0) of the candidate bar.
