package com.laki.keyboard.ai.emoji;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI-driven emoji suggestion engine.
 * Maps words/emotions to relevant emojis and learns from user behavior.
 */
public class EmojiIntelligence {
    private static EmojiIntelligence instance;
    private final Map<String, List<String>> emojiMap = new HashMap<>();
    private final Map<String, Map<String, Integer>> userLearnedEmoji = new HashMap<>();

    public static synchronized EmojiIntelligence getInstance() {
        if (instance == null) instance = new EmojiIntelligence();
        return instance;
    }

    private EmojiIntelligence() {
        initializeBaseMapping();
    }

    private void initializeBaseMapping() {
            // Happiness / Excitement
            map("mast", "😄", "🔥", "🤩");
            map("badiya", "👍", "😄", "👌");
            map("sahi", "👌", "🔥", "😎");
            map("jhakaas", "🔥", "😎", "💯");
            map("awesome", "🔥", "🤩", "💯");

            // Laugh / Funny
            map("haha", "😂", "🤣");
            map("hehe", "😆", "😁");
            map("lol", "😂", "🤣");

            // Anger / Abuse (common slang)
            map("bakwas", "😒", "🙄", "😤");
            map("faltu", "😒", "😑");
            map("chutiya", "🤦‍♂️", "😤"); // optional depending on app policy
            map("pagal", "🤪", "😜");

            // Sad / Emotional
            map("yaar", "🥺", "😔");
            map("dukhi", "😢", "😭");
            map("rona", "😭", "🥲");

            // Love / Friendly
            map("bhai", "🤝", "❤️");
            map("dost", "🤝", "😊");
            map("yaari", "🤗", "❤️");

            // Surprise / Reaction
            map("arey", "😲", "😯");
            map("arre", "😲", "😯");
            map("kya", "🤔", "😮");

            // Respect / Greeting
            map("namaste", "🙏", "😊");
            map("shukriya", "🙏", "😊");
            map("dhanyavaad", "🙏");

            // Cool / Attitude
            map("attitude", "😎", "🔥");
            map("swag", "😎", "💯");

            // Food / Enjoy
            map("khana", "🍛", "😋");
            map("bhook", "🤤", "🍔");

            // Happiness / Praise
            map("khup chan", "😍", "😄", "👌");
            map("chan", "😊", "👌");
            map("jhakkas", "🔥", "😎", "💯");

            // Laugh / Fun
            map("has", "😂", "😆");
            map("hahaha", "😂", "🤣");

            // Sad / Emotional
            map("dukha", "😢", "😭");
            map("vait", "😔", "☹️");

            // Friendly / Social
            map("mitra", "🤝", "😊");
            map("bhava", "🤝", "🔥");
            map("dada", "😎", "💪");

            // Respect
            map("namaskar", "🙏", "😊");
            map("dhanyawaad", "🙏");

            // Reaction words
            map("kay", "🤔", "😮");
            map("arey", "😲");
            map("kasa", "🤔");

            // Anger / Annoyance
            map("raga", "😡", "😤");
            map("chidla", "😤", "😠");

            // Love / Emotion
            map("prem", "❤️", "🥰");
            map("avdta", "😍");

            // Food / Fun
            map("jevan", "🍛", "😋");
            map("bhook", "🤤");

        // Intelligence: Mapping behaviors/emotions to Category.smileys
        map("happy", "😀", "😃", "😄", "😊", "🙂", "🥰", "😍");
        map("grin", "😁", "😆", "😅");
        map("lol", "😂", "🤣", "😹");
        map("sad", "😭", "😢", "😔", "😟", "😥", "☹️", "🙁", "🫤", "😕", "😿");
        map("cry", "😭", "😢", "🥲", "🥹", "😿");
        map("smile", "😊", "☺️", "🙂");
        map("wink", "😉", "😜", "😏");
        map("kiss", "😘", "😗", "😙", "😚", "💋", "🫦");
        map("love", "😘", "🥰", "😍", "❤️", "💖", "💗", "💓", "💞", "💕", "❣️", "❤️‍🔥");
        map("star", "⭐", "🌟", "✨", "🤩");
        map("party", "🥳", "🎉", "🎊", "🥂", "💥");
        map("cool", "😎", "😏", "🤙🏻", "✨");
        map("sick", "🤢", "🤮", "🤧", "🤒", "🤕", "😷");
        map("nauseated", "🤢", "🤮");
        map("dizzy", "😵", "😵‍💫", "🥴");
        map("hot", "🥵", "🔥");
        map("cold", "🥶", "🧊");
        map("angry", "😠", "😡", "🤬", "😤", "😾");
        map("evil", "😈", "👿");
        map("ghost", "👻");
        map("skull", "💀", "☠️");
        map("robot", "🤖");
        map("alien", "👽", "👾");
        map("clown", "🤡");
        map("poop", "💩");
        map("thinking", "🤔", "🧐", "🤨");
        map("shh", "🤫", "🫢");
        map("hand", "✋🏻", "🤚🏻", "🖐🏻", "🖖🏻", "👋🏻");
        map("ok", "👌🏻", "👍🏻", "✅");
        map("good", "👍🏻", "👏🏻", "🙌🏻");
        map("bad", "👎🏻");
        map("pray", "🙏🏻", "🤲🏻", "🙌🏻");
        map("write", "✍🏻", "📝");
        map("peace", "✌🏻");
        map("rock", "🤘🏻");
        map("heart", "❤️", "🧡", "💛", "💚", "💙", "💜", "🤎", "🖤", "🤍", "💔", "❤️‍🩹");
        map("broken", "💔", "🥀");
        map("fire", "🔥", "💯", "💥");
        map("sleep", "😴", "😪", "💤", "🥱");
        map("surprised", "😲", "😯", "😮", "🤯", "😳", "😱");
        map("scared", "😱", "😨", "😰", "😧", "😦");
        map("nervous", "😬", "😰", "😟");
        map("confused", "🫤", "😕", "🤔");
        map("tongue", "😛", "😝", "😜", "👅", "😋");
        map("yum", "😋", "🤤");
        map("money", "🤑", "💰", "💵", "💸");
        map("halo", "😇");
        map("sun", "🌞", "☀️");
        map("moon", "🌚", "🌝", "🌛", "🌜");
        map("eye", "👁️", "👀");
        map("brain", "🧠", "💡");
        map("strong", "💪🏻", "🦾");
        map("hug", "🫂", "🤗");

        loadLanguageSpecificIntelligence();
    }

