# How to Use the GitHub Dictionary Dataset (`latikeshh/dictionary`)

This beginner-friendly guide explains step-by-step how to use the **`latikeshh/dictionary`** dataset in two types of Android applications:
1. **A Standard Dictionary / Search App**
2. **An Android Keyboard (IME) App for Word Suggestions & Auto-Complete**

---

## 1. Understanding the Dataset Structure

The repository is hosted at: `https://github.com/Latikeshh/dictionary`

Raw files can be fetched directly via GitHub CDN:
- **Top Core Words (`en/core_top10k.json`)**: Contains the 10,000 most common English words. Use this for quick initial app startup.
- **Letter Partition Files (`en/a.json` to `en/z.json`)**: Contains over 383,000 English words split by their starting letter.
- **Hinglish Files (`hinglish/`)**: Contains Hinglish words, transliterated Devanagari script, and emoji tags.

### JSON Data Format
Each JSON file has the following format:
```json
{
  "version": 1.1,
  "count": 10000,
  "words": {
    "you": 10000,
    "i": 9964,
    "notification": 3873,
    "apple": 6520
  }
}
```
- **Key**: The word string (e.g., `"notification"`).
- **Value**: The frequency score (higher numbers mean the word is used more frequently).

---

## Part 1: Using the Dictionary in a Standard Android App

### Step 1: Add Internet Permission
In your `app/src/main/AndroidManifest.xml`, add the network permission:
```xml
<uses-permission android:name="android.permission.INTERNET" />
```

### Step 2: Create a Data Model (`WordItem.java`)
Create a Java class to represent each word and its frequency:
```java
public class WordItem {
    private final String word;
    private final int frequency;

    public WordItem(String word, int frequency) {
        this.word = word;
        this.frequency = frequency;
    }

    public String getWord() {
        return word;
    }

    public int getFrequency() {
        return frequency;
    }
}
```

### Step 3: Fetch Data & Sort by Frequency (`DictionaryRepository.java`)
Fetch the JSON file in a background thread, sort the words descending by frequency, and return them to the UI thread:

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
                // If query is empty, load core top 10k words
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

                // Sort by frequency descending (highest frequency first)
                wordList.sort((a, b) -> Integer.compare(b.getFrequency(), a.getFrequency()));

                // Return result to main UI thread
                new Handler(Looper.getMainLooper()).post(() -> callback.onSuccess(wordList));

            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> callback.onError(e));
            }
        });
    }
}
```

---

## Part 2: Using the Dictionary in an Android Keyboard (IME) App

Keyboard applications (Input Method Editors) need instant, zero-latency word predictions while the user is typing.

### Step 1: Create an `InputMethodService`
In Android, custom keyboards extend `InputMethodService`.

`MyKeyboardService.java`:
```java
package laki.dictionary;

import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

public class MyKeyboardService extends InputMethodService {

    private LinearLayout candidateBar;
    private KeyboardDictionaryManager dictionaryManager;
    private StringBuilder currentTypedWord = new StringBuilder();

    @Override
    public void onCreate() {
        super.onCreate();
        dictionaryManager = new KeyboardDictionaryManager(getApplicationContext());
        dictionaryManager.loadDictionary(); // Preload dictionary into memory
    }

    @Override
    public View onCreateCandidatesView() {
        // Bar displayed above the keyboard keys for auto-complete suggestions
        candidateBar = new LinearLayout(this);
        candidateBar.setOrientation(LinearLayout.HORIZONTAL);
        return candidateBar;
    }

    @Override
    public void onKey(int primaryCode, int[] keyCodes) {
        if (primaryCode == 32 || primaryCode == 10) { // Space or Enter
            currentTypedWord.setLength(0);
            updateSuggestions("");
        } else if (primaryCode == -5) { // Backspace
            if (currentTypedWord.length() > 0) {
                currentTypedWord.deleteCharAt(currentTypedWord.length() - 1);
                updateSuggestions(currentTypedWord.toString());
            }
        } else {
            char code = (char) primaryCode;
            currentTypedWord.append(code);
            updateSuggestions(currentTypedWord.toString());
        }
    }

    private void updateSuggestions(String prefix) {
        if (candidateBar == null) return;
        candidateBar.removeAllViews();

        if (prefix.isEmpty()) return;

        // Get top 3 predictions sorted by frequency
        List<String> suggestions = dictionaryManager.getSuggestions(prefix, 3);

        for (String suggestion : suggestions) {
            TextView tv = new TextView(this);
            tv.setText(suggestion);
            tv.setPadding(24, 16, 24, 16);
            tv.setTextSize(18);
            tv.setOnClickListener(v -> {
                // Commit word into text field when tapped
                getCurrentInputConnection().commitText(suggestion + " ", 1);
                currentTypedWord.setLength(0);
                candidateBar.removeAllViews();
            });
            candidateBar.addView(tv);
        }
    }
}
```

### Step 2: In-Memory Dictionary Manager for Keyboard (`KeyboardDictionaryManager.java`)
Keyboards cannot fetch network requests during keystrokes because predictions must be rendered in **under 5 milliseconds**.

Pre-load the dictionary into memory (or local SQLite database):

```java
package laki.dictionary;

import android.content.Context;
import org.json.JSONObject;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KeyboardDictionaryManager {

    private final Map<String, Integer> dictionaryMap = new HashMap<>();

    public KeyboardDictionaryManager(Context context) {
        // Can bundle core_top10k.json inside app's assets/ folder for offline use
    }

    public void loadDictionaryFromJson(String jsonString) {
        try {
            JSONObject root = new JSONObject(jsonString);
            JSONObject wordsObj = root.getJSONObject("words");
            for (var it = wordsObj.keys(); it.hasNext(); ) {
                String word = it.next();
                int freq = wordsObj.getInt(word);
                dictionaryMap.put(word.toLowerCase(), freq);
            }
        } catch (Exception e) {
            e.printStackTrace;
        }
    }

    /**
     * Finds words starting with typed prefix and returns top N highest frequency words
     */
    public List<String> getSuggestions(String prefix, int maxCount) {
        String lowerPrefix = prefix.toLowerCase();
        List<WordItem> matches = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : dictionaryMap.entrySet()) {
            if (entry.getKey().startsWith(lowerPrefix)) {
                matches.add(new WordItem(entry.getKey(), entry.getValue()));
            }
        }

        // Sort suggestions by frequency descending
        matches.sort((a, b) -> Integer.compare(b.getFrequency(), a.getFrequency()));

        List<String> result = new ArrayList<>();
        for (int i = 0; i < Math.min(maxCount, matches.size()); i++) {
            result.add(matches.get(i).getWord());
        }
        return result;
    }
}
```

---

## 3. Best Practices & Key Takeaways

1. **Partition Handling**:
   - `core_top10k.json` is best for instant app startup and offline keyboard bundling.
   - `en/a.json` through `en/z.json` contain rare or long words like `"notification"`.

2. **Sorting Rule**:
   - Always sort words using `b.getFrequency() - a.getFrequency()` so the most commonly used words appear at the top.

3. **Performance for Keyboards**:
   - Keyboards must work offline. Bundle `core_top10k.json` inside `app/src/main/assets/` or store the dataset in a local SQLite database (`dictionary.db`).
   - Use prefix matching (`startsWith(prefix)`) for real-time typing suggestions.
