package com.laki.keyboard.ai.engine;

import android.content.Context;
import android.view.textservice.SentenceSuggestionsInfo;
import android.view.textservice.SpellCheckerSession;
import android.view.textservice.SuggestionsInfo;
import android.view.textservice.TextInfo;
import android.view.textservice.TextServicesManager;

import com.laki.keyboard.ai.ContextManager;
import com.laki.keyboard.ai.correction.CorrectionEngine;
import com.laki.keyboard.ai.correction.CorrectionLearner;
import com.laki.keyboard.ai.dictionaries.DictionaryCall;
import com.laki.keyboard.ai.dictionaries.ngram.PhraseEngine;
import com.laki.keyboard.ai.languages.HinglishToDevanagariEngine;
import com.laki.keyboard.ai.neural.core.NeuralEngine;
import com.laki.keyboard.ai.safety.StrictOfflineLearningGuard;
import com.laki.keyboard.ai.safety.WordSafetyDecision;
import com.laki.keyboard.ai.spellcheck.SymSpell;
import com.laki.keyboard.ai.spellcheck.SymSpellBuilder;
import com.laki.keyboard.ai.spellcheck.Verbosity;
import com.laki.keyboard.ai.spellcheck.apis.SuggestItem;
import com.laki.keyboard.ai.suggestions.SuggestionScorer;
import com.laki.keyboard.ai.suggestions.filter.SuggestionFilterPipeline;
import com.laki.keyboard.base.BaseLakiComponent;
import com.laki.keyboard.managers.EmailManager;
import com.laki.keyboard.managers.UserDictionaryDatabase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The core AI Engine that orchestrates prediction, correction, and learning.
 */
public class AIEngine extends BaseLakiComponent implements SpellCheckerSession.SpellCheckerSessionListener {
    private SymSpell symSpell;
    private final SuggestionScorer scorer = new SuggestionScorer();
    private final JustGuesser guesser = new JustGuesser();
    private final SuggestionFilterPipeline suggestionFilterPipeline = new SuggestionFilterPipeline();
    private final HinglishToDevanagariEngine devanagariEngine = new HinglishToDevanagariEngine();
    private final ContextManager contextManager = new ContextManager();
    private final StrictOfflineLearningGuard learningGuard = new StrictOfflineLearningGuard();
    private final NeuralEngine neuralEngine = new NeuralEngine();
    private UserDictionaryDatabase db;
    private EmailManager emailManager;
    private CorrectionEngine correctionEngine;
    private CorrectionLearner correctionLearner;
    private boolean isInitialized = false;
    private final Set<String> systemWords = new HashSet<>();
    private final Set<Character> loadedPrefixes = new HashSet<>();
    private String currentLanguage = "English";

    private String lastCommittedWord = "";
    private boolean backspacePressedSinceLastCommit = false;
    private String wordBeforeBackspace = "";

