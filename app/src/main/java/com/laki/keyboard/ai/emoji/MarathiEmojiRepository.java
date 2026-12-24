package com.laki.keyboard.ai.emoji;

import java.util.HashMap;
import java.util.Map;

/**
 * Marathi language specific emoji mappings including common celebratory terms.
 */
public class MarathiEmojiRepository {

    public static Map<String, String[]> getMappings() {
        Map<String, String[]> map = new HashMap<>();
        
        // --- GREETINGS & RESPECT ---
        map.put("namaskar", new String[]{"🙏", "😊"});
        map.put("shubhechha", new String[]{"💐", "✨", "🎉"});
        map.put("abhinandan", new String[]{"👏", "🎊", "🏆"});
        map.put("swagat", new String[]{"🙏", "🏠", "🤝"});
        map.put("dhanyavad", new String[]{"🙏", "😊"});
        
        // --- CELEBRATIONS & EMOTIONS ---
        map.put("anand", new String[]{"🥳", "😄", "✨"});
        map.put("sajara", new String[]{"🥳", "🎉", "🎊"});
        map.put("celebrate", new String[]{"🥳", "🎉", "🎊"});
        map.put("enjoy", new String[]{"🥳", "🍦", "✨"});
        map.put("congrats", new String[]{"👏", "🎊", "🎉"});
        map.put("mubarak", new String[]{"🌙", "🎉", "✨"});
        
        // --- EMOTIONS & SLANG ---
        map.put("prem", new String[]{"❤️", "🥰", "💞"});
        map.put("raag", new String[]{"😡", "😤", "💢"});
        map.put("bhari", new String[]{"🔥", "😎", "💯"});
        map.put("kadak", new String[]{"🔥", "⚡", "🎸"});
        map.put("chan", new String[]{"😊", "👌", "👍"});
        map.put("avadla", new String[]{"😍", "❤️"});
        map.put("lay bhari", new String[]{"🔥", "😎", "💯"});
        
        // --- CULTURE & FESTIVALS ---
        map.put("jevan", new String[]{"🍛", "😋", "🍲"});
        map.put("sann", new String[]{"🪔", "🎆", "✨"});
        map.put("ganpati", new String[]{"🙏", "🐘", "🌺"});
        map.put("pandal", new String[]{"🚩", "🏟️"});
        map.put("diwali", new String[]{"🪔", "🎇"});
        
        // --- PEOPLE ---
        map.put("mitra", new String[]{"🤝", "😊", "🫂"});
        map.put("bhava", new String[]{"🤝", "🔥", "💪"});
        map.put("dada", new String[]{"😎", "💪"});
        map.put("tai", new String[]{"👩", "❤️"});

        return map;
    }
}

