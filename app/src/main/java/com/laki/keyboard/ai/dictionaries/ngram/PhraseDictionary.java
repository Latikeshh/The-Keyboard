package com.laki.keyboard.ai.dictionaries.ngram;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Handles next-word predictions using Bigrams and Trigrams.
 * Support for English, Hindi (Hinglish), and Marathi with a Multilingual core.
 * Roman script only for Hindi/Marathi. Standard English for English.
 * Automatically handles common English typing without apostrophes (e.g., "dont").
 * No duplicate keys or duplicate values.
 */
public class PhraseDictionary {
    private static Map<String, String[]> phrases;

    public static Map<String, String[]> getPhrases() {
        if (phrases == null) {
            phrases = new HashMap<>();

            // =========================
            // MULTILINGUAL / SHARED ROOTS
            // =========================

            addPhrase("bhai_call", "kar", "karna");
            addPhrase("bhai_wait", "kar", "thoda");

            addPhrase("bro_kya", "scene", "kar", "chal");
            addPhrase("bro_aa", "ja", "jaldi");

            addPhrase("bhava_call", "kar");
            addPhrase("bhava_thamb", "zara");

            addPhrase("kya_bro", "scene", "hai");
            addPhrase("kay_bro", "chalalay");

            addPhrase("ok_bhai", "done", "samajh");
            addPhrase("ok_bhava", "done");

            addPhrase("done_bhai", "ho_gaya");
            addPhrase("done_bhava", "jhala");

            addPhrase("shubh", "ratri", "sakal", "prabhat", "sandhyakal", "deepavali", "vivah");
            addPhrase("dhanyavad", "khup", "mitra", "sir", "tumcha", "bhai", "ji");
            addPhrase("namaste", "ji", "sir", "kaka", "ma'am");
            addPhrase("om", "namah", "shanti", "sai");
            addPhrase("anand", "aahe", "zala", "bhayo", "hua");
            addPhrase("prem", "aahe", "karto", "zala");
            addPhrase("shubhechha", "khup", "sarvanna", "mitra");
            addPhrase("krupaya", "madat", "laksh", "help");
            addPhrase("swagat", "aahe", "hoga", "zala");

            // Unified "theek" / "thik"
            String[] theekValues = new String[]{"hai", "ahe", "hu", "tha", "chalel", "chala", "ok", "na", "bhai"};
            addPhrase("theek", theekValues);
            addPhrase("thik", theekValues);

            // =========================
            // ENGLISH - COMMON (With Shorthand/No Apostrophe Support)
            // =========================
            addPhrase("i", "am", "will", "have", "can", "just", "think", "dont", "need", "was", "know", "believe", "wish");
            addPhrase("you", "are", "have", "can", "will", "should", "know", "did", "want", "look", "seem");
            addPhrase("we", "are", "have", "can", "will", "need", "should", "must", "could");
            addPhrase("they", "are", "have", "will", "were", "seem", "look");
            addPhrase("he", "is", "has", "will", "was", "said", "looks");
            addPhrase("she", "is", "has", "will", "was", "said", "looks");
            addPhrase("it", "is", "was", "will", "has", "seems", "works", "looks");

            addPhrase("good", "morning", "night", "evening", "luck", "job", "to", "one", "idea", "work", "afternoon");
            addPhrase("how", "are", "is", "was", "about", "to", "much", "many", "can", "life");
            addPhrase("what", "is", "are", "was", "about", "happened", "next", "to", "do", "else", "new");
            addPhrase("where", "are", "is", "was", "did", "to", "were", "have");
            addPhrase("when", "are", "is", "will", "did", "can", "was", "you");
            addPhrase("why", "are", "is", "did", "not", "do", "would");
            addPhrase("can", "you", "i", "we", "be", "do", "send", "find");
            addPhrase("will", "you", "be", "have", "do", "it", "inform", "come");
            addPhrase("should", "i", "we", "you", "be", "do", "have");
            addPhrase("let", "me", "us", "them", "it", "go", "know", "be");
            addPhrase("do", "you", "it", "not", "that", "have");
            addPhrase("my", "name", "friend", "home", "office", "car", "phone", "dear");
            addPhrase("all", "the", "best", "good", "right", "of", "clear");

            addPhrase("thank", "you", "god", "fully");
            addPhrase("sorry", "for", "i", "about", "to", "babe", "sir");
            addPhrase("please", "help", "wait", "check", "call", "send", "let", "find", "share");
            addPhrase("take", "care", "it", "this", "a", "my");
            addPhrase("keep", "in", "it", "going", "up", "moving", "trying");
            addPhrase("have", "a", "been", "done", "to", "no", "it");

            addPhrase("i_am", "fine", "okay", "busy", "coming", "ready", "here", "sorry", "waiting", "sure", "ok", "not", "doing");
            addPhrase("i_will", "call", "come", "check", "try", "be", "do", "inform", "send", "tell");
            addPhrase("i_have", "done", "seen", "completed", "reached", "no", "already", "been", "sent");
            
            String[] dontValues = new String[]{"know", "think", "want", "have", "care", "need", "worry", "talk", "forget", "tell"};
            addPhrase("don't", dontValues);
            addPhrase("dont", dontValues);
            addPhrase("i_dont", dontValues);
            addPhrase("i_don't", dontValues);

            String[] imValues = new String[]{"fine", "coming", "ready", "here", "busy", "ok", "good", "sure", "waiting"};
            addPhrase("i'm", imValues);
            addPhrase("im", imValues);

            String[] cantValues = new String[]{"wait", "believe", "do", "find", "come", "tell", "hear"};
            addPhrase("can't", cantValues);
            addPhrase("cant", cantValues);
            addPhrase("i_cant", cantValues);
            addPhrase("i_can't", cantValues);

            String[] itsValues = new String[]{"ok", "fine", "good", "nice", "time", "done", "working", "ready", "easy"};
            addPhrase("it's", itsValues);
            addPhrase("its", itsValues);

            String[] thatsValues = new String[]{"good", "great", "true", "fine", "nice", "okay", "it", "all"};
            addPhrase("that's", thatsValues);
            addPhrase("thats", thatsValues);

            String[] youreValues = new String[]{"welcome", "right", "great", "late", "good", "fine", "amazing"};
            addPhrase("you're", youreValues);
            addPhrase("youre", youreValues);

            String[] letsValues = new String[]{"go", "do", "meet", "start", "see", "try", "begin"};
            addPhrase("let's", letsValues);
            addPhrase("lets", letsValues);

            addPhrase("i_think", "so", "it", "you", "that", "we", "not");
            addPhrase("how_are", "you", "things", "you_doing");
            addPhrase("what_are", "you", "we", "doing", "you_up_to");
            addPhrase("can_you", "help", "tell", "send", "check", "please", "call", "see");
            addPhrase("let_me", "know", "check", "see", "try", "go", "help");
            addPhrase("thank_you", "so", "very", "for", "much", "ma'am", "sir");
            addPhrase("good_morning", "sir", "everyone", "all", "friends", "dear", "ma'am");
            addPhrase("good_night", "take", "sweet", "dreams", "all");
            addPhrase("see_you", "soon", "later", "again", "tomorrow");
            addPhrase("take_care", "of", "bro", "yourself");
            addPhrase("keep_in", "touch");
            addPhrase("do_you", "know", "want", "need", "think", "have", "remember", "like");
            addPhrase("have_a", "good", "nice", "great", "wonderful", "look", "safe");
            addPhrase("all_the", "best", "way", "time", "very", "right");

            addPhrase("are_you", "free", "busy", "coming", "there", "okay", "ready");
            addPhrase("where_are", "you", "we", "they", "you_now");
            addPhrase("what_do", "you", "we", "they", "you_mean");
            addPhrase("i_need", "help", "you", "this", "that", "to");
            addPhrase("i_want", "to", "you", "this", "that");
            addPhrase("can_i", "call", "come", "ask", "know", "join");
            addPhrase("will_you", "come", "help", "join", "be", "do");

            addPhrase("let_me_check", "this", "it", "and", "once");
            addPhrase("i_will_call", "you", "later", "now", "back");
            addPhrase("call_me", "when", "later", "once", "back");

            addPhrase("on_the_way", "home", "there", "now");
            addPhrase("reached_home", "safely", "now");
            addPhrase("running_late", "sorry", "today");

            addPhrase("see_you_soon", "bro", "friend");
            addPhrase("talk_to_you", "later", "soon");

            addPhrase("good_job", "bro", "man", "team");
            addPhrase("well_done", "bro", "great");

            addPhrase("no_issues", "bro", "ok", "fine");
            addPhrase("no_worries", "bro", "ok");

            addPhrase("give_me", "time", "a_call", "details");
            addPhrase("send_me", "details", "location", "file", "number");
            addPhrase("how's", "it", "everything", "your", "day", "life");

            addPhrase("i_was", "thinking", "going", "there", "busy", "waiting");
            addPhrase("don't_forget", "to", "it", "me", "the");
            addPhrase("looking", "forward", "good", "nice", "for");
            addPhrase("thanks_for", "everything", "the", "your", "help");
            addPhrase("i_am_so", "happy", "sorry", "excited", "tired", "glad");
            addPhrase("tell_me", "something", "more", "about", "everything");
            addPhrase("let_me_know", "if", "when", "how");

            // =========================
            // HINGLISH / HINDI
            // =========================

            addPhrase("kya_scene", "hai", "chal", "bhai");
            addPhrase("scene_kya", "hai", "chal", "bhai");

            addPhrase("kya_kar_raha", "hai", "hu", "tha");
            addPhrase("kya_kar_rha", "hai", "hu");

            addPhrase("kidhar", "hai", "ho", "gya", "chal");

            addPhrase("aa_ja", "bhai", "jaldi", "idhar");
            addPhrase("aaja", "bhai", "jaldi");

            addPhrase("chal_bhai", "nikalte", "karte", "chalte");
            addPhrase("chal_yaar", "nikalte", "karte");

            addPhrase("ruk_ja", "bhai", "thoda", "ek_min");
            addPhrase("ruk_jara", "bhai");

            addPhrase("abhi_ata", "hu", "hu_bhai");
            addPhrase("abhi_aata", "hu");

            addPhrase("thoda_wait", "kar", "bhai");
            addPhrase("wait_kar", "bhai", "thoda");

            addPhrase("kya_plan", "hai", "kal", "aaj");
            addPhrase("kal_kya", "plan", "scene");

            addPhrase("mast_hai", "bhai", "scene");
            addPhrase("solid_hai", "bhai");

            addPhrase("jhakkas", "bhai", "hai");
            addPhrase("full_mast", "hai", "bhai");

            addPhrase("kuch_bhi", "bhai", "mat", "bol");
            addPhrase("mat_kar", "bhai", "aisa");

            addPhrase("sach_me", "bhai", "kya");
            addPhrase("sach_bata", "bhai");

            addPhrase("kaam_ho_gaya", "bhai", "kya");
            addPhrase("ho_gaya", "bhai", "kaam");

            addPhrase("abhi_nahi", "bhai", "baad_me");
            addPhrase("baad_me", "karte", "bhai");

            addPhrase("call_kar", "bhai", "baad_me");
            addPhrase("msg_kar", "bhai");

            addPhrase("samajh_gya", "bhai");
            addPhrase("samajh_aaya", "bhai");

            addPhrase("kya", "kar", "hal", "baat", "hua", "chal", "rha", "tha", "raha", "bol", "bola", "hai", "kaam");
            addPhrase("kaise", "ho", "hai", "chal", "diye", "bataya", "hai", "aap");
            addPhrase("kab", "aaoge", "aayega", "hoga", "tak", "se", "kaam");
            addPhrase("kaha", "ho", "hai", "ja", "se", "gaye", "the");
            addPhrase("kyu", "nahi", "kar", "hai", "re", "bol", "bola");
            addPhrase("ab", "kya", "tak", "hi", "baat", "chalo", "karu");
            addPhrase("tum", "ho", "kya", "kab", "kaha", "hi", "kaun");
            addPhrase("main", "hu", "aa", "kar", "bhi", "theek", "nhi");
            addPhrase("mera", "naam", "bhai", "phone", "kaam", "ghar", "nambar");
            addPhrase("tera", "naam", "bhai", "kya", "kaam", "nambar");
            addPhrase("bhai", "kya", "sun", "chal", "kaha", "yaar", "kaise");
            addPhrase("chal", "na", "bhai", "ab", "re", "te", "gyi");
            addPhrase("khana", "khaya", "kha", "liya", "hai", "ki");
            addPhrase("milte", "hai", "hian", "fir", "kal");
            addPhrase("sahi", "hai", "baat", "pakde", "h");
            addPhrase("acha", "hai", "thik", "ok", "ji");
            addPhrase("ghar", "pe", "par", "kb", "se", "hu");
            addPhrase("baat", "karo", "hai", "sun", "btao", "karni");
            addPhrase("sab", "theek", "kuch", "log", "acha", "hai");
            addPhrase("kuch", "nahi", "bolo", "batao", "kaam", "hua");
            addPhrase("sun", "na", "re", "rha", "hai");
            addPhrase("pata", "nahi", "hai", "chala", "krlo");
            addPhrase("thoda", "wait", "kam", "jyada", "ruk", "jao");
            addPhrase("samajh", "gaya", "nhi", "rha", "gya");
            addPhrase("bas", "karo", "re", "itna", "hai", "thoda");
            addPhrase("bhul", "gaya", "gye", "mat", "jana");
            addPhrase("yaad", "hai", "nahi", "dilana", "rkhna");
            addPhrase("mana", "kiya", "tha", "mat", "krna");
            addPhrase("aap", "kaise", "ho", "kya", "kahan", "kab", "kaun", "batao");
            addPhrase("mujhe", "pata", "nhi", "batao", "bhi", "chahiye", "dena", "lagta");
            addPhrase("theek", "hai", "hu", "bhai", "yaar", "ok");

            addPhrase("bahut", "acha", "badhiya", "shukriya", "dhanyavad", "khoob", "mehnat");
            addPhrase("kaam", "ho", "gaya", "kya", "batao", "chal", "rha");
            addPhrase("kal", "milte", "baat", "aana", "sham", "ko");
            addPhrase("jaldi", "aao", "karo", "batana", "milte");
            addPhrase("sab_kuch", "theek", "acha", "sahi");
            addPhrase("ek_baat", "batao", "sun", "kahun");

            addPhrase("kya_kar", "raha", "rhe", "rahe", "diya", "sakte", "hai", "rha");
            addPhrase("kya_hal", "hai", "chaal");
            addPhrase("kaise_ho", "tum", "aap", "bhai", "yaar");
            addPhrase("main_hu", "yaha", "ghar", "theek", "nhi");
            addPhrase("tum_kya", "kar", "bol", "rhe", "socho");
            addPhrase("chal_na", "bhai", "yaar");
            addPhrase("bhai_kya", "kar", "hua", "hal");
            addPhrase("kya_hua", "hai", "re", "tha");
            addPhrase("kyu_nahi", "kar", "rahe", "aya");
            addPhrase("ab_kya", "kar", "karna", "bole");
            addPhrase("main_aa", "raha", "rha", "gyi", "gya");
            addPhrase("aa_raha", "hu", "hai", "tha");
            addPhrase("kar_raha", "hu", "hai", "tha");
            addPhrase("kar_rha", "hu", "hai");
            addPhrase("khana_khaya", "kya", "ki", "nhi");
            addPhrase("milte_hai", "fir", "kal", "sham");
            addPhrase("sahi_hai", "na", "re", "yaar");
            addPhrase("acha_theek", "hai", "ok");
            addPhrase("kya_baat", "hai", "re");
            addPhrase("ghar_pe", "hu", "aa", "jao");
            addPhrase("sab_theek", "hai", "na");
            addPhrase("theek_hai", "bhai", "re", "na");
            addPhrase("kab_tak", "aaoge", "hoga", "chalega");
            addPhrase("nahi_pata", "bhai", "yaar", "mujhe");
            addPhrase("pata_nahi", "bhai", "yaar", "kya");
            addPhrase("samajh_gaya", "bhai", "main", "sab");
            addPhrase("bas_itna", "hi", "tha");
            addPhrase("yaad_hai", "na", "re");
            addPhrase("kya_chal", "raha", "rha", "hai");
            addPhrase("aap_kaise", "ho", "hai");

            // =========================
            // MARATHI
            // =========================

            addPhrase("kay_re", "bhava", "chalalay", "kartos");
            addPhrase("kay_chalay", "bhava", "re");

            addPhrase("kuthe_ahes", "re", "bhava");
            addPhrase("kuthe_gelas", "bhava");

            addPhrase("ye_na", "bhava", "lavkar");
            addPhrase("lavkar_ye", "bhava");

            addPhrase("thamb_zara", "bhava");
            addPhrase("jara_thamb", "bhava");

            addPhrase("kay_plan", "ahe", "udya", "aaj");
            addPhrase("udya_kay", "plan");

            addPhrase("bhari_ahe", "bhava");
            addPhrase("ekdam_bhari", "bhava");

            addPhrase("mast_ahe", "bhava");
            addPhrase("kadak_ahe", "bhava");

            addPhrase("kay_zala", "bhava", "re");
            addPhrase("kay_jhala", "re");

            addPhrase("kaam_jhala", "ka", "bhava");
            addPhrase("jhala_ka", "kaam");

            addPhrase("nantar_bhetu", "bhava");
            addPhrase("mag_bolu", "bhava");

            addPhrase("call_kar", "bhava");
            addPhrase("msg_kar", "bhava");

            addPhrase("mi_yeto", "ata");
            addPhrase("mi_yete", "ata");

            addPhrase("thoda_thamb", "bhava");
            addPhrase("ata_nako", "bhava");

            addPhrase("samajhla", "bhava");
            addPhrase("samajla", "re");

            addPhrase("kasa", "ahes", "kay", "chalalay", "distoy", "bhava");
            addPhrase("kay", "kartos", "chalalay", "aahe", "mhanatoy", "pahije", "zhala", "paahije");
            addPhrase("kuthe", "ahes", "jatoy", "gelas", "aahe", "rahish");
            addPhrase("mi", "ahe", "yetoy", "kar", "pan", "theek", "nighalo");
            addPhrase("tu", "ahes", "kay", "kuthe", "kadhi", "pan");
            addPhrase("apla", "kaam", "group", "bhau", "vishay");
            addPhrase("bara", "ahe", "ahes", "watla", "vattay");
            addPhrase("kiti", "vel", "paise", "vajat", "zala", "baki");
            addPhrase("kaay", "chalalay", "mhanatoy", "karto");
            addPhrase("aaj", "kay", "kaam", "suuti", "lavkar", "plan");
            addPhrase("jevan", "jhal", "ka", "kay", "kar", "jhalay");
            addPhrase("punha", "bhetu", "sang", "bolu");
            addPhrase("tula", "kay", "mahit", "pan", "havay", "paahije", "watla");
            addPhrase("mala", "pan", "sang", "mahit", "havay", "avadla", "aahe");
            addPhrase("bhava", "kay", "kasa", "kuthe", "kaay");
            addPhrase("mitra", "kasa", "ahes", "kay");
            addPhrase("kadhi", "yenar", "bolu", "bhetu", "yenara");
            addPhrase("mazya", "sobat", "shi", "ghari");
            addPhrase("nantar", "bolu", "bhetu", "karu");
            addPhrase("baghu", "natar", "ya", "na");
            addPhrase("udya", "bhetu", "bolu", "milu", "yenar");
            addPhrase("jevlis", "ka");
            addPhrase("jevla", "ka");
            addPhrase("kashala", "havay", "pahije", "bollas");
            addPhrase("bolla", "ka", "hota");
            addPhrase("bhari", "aahe", "distoy", "watla", "distay");
            addPhrase("ekdam", "theek", "ok", "bhari", "kadak");
            addPhrase("kon", "aahe", "boltoy", "gelas");
            addPhrase("ka", "re", "ga", "pan");
            addPhrase("khara", "sang", "ahe", "watla", "boltos");
            addPhrase("ata", "kay", "karto", "nighalo", "ye", "pan");
            addPhrase("nuste", "phatere", "kay", "faltu", "lavkar");
            addPhrase("java", "lagel", "nighalo", "pahije");
            addPhrase("ho", "na", "re", "ga", "mag", "nakki");
            addPhrase("kasla", "bhari", "kaam", "vishay", "nagada");
            addPhrase("nako", "re", "ga", "ata", "mala");
            addPhrase("khup", "chan", "bhari", "mast", "avadla", "dhanyavad");

            addPhrase("sagla", "theek", "okay", "bara", "ahe");
            addPhrase("ajun", "kay", "sang", "bol", "pahije");
            addPhrase("mag", "kay", "mhanto", "chalel", "kadhi");
            addPhrase("nakkich", "ho", "bhava", "karu");
            addPhrase("mi_pan", "theek", "ahe", "mast");
            
            addPhrase("kasa_ahes", "tu", "bhava", "re");
            addPhrase("kay_chalalay", "bhava", "tujha", "re");
            addPhrase("mi_ahe", "ithe", "sobat", "theek");
            addPhrase("tu_kay", "kartos", "mhanatos", "boltos");
            addPhrase("kuthe_ahes", "tu");
            addPhrase("bara_ahe", "mi", "tu");
            addPhrase("chal_re", "bhava", "mitra", "yaar");
            addPhrase("thik_ahe", "chalel", "mag", "bhava");
            addPhrase("aaj_kay", "plan", "special", "kaam");
            addPhrase("kay_kartos", "tu", "re");
            addPhrase("mi_yetoy", "ata", "thamb", "lavkar");
            addPhrase("jevan_jhal", "ka");
            addPhrase("kay_mhanatoy", "bhava", "mitra");
            addPhrase("bhava_kay", "chalalay", "mhanatoy", "vishay");
            addPhrase("kadhi_yenar", "ahes");
            addPhrase("mazya_sobat", "ye", "chal");
            addPhrase("nantar_bolu", "mag");
            addPhrase("udya_bhetu", "mag", "natar");
            addPhrase("jevlis_ka", "ga");
            addPhrase("jevla_ka", "re");
            addPhrase("kay_mhantos", "bhava", "mitra", "re");
            addPhrase("kasa_kay", "bhava", "chalaly", "re");
            addPhrase("lai_bhari", "bhava", "ekdam", "kadak");
            addPhrase("mala_pan", "sang", "mahit", "pahije");
            addPhrase("tula_pan", "pahije", "mahit", "sang");
            addPhrase("kay_bollas", "re", "bhava");
            addPhrase("kay_bollis", "ga");
            addPhrase("khara_sang", "re", "bhava");
            addPhrase("ata_kay", "karto", "yenar");
            addPhrase("kay_jhala", "re", "ga", "tula", "mala");

            // =========================
            // EXTRA SMART COMMON PHRASES
            // =========================
            addPhrase("good_to", "see", "hear", "know");
            addPhrase("nice_to", "meet", "see", "hear");
            addPhrase("it_was", "good", "great", "nice", "fun", "amazing", "wonderful");
            addPhrase("let_us", "go", "know", "see", "start");
            addPhrase("i_hope", "you", "so", "to", "all");

            addPhrase("koi_baat", "nahi", "nhi");
            addPhrase("pakka", "na", "hai", "bhai");
            addPhrase("ek_min", "ruk", "thamb");
            addPhrase("bye_bye", "take", "care");
            addPhrase("mausam", "kaisa", "hai", "acha");

            addPhrase("kay_pahije", "tula", "mala");
            addPhrase("khup_chan", "bhari", "mast");
            addPhrase("shaky", "ahe", "nahiye");
            addPhrase("kasli", "maja", "ahe");
            addPhrase("ghari", "kon", "aahe", "sagale");

            addPhrase("ok", "bro", "thanks", "done", "ji", "bye", "sir");
            addPhrase("yes", "bro", "sure", "okay", "sir", "ji");
            addPhrase("no", "problem", "worry", "thanks", "nhi");
            addPhrase("bro", "what", "listen", "come", "kya", "kasa", "yaar");
            addPhrase("hello", "bro", "sir", "hi", "ji", "kaise");
            addPhrase("hi", "bro", "there", "kaise", "kasa");
            addPhrase("are", "you", "we", "they");
            addPhrase("is", "it", "this", "he", "she");
            addPhrase("this", "is", "was", "has");
            addPhrase("that", "is", "was", "has");

            addPhrase("are_you", "okay", "there", "ready", "coming");
            addPhrase("is_it", "working", "done", "ready", "good");
            addPhrase("this_is", "good", "done", "great", "nice");
            addPhrase("that_is", "true", "good", "fine", "great");
            addPhrase("no_problem", "bro", "yaar", "sir");
            addPhrase("ok_bro", "done", "bye", "thik");
            addPhrase("yes_bro", "coming", "done");
            addPhrase("hello_bro", "what", "kaise", "kasa");
            addPhrase("hi_bro", "how", "kasa", "kaise");
        }
        return phrases;
    }