    /**
     * Loads mappings from language-specific repositories.
     */
    private void loadLanguageSpecificIntelligence() {
        applyMappings(HindiEmojiRepository.getMappings());
        applyMappings(MarathiEmojiRepository.getMappings());
        applyMappings(EnglishEmojiRepository.getMappings());
    }

    private void applyMappings(Map<String, String[]> sourceMap) {
        for (Map.Entry<String, String[]> entry : sourceMap.entrySet()) {
            map(entry.getKey(), entry.getValue());
        }
    }

    private void map(String word, String... emojis) {
        emojiMap.put(word.toLowerCase(), Arrays.asList(emojis));
    }

    /**
     * Returns a list of emojis based on the typed word.
     */
    public List<String> getEmojiSuggestions(String word) {
        if (word == null || word.isEmpty()) return Collections.emptyList();
        String lowerWord = word.toLowerCase();
        
        List<String> suggestions = new ArrayList<>();
        
        // 1. Check user learned associations first (Personalized AI)
        if (userLearnedEmoji.containsKey(lowerWord)) {
            Map<String, Integer> counts = userLearnedEmoji.get(lowerWord);
            List<Map.Entry<String, Integer>> list = new ArrayList<>(counts.entrySet());
            list.sort((a, b) -> b.getValue().compareTo(a.getValue()));
            for (Map.Entry<String, Integer> entry : list) {
                suggestions.add(entry.getKey());
            }
        }

        // 2. Check base mapping (Built-in Intelligence)
        if (emojiMap.containsKey(lowerWord)) {
            for (String emoji : emojiMap.get(lowerWord)) {
                if (!suggestions.contains(emoji)) {
                    suggestions.add(emoji);
                }
            }
        }

        // 3. Simple contains logic for partial matches (Fuzzy AI)
        if (suggestions.size() < 4) {
            for (Map.Entry<String, List<String>> entry : emojiMap.entrySet()) {
                String key = entry.getKey();
                if (lowerWord.length() > 2 && key.contains(lowerWord) && !key.equals(lowerWord)) {
                    for (String emoji : entry.getValue()) {
                        if (!suggestions.contains(emoji)) {
                            suggestions.add(emoji);
                        }
                    }
                }
                if (suggestions.size() >= 6) break;
            }
        }

        return suggestions;
    }

    /**
     * Learns that a specific emoji was used after a specific word.
     */
    public void learnEmojiUsage(String word, String emoji) {
        if (word == null || word.isEmpty() || emoji == null || !isEmoji(emoji)) return;
        String lowerWord = word.toLowerCase();
        
        Map<String, Integer> counts = userLearnedEmoji.get(lowerWord);
        if (counts == null) {
            counts = new HashMap<>();
            userLearnedEmoji.put(lowerWord, counts);
        }
        counts.put(emoji, counts.getOrDefault(emoji, 0) + 1);
    }

    private boolean isEmoji(String text) {
        if (text == null || text.isEmpty()) return false;
        int type = Character.getType(text.codePointAt(0));
        return type == Character.OTHER_SYMBOL || type == Character.SURROGATE || text.length() > 1;
    }
}

