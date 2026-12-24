package com.laki.keyboard.ai.emoji;

import java.util.HashMap;
import java.util.Map;

/**
 * Hindi language specific emoji mappings with unique native vocabulary.
 */

public class HindiEmojiRepository {

    public static Map<String, String[]> getMappings() {
        Map<String, String[]> map = new HashMap<>();
        
        // --- GREETINGS & RESPECT ---
        map.put("namaste", new String[]{"🙏", "🙇", "😊"});
        map.put("pranam", new String[]{"🙏", "🙇"});
        map.put("shubhkamnaye", new String[]{"💐", "🎉", "✨"});
        map.put("badhai", new String[]{"🎊", "👏", "🎈"});
        map.put("shabash", new String[]{"👏", "🙌", "⭐"});
        map.put("shubho", new String[]{"✨", "🙏"});
        map.put("pranama", new String[]{"🙏"});
        map.put("swagat", new String[]{"🙏", "🏠", "🤝"});
        
        // --- EMOTIONS & SLANG (Native) ---
        map.put("pyaar", new String[]{"❤️", "🥰", "💞"});
        map.put("gussa", new String[]{"😡", "💢", "😤"});
        map.put("sharm", new String[]{"🙈", "😊", "😳"});
        map.put("gazab", new String[]{"🔥", "👌", "😎"});
        map.put("mast", new String[]{"😄", "🔥", "👌"});
        map.put("zindabad", new String[]{"🙌", "🚩", "🔥"});
        map.put("maje", new String[]{"🥳", "😄", "✨"});
        map.put("jashn", new String[]{"🥳", "🎉", "🎊"});
        map.put("hasna", new String[]{"😂", "🤣", "😄"});
        map.put("rona", new String[]{"😢", "😭", "💔"});
        map.put("dar", new String[]{"😱", "😨", "😰"});
        map.put("ghina", new String[]{"🤢", "🤮"});
        map.put("chinta", new String[]{"😟", "😰"});
        map.put("behtareen", new String[]{"👌", "✨", "💯"});
        
        // --- LIFESTYLE & ACTIVITIES ---
        map.put("kasrat", new String[]{"💪", "🏋️", "👟"});
        map.put("daud", new String[]{"🏃", "👟", "🔥"});
        map.put("shiksha", new String[]{"🎓", "📚", "🏫"});
        map.put("yatra", new String[]{"✈️", "🚗", "🌍"});
        map.put("videsh", new String[]{"✈️", "🌍"});
        map.put("sapna", new String[]{"💭", "⭐", "✨"});
        
        // --- FOOD & CULTURE ---
        map.put("chai", new String[]{"☕", "🫖", "🍪"});
        map.put("khana", new String[]{"🍲", "🍛", "😋"});
        map.put("mithai", new String[]{"🍬", "🍭", "😋"});
        map.put("pakode", new String[]{"🥘", "☕", "🌧️"});
        map.put("tyohar", new String[]{"🪔", "✨", "🎉"});
        map.put("diwali", new String[]{"🪔", "🎇", "✨"});
        map.put("holi", new String[]{"🎨", "💦", "🥳"});
        map.put("rakhi", new String[]{"👫", "🎁", "❤️"});
        map.put("mandir", new String[]{"🛕", "🙏"});
        
        // --- PEOPLE ---
        map.put("dost", new String[]{"🤝", "😊", "🫂"});
        map.put("parivar", new String[]{"👨‍👩‍👧‍👦", "🏠", "❤️"});
        map.put("guru", new String[]{"🙏", "📚", "✨"});
        map.put("ladka", new String[]{"👦"});
        map.put("ladki", new String[]{"👧"});
        
        // --- PROFESSIONAL ---
        map.put("naukri", new String[]{"💼", "👨‍💼", "🖥️"});
        map.put("paisa", new String[]{"💰", "💵", "🤑"});
        map.put("vyapar", new String[]{"📈", "🤝"});

        return map;
    }
}

