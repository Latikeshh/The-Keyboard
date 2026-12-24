package com.laki.keyboard.ai.emoji;

import java.util.HashMap;
import java.util.Map;

/**
 * English language specific emoji mappings.
 * Consolidated from Constant, Data, and Advanced repositories.
 */
public class EnglishEmojiRepository {

    public static Map<String, String[]> getMappings() {
        Map<String, String[]> map = new HashMap<>();
        
        // --- BASIC GREETINGS ---
        map.put("hello", new String[]{"👋", "😊"});
        map.put("hi", new String[]{"👋"});
        map.put("welcome", new String[]{"🙏", "🤝", "🏠"});
        map.put("thanks", new String[]{"🙏", "😊"});
        map.put("thankyou", new String[]{"🙏", "😇"});
        map.put("congrats", new String[]{"🎊", "👏", "🎉"});
        map.put("congratulations", new String[]{"🎊", "👏", "🎉", "🥂"});

        // --- EMOTIONS ---
        map.put("love", new String[]{"❤️", "🥰", "😍"});
        map.put("happy", new String[]{"😊", "😄", "✨"});
        map.put("sad", new String[]{"😢", "😔", "☹️"});
        map.put("angry", new String[]{"😡", "😠", "💢"});
        map.put("surprised", new String[]{"😲", "😮", "🤯"});
        map.put("laugh", new String[]{"😂", "🤣", "😄"});
        map.put("excited", new String[]{"🤩", "💥", "🔥"});
        map.put("bored", new String[]{"😑", "🥱"});
        map.put("tired", new String[]{"😫", "😴", "🔋"});
        map.put("blessed", new String[]{"😇", "🙏", "✨"});
        map.put("enjoy", new String[]{"🥳", "🍻", "🍦", "✨"});
        map.put("celebrate", new String[]{"🥳", "🎉", "🎊", "🥂", "💥"});

        // --- LIFESTYLE & ACTIVITIES ---
        map.put("gym", new String[]{"💪", "🏋️", "👟"});
        map.put("running", new String[]{"🏃", "👟", "🔥"});
        map.put("swimming", new String[]{"🏊", "🌊"});
        map.put("cycling", new String[]{"🚴", "🚲"});
        map.put("office", new String[]{"💼", "🖥️", "☕"});
        map.put("college", new String[]{"🎓", "📚", "🏫"});
        map.put("exam", new String[]{"📝", "📖", "😰"});
        map.put("party", new String[]{"🥳", "🍻", "🎉", "💃", "🕺"});
        map.put("travel", new String[]{"✈️", "🚗", "🌍"});
        map.put("beach", new String[]{"🏖️", "🌊", "☀️"});
        map.put("mountain", new String[]{"⛰️", "🏕️", "🌲"});
        map.put("movie", new String[]{"🎬", "🍿", "🎥"});
        map.put("music", new String[]{"🎵", "🎶", "🎧", "🎸"});
        map.put("dance", new String[]{"💃", "🕺", "👯"});
        map.put("photo", new String[]{"📸", "🖼️", "🤳"});
        map.put("shopping", new String[]{"🛍️", "🛒", "💸"});
        map.put("birthday", new String[]{"🎂", "🥳", "🎈", "🎁"});

        // --- PROFESSIONAL ---
        map.put("meeting", new String[]{"🤝", "📅", "👥", "👔"});
        map.put("deadline", new String[]{"⏰", "⏳", "😱", "🔥"});
        map.put("email", new String[]{"📧", "📩", "📥", "✉️"});
        map.put("salary", new String[]{"💰", "💵", "🤑", "🏦"});
        map.put("presentation", new String[]{"📊", "📈", "📉", "📽️"});
        map.put("boss", new String[]{"👨‍💼", "👩‍💼", "💼", "👑"});
        map.put("hustle", new String[]{"💪", "🚀", "🔥", "📈"});

        // --- SLANG & VIBES ---
        map.put("omg", new String[]{"😱", "😲", "🤯"});
        map.put("slay", new String[]{"💅", "🔥", "👑", "✨"});
        map.put("lit", new String[]{"🔥", "💯", "💥"});
        map.put("vibe", new String[]{"✨", "🌈", "🌊"});
        map.put("sus", new String[]{"🤨", "🕵️", "🧐", "🤫"});
        map.put("goat", new String[]{"🐐", "👑", "🏆", "💯"});
        map.put("chill", new String[]{"😎", "🍦", "⛱️"});
        map.put("dope", new String[]{"🔥", "💎", "🚀"});
        map.put("cap", new String[]{"🧢", "🚫", "🤥"});

        // --- NATURE & WEATHER ---
        map.put("sun", new String[]{"☀️", "🌞"});
        map.put("moon", new String[]{"🌙", "🌚"});
        map.put("rain", new String[]{"🌧️", "☔"});
        map.put("snow", new String[]{"❄️", "☃️"});
        map.put("fire", new String[]{"🔥", "💥"});
        map.put("flower", new String[]{"🌸", "🌹", "🌻", "💐"});
        map.put("earth", new String[]{"🌍", "🌎", "🌏"});

        // --- SPORTS ---
        map.put("cricket", new String[]{"🏏", "🥎", "🏆"});
        map.put("football", new String[]{"⚽", "🥅", "👟"});
        map.put("win", new String[]{"🏆", "🥇", "🎉", "🔥"});
        map.put("workout", new String[]{"🏋️", "💪", "🔥", "👟"});

        // --- FOOD & TRAVEL ---
        map.put("pizza", new String[]{"🍕", "😋", "🧀"});
        map.put("burger", new String[]{"🍔", "🍟", "🥤"});
        map.put("breakfast", new String[]{"🍳", "🥞", "☕"});
        map.put("dinner", new String[]{"🍽️", "🍷", "🥘"});
        map.put("flight", new String[]{"✈️", "🛫", "🛬"});
        map.put("traffic", new String[]{"🚗", "🚕", "🚦", "😡"});

        return map;
    }
}

