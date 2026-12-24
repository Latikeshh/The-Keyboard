package com.laki.keyboard.ai.spellcheck;

import com.laki.keyboard.ai.spellcheck.apis.Bigram;
import com.laki.keyboard.ai.spellcheck.apis.SuggestItem;
import com.laki.keyboard.ai.spellcheck.apis.exceptions.NotInitializedException;

import java.util.List;
import java.util.Map;

public interface SymSpell {
    /**
     * Returns a sorted {@code List} of {@code SuggestItem} for a given {@code input}
     * @param input string to apply spelling correction to
     * @param verbosity see {@link Verbosity}
     * @param includeUnknown controls whether non-lexicon words should be considered
     * @return sorted {@code List} of {@code SuggestItem} for a given {@code input}
     * @throws NotInitializedException if no unigram lexicon has been provided, i.e. {@link SymSpell#getUnigramLexicon} is empty
     */
    List<SuggestItem> lookup(String input, Verbosity verbosity, boolean includeUnknown) throws NotInitializedException;

    /**
     * Returns a sorted {@code List} of {@code SuggestItem} for a given {@code input}
     * @param input string to apply spelling correction to
     * @param verbosity see {@link Verbosity}
     * @param maxEditDistance limit up to which lexicon words can be considered suggestions
     * @return sorted {@code List} of {@code SuggestItem} for a given {@code input}
     * @throws NotInitializedException if no unigram lexicon has been provided, i.e. {@link SymSpell#getUnigramLexicon} is empty
     */
    List<SuggestItem> lookup(String input, Verbosity verbosity, int maxEditDistance) throws NotInitializedException;

    /**
     * Returns a sorted {@code List} of {@code SuggestItem} for a given {@code input}
     * @param input string to apply spelling correction to
     * @param verbosity see {@link Verbosity}
     * @param maxEditDistance limit up to which lexicon words can be considered suggestions
     * @param includeUnknown controls whether non-lexicon words should be considered
     * @return sorted {@code List} of {@code SuggestItem} for a given {@code input}
     * @throws NotInitializedException if no unigram lexicon has been provided, i.e. {@link SymSpell#getUnigramLexicon} is empty
     */
    List<SuggestItem> lookup(String input, Verbosity verbosity, int maxEditDistance, boolean includeUnknown) throws NotInitializedException;

    /**
     * Same as {@link SymSpell#lookup(String, Verbosity, boolean)} where {@code includeUnknown} is false
     * @see SymSpell#lookup(String, Verbosity, boolean)
     * @param input string to apply spelling correction to
     * @param verbosity see {@link Verbosity}
     * @return sorted {@code List} of {@code SuggestItem} for a given {@code input}
     * @throws NotInitializedException if no unigram lexicon has been provided, i.e. {@link SymSpell#getUnigramLexicon} is empty
     */
    List<SuggestItem> lookup(String input, Verbosity verbosity) throws NotInitializedException;

    /**
     * Performs spelling correction of multiple space separated words.
     * @param input string to apply spelling correction to, where words are separated by spaces
     * @param editDistanceMax limit up to which lexicon words can be considered suggestions, must be lower or equal than {@link SymSpell#getMaxDictionaryEditDistance()}
     * @param includeUnknown controls whether non-lexicon words should be considered
     * @return sorted {@code List} of {@code SuggestItem} for a given {@code input}
     * @throws NotInitializedException if no unigram, and/or bigram lexicon has been provided, i.e. {@link SymSpell#getUnigramLexicon} is empty, and/or {@link SymSpell#getBigramLexicon()} is empty
     */
    List<SuggestItem> lookupCompound(String input, int editDistanceMax, boolean includeUnknown) throws NotInitializedException;

    /**
     * Map where the key is a word of the lexicon and the value is the frequency.
     * @return map where the key is a word of the lexicon and the value is the frequency
     */
    Map<String, Long> getUnigramLexicon();

    /**
     * Map where the key is a pair of words of the lexicon and the value is the frequency.
     * @see Bigram
     * @return map where the key is a pair of words of the lexicon and the value is the frequency
     */
    Map<Bigram, Long> getBigramLexicon();

    /**
     * Limit up to which lexicon words can be considered suggestions.
     * @return limit up to which lexicon words can be considered suggestions
     */
    int getMaxDictionaryEditDistance();

    /**
     * Dynamically adds a word to the lexicon.
     * @param word the word to add
     * @param frequency the frequency of the word
     */
    void addWord(String word, long frequency);
}