    private boolean isLatin(String s) {
        if (s == null) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                return true;
            }
        }
        return false;
    }

    private SpellCheckerSession spellCheckerSession;
    private final List<String> systemSuggestions = new ArrayList<>();
    private Context appContext;
    private static AIEngine instance;

    public static synchronized AIEngine getInstance() {
        if (instance == null) instance = new AIEngine();
        return instance;
    }

    public void init(Context context, Map<String, Long> initialLexicon) {
        runSafely("Initialization", () -> {
            this.appContext = context != null ? context.getApplicationContext() : null;
            db = UserDictionaryDatabase.getInstance(context);
            emailManager = EmailManager.getInstance(context);
            correctionEngine = new CorrectionEngine(context);
            correctionLearner = new CorrectionLearner(context);
            neuralEngine.init(context);

            SymSpellBuilder builder = new SymSpellBuilder()
                    .setUnigramLexicon(initialLexicon)
                    .setMaxDictionaryEditDistance(2);

            symSpell = builder.createSymSpell();

            TextServicesManager tsm = (TextServicesManager) context.getSystemService(Context.TEXT_SERVICES_MANAGER_SERVICE);
            if (tsm != null) {
                spellCheckerSession = tsm.newSpellCheckerSession(null, null, this, true);
            }

            // Initialize PhraseEngine
            PhraseEngine.getInstance().initialize(context);

            if (appContext != null && com.laki.keyboard.utils.Method.isGitHubDictionaryEnabled()) {
                com.laki.keyboard.ai.loaders.GitHubDictionaryDownloader.getInstance().syncManifestAndCoreAsync(appContext);
            }

            isInitialized = true;
            recordInfo("AI Engine initialized. Word dictionaries will be loaded lazily on demand.");
        });
    }

    private final ExecutorService dictionaryExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "LakiDictLoader");
        thread.setPriority(Thread.MIN_PRIORITY);
        return thread;
    });

    public void preloadDictionaries(String letters) {
        if (letters == null) return;
        for (int i = 0; i < letters.length(); i++) {
            char c = letters.charAt(i);
            ensureDictionaryLoaded(String.valueOf(c));
        }
    }

    // 🔥 LAZY + BACKGROUND LOADING
    private void ensureDictionaryLoaded(String word) {
        if (word == null || word.isEmpty()) return;
        char firstChar = Character.toUpperCase(word.charAt(0));
        if (firstChar < 'A' || firstChar > 'Z') return;
        if (loadedPrefixes.contains(firstChar)) return;

        synchronized (loadedPrefixes) {
            if (loadedPrefixes.contains(firstChar)) return;
            loadedPrefixes.add(firstChar);
        }

        dictionaryExecutor.execute(() -> {
            try {
                Map<String, Integer> dict = DictionaryCall.getDictionaryByLetter(appContext, firstChar);
                if (dict != null && !dict.isEmpty()) {
                    loadDictionary(dict);
                    preloadNextLetters(firstChar);
                } else {
                    synchronized (loadedPrefixes) {
                        loadedPrefixes.remove(firstChar);
                    }
                }
            } catch (Exception e) {
                synchronized (loadedPrefixes) {
                    loadedPrefixes.remove(firstChar);
                }
                recordError("Dictionary Loading for " + firstChar, e);
            }
        });
    }

    public void resetLoadedPrefixes() {
        synchronized (loadedPrefixes) {
            loadedPrefixes.clear();
        }
        recordInfo("Dictionary prefix cache reset after database update.");
    }

    // 🔥 SMART PRELOAD
    private void preloadNextLetters(char current) {
        final char[] next;

        switch (Character.toLowerCase(current)) {
            case 'a': next = new char[]{'n', 't', 's', 'r'}; break;
            case 'b': next = new char[]{'e', 'a', 'r', 'l'}; break;
            case 'c': next = new char[]{'h', 'o', 'a', 'e'}; break;
            case 'd':
            case 'h':
                next = new char[]{'e', 'a', 'i', 'o'}; break;
            case 'e': next = new char[]{'r', 's', 'n', 'd'}; break;
            case 'f': next = new char[]{'o', 'r', 'e', 'a'}; break;
            case 'g':
            case 'p':
                next = new char[]{'e', 'r', 'a', 'h'}; break;
            case 'i': next = new char[]{'n', 's', 't', 'f'}; break;
            case 'j': next = new char[]{'u', 'o', 'a'}; break;
            case 'k': next = new char[]{'e', 'i', 'a'}; break;
            case 'l':
            case 'r':
            case 'm':
                next = new char[]{'e', 'a', 'o', 'i'}; break;
            case 'n': next = new char[]{'o', 'e', 'a', 'i'}; break;
            case 'o': next = new char[]{'n', 'r', 'f', 'u'}; break;
            case 'q': next = new char[]{'u'}; break;
            case 's': next = new char[]{'t', 'h', 'e', 'a'}; break;
            case 't': next = new char[]{'h', 'o', 'e', 'a'}; break;
            case 'u': next = new char[]{'n', 'r', 's', 't'}; break;
            case 'v': next = new char[]{'e', 'a', 'i'}; break;
            case 'w': next = new char[]{'h', 'a', 'e', 'o'}; break;
            case 'x': next = new char[]{'e', 't', 'p'}; break;
            case 'y': next = new char[]{'o', 'e', 'u', 's'}; break;
            case 'z': next = new char[]{'e', 'a', 'o'}; break;
            default: return;
        }

        for (char c : next) {
            char upper = Character.toUpperCase(c);
            if (!loadedPrefixes.contains(upper)) {
                ensureDictionaryLoaded(String.valueOf(c));
            }
        }
    }

    private void loadDictionary(Map<String, Integer> dictionary) {
        if (dictionary == null || symSpell == null) return;
        for (Map.Entry<String, Integer> entry : dictionary.entrySet()) {
            symSpell.addWord(entry.getKey(), entry.getValue().longValue());
        }
        dictionary.clear();
    }

    public void setSystemWords(Set<String> words) {
        if (words != null) {
            this.systemWords.clear();
            this.systemWords.addAll(words);
        }
    }

    public Set<String> getSystemWords() {
        return systemWords;
    }

    public SymSpell getSymSpell() {
        return symSpell;
    }

    public boolean isReady() {
        return isInitialized && symSpell != null;
    }

    public void close() {
        if (spellCheckerSession != null) {
            spellCheckerSession.close();
        }
        isInitialized = false;
        contextManager.clear();
        synchronized (loadedPrefixes) {
            loadedPrefixes.clear();
        }
    }

    public void setNeuralEnabled(Context context, boolean enabled) {
        neuralEngine.setEnabled(context, enabled);
    }

    public boolean isNeuralEnabled() {
        return neuralEngine.isEnabled();
    }

    public void learnWord(String word) {
        if (!isInitialized || word == null || word.length() < 3 || word.length() > 50) return;
        final String cleanWord = word.toLowerCase().trim();

        ensureDictionaryLoaded(cleanWord);

        if (emailManager != null && emailManager.isValidEmail(cleanWord)) {
            if (symSpell != null) symSpell.addWord(cleanWord, 1);
            return;
        }

        runSafely("Learning Word", () -> {
            WordSafetyDecision decision = learningGuard.assessForPersistence(cleanWord, systemWords, db);
            if (!decision.isAccepted()) {
                if (!decision.getReason().startsWith("pending_confirmation_")) {
                    recordInfo("Strict guard blocked '" + cleanWord + "': " + decision.getReason());
                }
                return;
            }
            db.learnWord(cleanWord);
            if (symSpell != null) {
                symSpell.addWord(cleanWord, 1);
            }
        });
    }

    /**
     * Removes a word from the user dictionary. Used when a mistake is corrected.
     */
    public void forgetWord(String word) {
        if (word == null || word.isEmpty()) return;
        final String cleanWord = word.toLowerCase().trim();
        runSafely("Forgetting Word", () -> {
            if (db != null) db.removeWord(cleanWord);
            // Note: SymSpell doesn't easily support removal without full rebuild,
            // but removing from DB prevents it from appearing in future sessions.
        });
    }

    public void learnCorrection(String typo, String correction) {
        if (typo == null || correction == null || typo.equalsIgnoreCase(correction)) return;
        if (correctionLearner != null) {
            correctionLearner.onWordFixedManually(typo, correction);
            return;
        }
        if (db != null) {
            db.learnCorrection(typo.toLowerCase().trim(), correction.toLowerCase().trim());
        }
    }

    public String getAutoCorrection(String word) {
        if (correctionEngine == null) return null;

        // Ensure dictionary for this word is loaded before checking for correction
        ensureDictionaryLoaded(word);

        String result = correctionEngine.getAutoCorrection(word, symSpell);
        if (result != null && correctionLearner != null) {
            correctionLearner.recordAutoCorrection(word, result);
        }
        return result;
    }

    public List<SuggestionScorer.ScoredSuggestion> getSuggestions(String currentWord, int inputType) {
        if (!isInitialized || symSpell == null || currentWord == null || currentWord.isEmpty()) return Collections.emptyList();

        ensureDictionaryLoaded(currentWord);

        try {
            List<SuggestionScorer.ScoredSuggestion> finalScored = new ArrayList<>();

            // ==========================================
            // INDIC MODE BRANCH (Hindi / Marathi)
            // ==========================================
            if (!"English".equals(currentLanguage)) {
                if (isLatin(currentWord)) {
                    List<String> devanagariVariants = devanagariEngine.transliterate(currentWord);
                    for (String dev : devanagariVariants) {
                        finalScored.add(new SuggestionScorer.ScoredSuggestion(dev, 1.2, false));
                    }
                } else {
                    if (db != null) {
                        List<String> userWords = db.getPrefixShortcuts(currentWord, 5);
                        for (String uw : userWords) {
                            finalScored.add(new SuggestionScorer.ScoredSuggestion(uw, 1.2, false));
                        }
                    }
                }

                finalScored.add(new SuggestionScorer.ScoredSuggestion(currentWord, 0.5, false));
                return dedupeAndSortSuggestions(finalScored);
            }

            // ==========================================
            // ENGLISH MODE BRANCH
            // ==========================================
            // 0. High Priority Shortcut Lookup (Exact & Prefix from User DB -> SQLite GitHub DB)
            String shortcutExpansion = null;
            if (db != null) {
                shortcutExpansion = db.getShortcutExpansion(currentWord);
            }
            if (shortcutExpansion == null && appContext != null) {
                shortcutExpansion = com.laki.keyboard.ai.loaders.SQLiteDictionaryHelper.getInstance(appContext).getShortcutExpansion(currentWord);
            }
            if (shortcutExpansion != null && !shortcutExpansion.trim().isEmpty()) {
                finalScored.add(new SuggestionScorer.ScoredSuggestion(shortcutExpansion, 1.50, false));
            }

            // Also check prefix shortcut matches (e.g. typing "br" matches "Be right back!")
            if (db != null) {
                List<String> prefixShortcuts = db.getPrefixShortcuts(currentWord, 3);
                for (String pExp : prefixShortcuts) {
                    if (pExp != null && !pExp.equalsIgnoreCase(shortcutExpansion)) {
                        finalScored.add(new SuggestionScorer.ScoredSuggestion(pExp, 1.25, false));
                    }
                }
            }
            if (appContext != null) {
                List<String> prefixShortcuts = com.laki.keyboard.ai.loaders.SQLiteDictionaryHelper.getInstance(appContext).getPrefixShortcuts(currentWord, 3);
                for (String pExp : prefixShortcuts) {
                    if (pExp != null && !pExp.equalsIgnoreCase(shortcutExpansion)) {
                        finalScored.add(new SuggestionScorer.ScoredSuggestion(pExp, 1.25, false));
                    }
                }
            }

            // ⚡ Skip heavy spellcheck processing for single letter in English
            if (currentWord.length() == 1) {
                return finalScored;
            }

            List<String> guesses = guesser.guess(currentWord, inputType);
            if (spellCheckerSession != null) {
                spellCheckerSession.getSuggestions(new TextInfo(currentWord), 3);
            }

            List<SuggestItem> items = new ArrayList<>();

            // 1. Direct Prefix Autocomplete from SQLite Database with shortcut boost preservation
            if (appContext != null) {
                List<SuggestItem> prefixSuggestItems = com.laki.keyboard.ai.loaders.SQLiteDictionaryHelper.getInstance(appContext).getPrefixSuggestItems(currentWord, 10);
                if (prefixSuggestItems != null && !prefixSuggestItems.isEmpty()) {
                    items.addAll(prefixSuggestItems);
                }
            }

            // 2. Direct Prefix Autocomplete from loaded SymSpell Lexicon
            if (symSpell != null && symSpell.getUnigramLexicon() != null) {
                final String lowerCurrent = currentWord.toLowerCase();
                int count = 0;
                for (Map.Entry<String, Long> entry : symSpell.getUnigramLexicon().entrySet()) {
                    String uWord = entry.getKey();
                    if (uWord != null && uWord.startsWith(lowerCurrent)) {
                        items.add(new SuggestItem(uWord, 0, entry.getValue()));
                        count++;
                        if (count >= 15) break;
                    }
                }
            }

            // 3. SymSpell Typo & Distance Search
            items.addAll(symSpell.lookup(currentWord, Verbosity.CLOSEST));

            List<String> phoneticVariants = devanagariEngine.getPhoneticVariants(currentWord);
            for (String variant : phoneticVariants) {
                if (variant.equalsIgnoreCase(currentWord)) continue;
                ensureDictionaryLoaded(variant);
                List<SuggestItem> variantItems = symSpell.lookup(variant, Verbosity.TOP);
                if (!variantItems.isEmpty()) {
                    items.add(variantItems.get(0));
                }
            }

            List<String> proximityVariants = KeyboardProximity.getProximityVariants(currentWord);
            for (String variant : proximityVariants) {
                ensureDictionaryLoaded(variant);
                List<SuggestItem> proximityItems = symSpell.lookup(variant, Verbosity.TOP);
                if (!proximityItems.isEmpty()) {
                    items.add(proximityItems.get(0));
                }
            }

            synchronized (systemSuggestions) {
                for (String sysSuggestion : systemSuggestions) {
                    boolean found = false;
                    for (SuggestItem item : items) {
                        if (item.getSuggestion().equalsIgnoreCase(sysSuggestion)) {
                            found = true;
                            break;
                        }
                    }
                    if (!found) items.add(new SuggestItem(sysSuggestion, 1, 0));
                }
                systemSuggestions.clear();
            }

            final char firstChar = Character.toLowerCase(currentWord.charAt(0));
            // Get neighbors of the first char to allow fat-clicked first letters
            String neighborsStr = KeyboardProximity.getNeighbors(firstChar);
            Set<Character> allowedFirstChars = new HashSet<>();
            allowedFirstChars.add(firstChar);
            if (neighborsStr != null) {
                for (char c : neighborsStr.toCharArray()) {
                    allowedFirstChars.add(Character.toLowerCase(c));
                }
            }

            Map<String, SuggestItem> uniqueItems = new LinkedHashMap<>();
            for (SuggestItem item : items) {
                String sug = item.getSuggestion().toLowerCase();
                if (sug.isEmpty()) continue;

                char sugFirstChar = Character.toLowerCase(sug.charAt(0));
                // Relaxed filtering: allow if first char matches typed OR is a neighbor OR is a shortcut/phrase
                if (!allowedFirstChars.contains(sugFirstChar) && !sug.contains(" ") && item.getFrequencyOfSuggestionInDict() < 30000) continue;

                if (!uniqueItems.containsKey(sug) ||
                        uniqueItems.get(sug).getEditDistance() > item.getEditDistance()) {
                    uniqueItems.put(sug, item);
                }
            }

            List<SuggestItem> filteredItems = suggestionFilterPipeline.filter(currentWord, new ArrayList<>(uniqueItems.values()));
            finalScored.addAll(scorer.score(filteredItems, currentWord));

            // Add heuristic guesses as soft candidates (not hard auto-correct winners).
            for (String guess : guesses) {
                if (guess != null && !guess.trim().isEmpty()) {
                    finalScored.add(new SuggestionScorer.ScoredSuggestion(guess.toLowerCase(), 0.92, false));
                }
            }

            List<SuggestionScorer.ScoredSuggestion> deduped = dedupeAndSortSuggestions(finalScored);
            applyContextBoosts(deduped, currentWord);
            List<SuggestionScorer.ScoredSuggestion> reranked =
                    neuralEngine.rerankSuggestions(currentWord, deduped, contextManager.getContext());
            return dedupeAndSortSuggestions(reranked);

        } catch (Exception e) {
            recordError("Getting suggestions", e);
            return Collections.emptyList();
        }
    }

    public List<SuggestionScorer.ScoredSuggestion> getNextWordPredictions() {
        if (!isReady()) return Collections.emptyList();

        List<String> contextWords = contextManager.getContext();
        if (contextWords.isEmpty()) return Collections.emptyList();

        String contextString = String.join(" ", contextWords);
        String w1 = contextWords.size() >= 2 ? contextWords.get(contextWords.size() - 2) : "";
        String w2 = contextWords.get(contextWords.size() - 1);

        Map<String, SuggestionScorer.ScoredSuggestion> merged = new LinkedHashMap<>();

        // 1. Static predictions from PhraseEngine (Base confidence 1.0)
        List<String> staticPredictions = PhraseEngine.getInstance().getNextWordPredictions(contextString);
        for (String p : staticPredictions) {
            merged.put(p.toLowerCase(), new SuggestionScorer.ScoredSuggestion(p, 1.0, false));
        }

        // 2. Learned predictions from UserDatabase (Dynamic frequency-based boost)
        if (db != null && !w2.isEmpty()) {
            Map<String, Integer> learned = db.getPredictionsFor(w1, w2);
            for (Map.Entry<String, Integer> entry : learned.entrySet()) {
                String word = entry.getKey();
                String lowerWord = word.toLowerCase();

                // Personalized boost: more usage = higher confidence. 
                // Formula: 1.2 base + log-scaled frequency bonus
                double boost = 1.2 + Math.min(0.8, Math.log10(entry.getValue()) / 5.0);

                if (merged.containsKey(lowerWord)) {
                    // Update existing with higher confidence
                    SuggestionScorer.ScoredSuggestion existing = merged.get(lowerWord);
                    existing.confidence = Math.max(existing.confidence, boost + 0.3); // Stack slightly if in both
                } else {
                    merged.put(lowerWord, new SuggestionScorer.ScoredSuggestion(word, boost, false));
                }
            }
        }

        List<SuggestionScorer.ScoredSuggestion> results = new ArrayList<>(merged.values());

        // Sort results by confidence
        Collections.sort(results, (a, b) -> Double.compare(b.confidence, a.confidence));

        // Limit to top 5 for UI performance
        return results.size() > 5 ? results.subList(0, 5) : results;
    }

    public void clearContext() {
        contextManager.clear();
        lastCommittedWord = "";
    }

    public void setLanguage(String language) {
        this.currentLanguage = language;
        devanagariEngine.setLanguage(language);
    }

    public String getCurrentLanguage() {
        return currentLanguage;
    }

    /**
     * Called when a word is completed (space/enter).
     * Implements smart correction: if backspace was used since the last commit,
     * it might mean the previous word was a mistake.
     */
    public void onWordCommitted(String newWord) {
        if (newWord == null || newWord.isEmpty()) return;

        if (backspacePressedSinceLastCommit && !wordBeforeBackspace.isEmpty() && !wordBeforeBackspace.equalsIgnoreCase(newWord)) {
            // User backspaced and typed something different -> previous word was likely a mistake
            // and this is the correction.
            if (correctionLearner != null) {
                correctionLearner.onWordFixedManually(wordBeforeBackspace, newWord);
            }
            forgetWord(wordBeforeBackspace);
        }

        // Learning phase:
        List<String> context = contextManager.getContext();
        if (db != null && !context.isEmpty()) {
            String w1 = context.size() >= 2 ? context.get(context.size() - 2) : "";
            String w2 = context.get(context.size() - 1);
            db.learnNGram(w1, w2, newWord);
        }

        learnWord(newWord);
        contextManager.addWord(newWord);
        lastCommittedWord = newWord;
        backspacePressedSinceLastCommit = false;
        wordBeforeBackspace = "";
    }

    public void onBackspace(String currentWord) {
        if (!backspacePressedSinceLastCommit) {
            if (currentWord != null && !currentWord.trim().isEmpty()) {
                wordBeforeBackspace = currentWord;
            } else {
                // If backspace is pressed right after a separator, track the last committed word
                // so a subsequent manual correction can forcibly forget that typo.
                wordBeforeBackspace = lastCommittedWord;
            }
        }
        backspacePressedSinceLastCommit = true;

        if (correctionLearner != null) {
            correctionLearner.handleBackspace(currentWord);
        }
    }

    public CorrectionLearner getCorrectionLearner() {
        return correctionLearner;
    }

    @Override
    public void onGetSuggestions(SuggestionsInfo[] results) {
        if (results == null) return;
        synchronized (systemSuggestions) {
            for (SuggestionsInfo result : results) {
                for (int i = 0; i < result.getSuggestionsCount(); i++) {
                    systemSuggestions.add(result.getSuggestionAt(i));
                }
            }
        }
    }

    @Override
    public void onGetSentenceSuggestions(SentenceSuggestionsInfo[] results) {
    }

    private List<SuggestionScorer.ScoredSuggestion> dedupeAndSortSuggestions(List<SuggestionScorer.ScoredSuggestion> input) {
        Map<String, SuggestionScorer.ScoredSuggestion> merged = new LinkedHashMap<>();
        for (SuggestionScorer.ScoredSuggestion s : input) {
            if (s == null || s.word == null || s.word.trim().isEmpty()) continue;
            String key = s.word.toLowerCase();
            SuggestionScorer.ScoredSuggestion existing = merged.get(key);
            if (existing == null || s.confidence > existing.confidence) {
                merged.put(key, new SuggestionScorer.ScoredSuggestion(s.word, s.confidence, s.shouldAutoCorrect));
            }
        }
        List<SuggestionScorer.ScoredSuggestion> out = new ArrayList<>(merged.values());
        out.sort((a, b) -> Double.compare(b.confidence, a.confidence));
        return out;
    }

    private void applyContextBoosts(List<SuggestionScorer.ScoredSuggestion> suggestions, String currentWord) {
        if (suggestions == null || suggestions.isEmpty()) return;

        List<String> contextWords = contextManager.getContext();
        if (contextWords == null || contextWords.isEmpty()) return;

        String w1 = contextWords.size() >= 2 ? contextWords.get(contextWords.size() - 2) : "";
        String w2 = contextWords.get(contextWords.size() - 1);
        Map<String, Integer> learned = db != null ? db.getPredictionsFor(w1, w2) : Collections.emptyMap();
        Set<String> learnedSet = new HashSet<>();
        for (String k : learned.keySet()) learnedSet.add(k.toLowerCase());

        Set<String> staticSet = new HashSet<>();
        String contextText = String.join(" ", contextWords);
        for (String p : PhraseEngine.getInstance().getNextWordPredictions(contextText)) {
            if (p != null) staticSet.add(p.toLowerCase());
        }

        for (SuggestionScorer.ScoredSuggestion s : suggestions) {
            String lower = s.word.toLowerCase();
            if (learnedSet.contains(lower)) {
                int freq = learned.get(lower);
                s.confidence += Math.min(0.30, Math.log10(freq + 1) / 3.2);
            }
            if (staticSet.contains(lower)) {
                s.confidence += 0.14;
            }
            if (currentWord != null && !currentWord.isEmpty() && lower.startsWith(currentWord.toLowerCase())) {
                s.confidence += 0.04;
            }
            s.confidence = Math.min(1.2, Math.max(0.0, s.confidence));
        }
    }
}
