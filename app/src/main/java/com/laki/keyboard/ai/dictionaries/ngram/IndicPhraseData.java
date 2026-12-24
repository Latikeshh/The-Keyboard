package com.laki.keyboard.ai.dictionaries.ngram;

/**
 * Data provider for Indic languages (Hinglish, Hindi-Roman, Marathi).
 * Optimized for memory and variety using shared value arrays.
 * Contains a massive static dataset for high-quality conversational AI predictions.
 */
public class IndicPhraseData extends BasePhraseData {

    public IndicPhraseData() {
        loadData();
    }

    private void loadData() {
        // =========================
        // HIGH-VARIETY VALUE HUBS (Shared for performance)
        // =========================
        String[] addressing = {"bhai", "bro", "yaar", "bhava", "mitra", "bhau", "re", "ga", "ji", "bhaiya", "dada", "tai", "didi", "dost", "sir", "ma'am", "kaka", "mama", "kaku", "mami", "sona", "babu", "janu", "pyaar", "bacha", "jaan"};
        String[] quality = {"theek", "mast", "bhari", "ok", "done", "kadak", "ekdam", "sahi", "badhiya", "gazab", "lai_bhari", "awesome", "solid", "jhakkas", "shandaar", "zabardast", "ek_number", "vishesh", "bhari_ahe", "kadak_ahe", "top", "perfect"};
        String[] time_relative = {"ata", "nantar", "lavkar", "abhi", "baad_me", "jaldi", "kal", "udya", "aaj", "sham", "sakali", "ratri", "duparti", "sunday", "weekend", "thodya_velat", "ek_min", "turant", "parso", "terva", "thoda_wait", "lagech"};
        String[] action_response_hindi = {"kar", "raha", "rhe", "rahe", "krna", "karu", "karna", "bol", "bata", "de", "le", "mil", "dekh", "sun", "khaya", "piya", "soya", "gaya", "aaya", "nikla", "pahucha", "socha", "likha", "bhej"};
        String[] action_response_marathi = {"kar", "karto", "karnar", "bol", "sang", "de", "ghe", "bhet", "bagh", "aik", "kartos", "karat", "jevla", "pila", "zhopla", "gela", "ala", "nighalo", "pohachlo", "vattay", "aikla", "pathav"};
        String[] place_hub = {"ghar", "ghari", "office", "baher", "bahar", "ithe", "idhar", "waha", "market", "college", "clg", "gym", "station", "bus_stop", "hotel", "rasta", "dukan", "shop", "theatre", "movie"};
        String[] ending_hindi = {"hai", "hu", "tha", "ho", "na", "bhai", "yaar", "ok", "raha", "rha", "thi", "the", "re", "na", "hi", "ji", "hoge"};
        String[] ending_marathi = {"ahe", "aahe", "ho", "na", "bhava", "re", "ga", "ok", "pan", "chalel", "hota", "hote", "hotis", "aahet", "ka", "mag"};
        String[] question_hindi = {"kya", "kyu", "kaise", "kab", "kidhar", "kaun", "kaisa", "kisi", "kitna", "kon", "kiska"};
        String[] question_marathi = {"kay", "kashala", "kasa", "kadhi", "kuthe", "kon", "kasla", "kiti", "konacha", "kaay", "kashasathi"};

        // =========================
        // MULTILINGUAL / HYBRID ROOTS
        // =========================
        addTrigram("bhai", "call", (Object[]) new String[]{"kar", "karna", "krna", "karu", "karto", "karti", "nantar", "lavkar", "baad_me", "jaldi", "atta", "uthav"});
        addTrigram("bro", "kya", "scene");
        addTrigram("bro", "kya", (Object) quality);
        addTrigram("kay", "bro", "chalalay");
        addTrigram("kay", "bro", (Object) quality);
        addTrigram("ok", "bhai", "done", "theek", "mast", "sahi", "chalel", "bhava", "bhau", "milte_hai", "pakka");
        addTrigram("thik", "hai", (Object) addressing);
        addTrigram("bara", "ahe", (Object) addressing);
        addTrigram("chala", "mag", "bhetu", "lavkar", "udya", "ata", "niklu", "yeu", "chala", "ghari");
        addTrigram("kay", "vishesh", "bhava", "re", "mitra", "aaj", "kaay", "sang", "ata", "chalalay");
        addTrigram("good", "night", (Object) addressing);
        addTrigram("good", "morning", (Object) addressing);
        addTrigram("take", "care", (Object) addressing);
        addTrigram("miss", "you", (Object) addressing);
        addTrigram("love", "you", (Object) addressing);
        addTrigram("happy", "birthday", (Object) addressing);
        addTrigram("happy", "anniversary", (Object) addressing);
        addTrigram("ek", "number", "kaam", "bhari", "mast", "kadak", "bhava", "bhai");

        // =========================
        // HINGLISH / HINDI ROMAN
        // =========================
        addTrigram("kya", "kar", (Object) action_response_hindi);
        addTrigram("kya", "hal", (Object) ending_hindi);
        addTrigram("kaise", "ho", (Object) addressing);
        addTrigram("main", "bhi", (Object) quality);
        addTrigram("main", "aa", "raha", "rha", "gyi", "gya", "hu", "tha", "rahi", "nikal_gaya", "pahuch_raha");
        addTrigram("kaha", "ho", (Object) addressing);
        addTrigram("kab", "tak", "aaoge", "hoga", "chalega", "miloge", "pahuchoge", "nikloge", "aayega", "milte_hai");
        addTrigram("kuch", "nahi", "bhai", "yaar", "bol", "hua", "mil_raha", "mil_gaya", "chahiye", "socha", "mila");
        addTrigram("sach", "me", "kya", "yaar", "bhai", "bol_rahe", "gazab", "mast", "bol", "bola");
        addTrigram("mast", "hai", (Object) addressing);
        addTrigram("abhi", "busy", "hu", "tha", "rahega", "nikla", "baher", "baad_me", "clg_me");
        addTrigram("phone", "kar", "bhai", "yaar", "baad_me", "jaldi", "lavkar", "karta_hu", "karo");
        addTrigram("msg", "kar", "bhai", "yaar", "idhar", "baad_me", "whatsapp_pe", "dekh");
        addTrigram("ghar", "pe", "hu", "aa_jao", "milte", "kaun_hai", "pahuche", "pahucha", "aaja", "sab_hai");
        addTrigram("pata", "nahi", "tha", "hai", "mujhe", "kya_hua", "kyu", "kahan_gaya", "chal_raha");
        addTrigram("yaad", "hai", "na", "re", "yaar", "tujhe", "sab", "vo", "sab_kuch", "kal_ka");
        addTrigram("kaam", "ho", "gaya", "kya", "ki_nahi", "samajh", "bhai", "yaar", "paisa", "sab");
        addTrigram("samajh", "gaya", "bhai", "yaar", "sab", "mai", "tujhe", "bilkul", "thik_se");
        addTrigram("kal", "milte", "hai", "fir", "sham_ko", "pakka", "office", "clg", "wahi", "subah");
        addTrigram("jaldi", "aao", "bhai", "yaar", "idhar", "milte", "baher", "ghar", "jaldi");
        addTrigram("kya", "bol", "raha", "rha", "rhe", "rahe", "hai", "tha", "yaar", "bhai", "rahi", "thi");
        addTrigram("theek", "hai", "bhai", "yaar", "re", "chal", "chalega", "samajh", "sab", "milte_hai");
        addTrigram("kyu", "nahi", "aya", "bol", "raha", "rhe", "kara", "diya", "samajh", "bataya");
        addTrigram("acha", "theek", "hai", "ok", "samajh", "gaya", "milte", "chalo", "thik_hai");
        addTrigram("aap", "kaise", "ho", "hai", "batao", "sir", "ma'am", "thik", "sab", "kaha_ho");
        addTrigram("kaisa", "lag", "raha", "rha", "tha", "hai", "yaar", "experience", "food");
        addTrigram("kah", "raha", "hu", "tha", "rahe", "the", "rahi", "thi", "tha_na", "rahi_thi");
        addTrigram("chal", "raha", "hai", "tha", "yaar", "bhai", "ok", "badhiya", "scene");
        addTrigram("mil", "gaya", "bhai", "yaar", "paisa", "sab", "mujhe", "clue", "ghar");
        addTrigram("de", "do", "bhai", "yaar", "mujhe", "jaldi", "paisa", "location", "address");
        addTrigram("kaisa", "chal", "raha", "hai", "tha", "sab", "kaam", "clg", "office");
        addTrigram("kahi", "chalte", "hai", "ghumne", "bahar", "aaj", "kal", "sham_ko");
        addTrigram("socha", "tha", "ki", "milenge", "bolunga", "jayenge", "karenge");

        addBigram("kya", (Object) question_hindi);
        addBigram("kya", (Object) action_response_hindi);
        addBigram("kyu", (Object) action_response_hindi);
        addBigram("kaise", (Object) action_response_hindi);
        addBigram("kidhar", (Object) place_hub);
        addBigram("kaha", (Object) place_hub);
        addBigram("kab", (Object) time_relative);
        addBigram("abhi", (Object) time_relative);
        addBigram("khana", "khaya", "kha", "liya", "ki_nahi", "hai", "tha", "piya", "kha_liya", "kya");
        addBigram("sahi", "hai", "na", "yaar", "bhai", "ekdam", "badhiya", "lag_raha", "bola");
        addBigram("shukriya", "bhai", "yaar", "ji", "sir", "aapka", "bahut", "dil_se");
        addBigram("dhanyavad", "ji", "sir", "aapka", "ma'am", "sabko", "bahut_bahut", "aapla");
        addBigram("sun", "na", "re", "bhai", "yaar", "meri_baat", "meri", "ek_baat", "kya");
        addBigram("chal", "na", "bhai", "yaar", "nikalte", "milte", "ghumne", "bahar", "chalte");
        addBigram("ruk", "ja", "zara", "thoda", "ek_min", "bhai", "yaar", "wahi", "mat_ja");
        addBigram("pakka", "na", "hai", "milega", "miloge", "aayega", "milte_hai", "bol");
        addBigram("bilkul", "sahi", "thik", "waise_hi", "wahi", "mast", "galat");
        addBigram("k", (Object) question_hindi);
        addBigram("ka", (Object) question_hindi);
        addBigram("ky", (Object) question_hindi);

        addBigram("b", (Object) addressing);
        addBigram("bh", (Object) addressing);
        addBigram("bha", (Object) addressing);
        // =========================
        // MARATHI ROMAN
        // =========================
        addTrigram("kay", "kartos", "bhava", "re", "ata", "tu", "mitra", "bhau", "mag", "ghar");
//        addTrigram("kay", "mhanto", "bhava", "re", "mitra", "bhau", "ata", "aaj", "vishesh", "bol");
        addTrigram("kuthe", "ahes", "ata", "tu", "re", "bhava", "ghari", "office", "clg", "baher");
        addTrigram("mi", "yetoy", "ata", "lavkar", "ghari", "baher", "station", "ithe", "5_minat");
        addTrigram("bara", "vattay", "ata", "mala", "tuza", "aikun", "baghun", "bhetun", "pan");
        addTrigram("mazya", "sobat", "ye", "na", "chal", "bol", "bhet", "ghumne", "ghari", "baher");
        addTrigram("tula", "kay", "mahit", "pahije", "paahije", "havay", "vattay", "mahit_ahe", "vatte");
        addTrigram("mala", "pan", "sang", "mahit", "pahije", "havay", "bol", "avadla", "pahije_hota");
        addTrigram("jevla", "ka", "re", "bhava", "yaar", "tu", "ata", "ho", "jevun_ghe", "nhi");
        addTrigram("jevlis", "ka", "ga", "tai", "ata", "nhi", "ho", "ag", "jevun_ghe", "tai");
        addTrigram("kadhi", "bhetu", "mag", "lavkar", "nantar", "udya", "ratri", "sham", "punha", "ata");
        addTrigram("thoda", "thamb", "bhava", "re", "zara", "baher", "ata", "5_min", "zara_thamb");
        addTrigram("ata", "nako", "bhava", "re", "natar", "nantar", "mala", "tula", "pahije", "bolu");
        addTrigram("samajhla", "bhava", "mala", "tula", "re", "sagla", "vishesh", "tuza_bolne", "thik");
        addTrigram("kaam", "jhala", "ka", "bhava", "tujha", "re", "ata", "ho", "jhale", "samajhla");
        addTrigram("bhari", "ahe", (Object) quality);
        addTrigram("mast", "ahe", (Object) quality);
        addTrigram("kadak", "ahe", (Object) quality);
        addTrigram("ekdam", "bhari", (Object) quality);
        addTrigram("kay", "plan", "ahe", "udya", "aaj", "party", "weekend", "weekend_cha", "udya_cha", "udya");
        addTrigram("udya", "kay", "plan", "ahe", "tuza", "special", "bhetu", "bol", "ka");
        addTrigram("ye", "na", "bhava", "lavkar", (Object) place_hub);
        addTrigram("thamb", "zara", "bhava", "re", "zara_thamb", "ata", "mi_yeto", "5_min", "lagech");
        addTrigram("kay", "chalalay", "bhava", "tujha", "re", "bro", "ata", "aaj", "kay_vishesh", "ata");
        addTrigram("tu", "kay", "kartos", "mhanatos", "boltos", "pahije", "karnar", "bol", "ata");
        addTrigram("kuthe", "ahes", "tu", "ata", "re", "mitra", "bhau", "ghari", "baher");
        addTrigram("chal", "re", "bhava", "mitra", "yaar", "kahi", "ata", "niklu", "ye", "bhetu");
        addTrigram("thik", "ahe", "chalel", "mag", "bhava", "yaar", "bol", "karu", "nantar", "chalega");
        addTrigram("aaj", "kay", "plan", "special", "kaam", "ahe", "bol", "vishesh", "kay_kartoy", "aaj");
        addTrigram("kasa", "kay", "bhava", "chalalay", "re", "mitra", "tuza", "ahes", "vishesh", "chalala");
        addTrigram("khara", "sang", "re", "bhava", "tu", "yaar", "neki", "mala", "bol", "aik");
        addTrigram("jevun", "ghe", "ata", "lavkar", "tu", "bhava", "yaar", "jevun_ghya", "jevlas_ka");
        addTrigram("khup", "chan", "mast", "bhari", "distay", "vattay", "aahe", "vatte", "kadak");
        addTrigram("nuste", "phatere", "kay", "faltu", "lavkar", "bhava", "yaar", "boltos", "mhanto");
        addTrigram("atich", "bhari", "mast", "kadak", "chan", "lay", "lay_bhari");
        addTrigram("mala", "vattay", "ki", "he", "te", "ata", "tu", "pan");
        addTrigram("kay", "mhantes", "ga", "tai", "ag", "sakhi", "ata");

        addBigram("kasa", "ahes", "kay", "chalalay", "distoy", (Object) addressing);
        addBigram("bara", "ahe", "ahes", "watla", "vattay", "mi", "tu", "vatte", "sagla", "vattat_ahe", "chalel");
        addBigram("jevan", "jhal", "ka", "kay", "kar", "jhalay", "ata", "ho", "nhi", "jevlas_ka");
        addBigram("ho", "na", "re", "ga", "mag", "nakki", "bhava", "yaar", "bro", "chalel", "karu");
        addBigram("khup", "chan", "bhari", "mast", "avadla", "dhanyavad", "vattay", "bhari_ahe", "vatte");
        addBigram("ajun", "kay", "sang", "bol", "pahije", "vishesh", "chalalay", "vishesh_kay", "sang_na", "bol_na");
        addBigram("apla", "kaam", "group", "bhau", "vishay", "ekdam", "kadak", "vishesh_kay", "ho_gaya");
        addBigram("kashala", "havay", "pahije", "bollas", "paahije", "ata", "mala", "tula", "sangtos");
        addBigram("bolla", "ka", "hota", "re", "bhava", "ata", "mala", "ga", "kahitari", "bhava_re");
        addBigram("ata", "kay", "karto", "nighalo", "ye", "pan", "mhanto", "karnar", "lavkar", "karaycha");
        addBigram("punha", "bhetu", "sang", "bolu", "lavkar", "mag", "udya", "nantar", "bhetnar");
        addBigram("pahije", "mala", "tula", "ata", "nako", "hota", "sarvanna");
        addBigram("sang", "na", "re", "bhava", "yaar", "mala", "tu", "kay");
        addBigram("aik", "na", "re", "bhava", "yaar", "ek_da", "mag");

        // =========================
        // NEW CONVERSATIONAL ADDITIONS
        // =========================
        addTrigram("aai", "kuthe", "ahes", "ahe", "geli", "bol");
        addTrigram("baba", "kuthe", "ahet", "gelat", "bol");
        addTrigram("dada", "kuthe", "ahes", "gelas", "bol");
        addTrigram("tai", "kuthe", "ahes", "gelis", "bol");
        
        addTrigram("ghar", "kab", "aaoge", "aayega", "aayegi", "pahuchoge", "nikloge");
        addTrigram("kha", "liya", "kya", "na", "tune", "aapne", "sabne");
        addTrigram("kya", "hua", "batao", "bhai", "yaar", "kuch_nhi", "kuch_nahi");
        addTrigram("mai", "nikal", "raha", "gya", "rha", "hu", "gyi");
        
        addTrigram("ghari", "kadhi", "yenar", "yeto", "yetos", "ahes", "kadhi_yenar");
        addTrigram("jevun", "jhala", "ka", "na", "ka_re", "का", "झालं_का");
        addTrigram("kay", "jhala", "sang", "bhava", "re", "mala", "tula");
        addTrigram("mi", "nighalo", "ata", "lavkar", "baher", "office_madhun");
        
        addTrigram("missing", "you", "too", "so_much", "bro", "yaar", "sona");
        addTrigram("love", "you", "too", "so_much", "babe", "sona", "bacha");
        
        addBigram("aai", "kuthe", "kay", "jevli", "bolte");
        addBigram("baba", "kuthe", "kay", "jevle", "boltay");
        
        addTrigram("ghar", "pe", "kaun", "aa", "raha", "hai", "tha");
        addTrigram("office", "kab", "jaoge", "jaoge_bhai", "ja_rahe_ho");
        addTrigram("clg", "kab", "hai", "ja_raha_hai", "chala_gaya");

        // =========================
        // NEW KEYS AND VALUES (Safe Insertion)
        // =========================
        addTrigram("bro", "kaha", "pe", "hai", "ho", "milte", "ja_raha");
        addTrigram("bro", "kaise", "ho", "hai", "batao", "chal_raha");
        addTrigram("bro", "kya", "bol", "raha", "hai", "rhe", "rha");
        addTrigram("bro", "bol", "na", "re", "kuch", "hua", "kya");
        
        addBigram("bro", "how", "what", "where", "listen", "can", "will", "did", "you", "come", "check", "see", "kya", "kaha", "kaise", "bol");
        addBigram("bhava", "kay", "kasa", "kuthe", "bol", "sang", "ata", "baher", "ghari", "jevla", "ka");
        addBigram("yaar", "kya", "kaha", "kaise", "bol", "chal", "ruk", "sun", "mat", "kar");
        
        addTrigram("kal", "pakka", "milte", "milenge", "aana", "phone_karta", "msg_kar");
        addTrigram("aaj", "hi", "milte", "bolte", "karte", "milenge", "nikalte");
        addTrigram("zara", "baher", "aaye", "aa", "yeto", "ye", "lavkar");
        
        addBigram("sun", "re", "na", "bhai", "yaar", "ek_baat", "bolu", "meri");
        addBigram("wait", "kar", "zara", "thoda", "5_min", "aa_raha", "aa_rahi");

        // =========================
        // SMART CONVERSATIONAL EXTRAS
        // =========================
        addTrigram("koi", "baat", "nahi", "nhi", "shikayat", "theek_hai", "yaar", "baat_nhi", "pakka");
        addTrigram("pakka", "na", "hai", "bhai", "yaar", "bro", "bhava");
        addTrigram("kay", "pahije", "tula", "mala", "paahije", "ata", "ajun", "tula_kay", "konacha");
        addTrigram("khup", "chan", "bhari", "mast", "vattay", "aahe", "vatte", "distay", "vattat_ahe", "bollas");
        addTrigram("shaky", "ahe", "nahiye", "pan", "kyu", "ka", "ka_nhi", "possible", "ka_bare");
        addTrigram("kasli", "maja", "ahe", "re", "yaar", "bhava", "ata", "ekdam", "mazet_ahe", "maja_ali");
        addTrigram("ghari", "kon", "aahe", "sagale", "kon_kon", "ata", "kaun_hai", "kon_aahe", "ghari_ahe");
        addTrigram("hello", "bro", "bhai", "yaar", "ji", "sir", "kaisa_hai", "kaise_ho", "boliye", "kaise_chal_raha");
        addTrigram("yes", "bro", "bhai", "yaar", "thik_hai", "ok", "done", "bilkul", "waise_hi");
        addTrigram("no", "problem", "bhai", "yaar", "bro", "issue", "nahi_hai", "worries", "tension_nako");
        addTrigram("sorry", "yaar", "bhai", "bro", "shakt_nhi", "bhava", "maafi_chahiye", "bhul_gaya");
        addTrigram("thanks", "yaar", "bhai", "bro", "bhava", "lot", "khup", "for_help", "shukriya");
        addTrigram("congrats", "bro", "bhai", "yaar", "bhava", "khup", "badhiya", "shubhechha");
        addTrigram("happy", "birthday", "bhai", "yaar", "bro", "bhava");
        addTrigram("bye", "bye", "take_care", "bhetu", "nantar", "kal", "udya", "miss_you");
    }
}