    /**
     * Helper to add a phrase to the dictionary.
     * Ensures no duplicate values and no duplicate keys in logic.
     */
    private static String normalize(String word) {
        if (word == null) return "";

        return word.toLowerCase()
                .replace("'", "")   // remove apostrophe
                .replace(" ", "")   // remove spaces
                .trim();
    }
    private static void addPhrase(String key, String... values) {
        if (key == null || values == null || values.length == 0) return;

        String cleanKey = normalize(key); // ✅ FIX
        String[] existing = phrases.get(cleanKey);
        Set<String> uniqueValues = new LinkedHashSet<>();

        if (existing != null) {
            uniqueValues.addAll(Arrays.asList(existing));
        }

        for (String val : values) {
            if (val != null && !val.trim().isEmpty()) {
                uniqueValues.add(val.trim());
            }
        }

        phrases.put(cleanKey, uniqueValues.toArray(new String[0]));
    }

    /**
     * Predictive lookup logic
     */

    public static String[] predictNext(String word1, String word2) {
        Map<String, String[]> dict = getPhrases();

        String w1 = normalize(word1); // ✅ FIX
        String w2 = normalize(word2); // ✅ FIX

        // 1. Try Trigram
        if (!w1.isEmpty() && !w2.isEmpty()) {
            String trigramKey = w1 + "_" + w2;
            if (dict.containsKey(trigramKey)) {
                return dict.get(trigramKey);
            }
        }

        // 2. Try Bigram
        if (!w2.isEmpty()) {
            if (dict.containsKey(w2)) {
                return dict.get(w2);
            }
        }

        return new String[0];
    }
}

