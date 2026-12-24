package com.laki.keyboard.ai.dictionaries.ngram;

/**
 * Data provider for English language phrases.
 * Isolated from Indic data to maintain linguistic separation.
 */
public class EnglishPhraseData extends BasePhraseData {

    public EnglishPhraseData() {
        loadData();
    }

    private void loadData() {
        // --- Bigrams ---
        addBigram("i", "am", "will", "have", "can", "just", "think", "dont", "need", "was", "know", "believe", "wish");
        addBigram("you", "are", "have", "can", "will", "should", "know", "did", "want", "look", "seem");
        addBigram("we", "are", "have", "can", "will", "need", "should", "must", "could");
        addBigram("they", "are", "have", "will", "were", "seem", "look");
        addBigram("he", "is", "has", "will", "was", "said", "looks");
        addBigram("she", "is", "has", "will", "was", "said", "looks");
        addBigram("it", "is", "was", "will", "has", "seems", "works", "looks");

        addBigram("good", "morning", "night", "evening", "luck", "job", "to", "one", "idea", "work", "afternoon");
        addBigram("how", "are", "is", "was", "about", "to", "much", "many", "can", "life");
        addBigram("what", "is", "are", "was", "about", "happened", "next", "to", "do", "else", "new");
        addBigram("where", "are", "is", "was", "did", "to", "were", "have");
        addBigram("when", "are", "is", "will", "did", "can", "was", "you");
        addBigram("why", "are", "is", "did", "not", "do", "would");
        addBigram("can", "you", "i", "we", "be", "do", "send", "find");
        addBigram("will", "you", "be", "have", "do", "it", "inform", "come");
        addBigram("should", "i", "we", "you", "be", "do", "have");
        addBigram("let", "me", "us", "them", "it", "go", "know", "be");
        addBigram("do", "you", "it", "not", "that", "have");
        addBigram("my", "name", "friend", "home", "office", "car", "phone", "dear");
        addBigram("all", "the", "best", "good", "right", "of", "clear");

        addBigram("thank", "you", "god", "fully");
        addBigram("sorry", "for", "i", "about", "to", "babe", "sir");
        addBigram("please", "help", "wait", "check", "call", "send", "let", "find", "share");
        addBigram("take", "care", "it", "this", "a", "my");
        addBigram("keep", "in", "it", "going", "up", "moving", "trying");
        addBigram("have", "a", "been", "done", "to", "no", "it");

        // "bro" predictions
        addBigram("bro", "how", "what", "where", "listen", "can", "will", "did", "you", "come", "check", "see");

        // Contractions & variations
        String[] dontValues = {"know", "think", "want", "have", "care", "need", "worry", "talk", "forget", "tell"};
        addBigram("don't", (Object[]) dontValues);
        addBigram("dont", (Object[]) dontValues);

        String[] imValues = {"fine", "coming", "ready", "here", "busy", "ok", "good", "sure", "waiting"};
        addBigram("i'm", (Object[]) imValues);
        addBigram("im", (Object[]) imValues);

        String[] cantValues = {"wait", "believe", "do", "find", "come", "tell", "hear"};
        addBigram("can't", (Object[]) cantValues);
        addBigram("cant", (Object[]) cantValues);

        String[] itsValues = {"ok", "fine", "good", "nice", "time", "done", "working", "ready", "easy"};
        addBigram("it's", (Object[]) itsValues);
        addBigram("its", (Object[]) itsValues);

        String[] thatsValues = {"good", "great", "true", "fine", "nice", "okay", "it", "all"};
        addBigram("that's", (Object[]) thatsValues);
        addBigram("thats", (Object[]) thatsValues);

        String[] youreValues = {"welcome", "right", "great", "late", "good", "fine", "amazing"};
        addBigram("you're", (Object[]) youreValues);
        addBigram("youre", (Object[]) youreValues);

        String[] letsValues = {"go", "do", "meet", "start", "see", "try", "begin"};
        addBigram("let's", (Object[]) letsValues);
        addBigram("lets", (Object[]) letsValues);

        // --- Trigrams ---
        addTrigram("i", "am", (Object[]) new String[]{"fine", "okay", "busy", "coming", "ready", "here", "sorry", "waiting", "sure", "ok", "not", "doing"});
        addTrigram("i", "will", "call", "come", "check", "try", "be", "do", "inform", "send", "tell");
        addTrigram("i", "have", "done", "seen", "completed", "reached", "no", "already", "been", "sent");
        addTrigram("i", "dont", (Object[]) dontValues);
        addTrigram("i", "don't", (Object[]) dontValues);
        addTrigram("i", "cant", (Object[]) cantValues);
        addTrigram("i", "can't", (Object[]) cantValues);

        addTrigram("i", "think", "so", "it", "you", "that", "we", "not");
        addTrigram("how", "are", "you", "things", "you_doing");
        addTrigram("what", "are", "you", "we", "doing", "you_up_to");
        addTrigram("can", "you", "help", "tell", "send", "check", "please", "call", "see");
        addTrigram("let", "me", "know", "check", "see", "try", "go", "help");
        addTrigram("thank", "you", "so", "very", "for", "much", "ma'am", "sir");
        addTrigram("good", "morning", "sir", "everyone", "all", "friends", "dear", "ma'am");
        addTrigram("good", "night", "take", "sweet", "dreams", "all");
        addTrigram("see", "you", "soon", "later", "again", "tomorrow");
        addTrigram("take", "care", "of", "bro", "yourself");
        addTrigram("keep", "in", "touch");
        addTrigram("do", "you", "know", "want", "need", "think", "have", "remember", "like");
        addTrigram("have", "a", "good", "nice", "great", "wonderful", "look", "safe");
        addTrigram("all", "the", "best", "way", "time", "very", "right");

        addTrigram("are", "you", "free", "busy", "coming", "there", "okay", "ready");
        addTrigram("where", "are", "you", "we", "they", "you_now");
        addTrigram("what", "do", "you", "we", "they", "you_mean");
        addTrigram("i", "need", "help", "you", "this", "that", "to");
        addTrigram("i", "want", "to", "you", "this", "that");
        addTrigram("can", "i", "call", "come", "ask", "know", "join");
        addTrigram("will", "you", "come", "help", "join", "be", "do");

        addTrigram("let", "me", "check", "this", "it", "and", "once");
        addTrigram("i", "will", "call", "you", "later", "now", "back");
        addTrigram("call", "me", "when", "later", "once", "back");

        addTrigram("on", "the", "way", "home", "there", "now");
        addTrigram("reached", "home", "safely", "now");
        addTrigram("running", "late", "sorry", "today");

        addTrigram("see", "you", "soon", "bro", "friend");
        addTrigram("talk", "to", "you", "later", "soon");

        addTrigram("good", "job", "bro", "man", "team");
        addTrigram("well", "done", "bro", "great");

        addTrigram("no", "issues", "bro", "ok", "fine");
        addTrigram("no", "worries", "bro", "ok");

        addTrigram("give", "me", "time", "a_call", "details");
        addTrigram("send", "me", "details", "location", "file", "number");
        addTrigram("how", "is", "it", "everything", "your", "day", "life");

        addTrigram("i", "was", "thinking", "going", "there", "busy", "waiting");
        addTrigram("don't", "forget", "to", "it", "me", "the");
        addTrigram("dont", "forget", "to", "it", "me", "the");
        addTrigram("looking", "forward", "good", "nice", "for");
        addTrigram("thanks", "for", "everything", "the", "your", "help");
        addTrigram("i", "am", "so", "happy", "sorry", "excited", "tired", "glad");
        addTrigram("tell", "me", "something", "more", "about", "everything");
        addTrigram("let", "me", "know", "if", "when", "how");

        addTrigram("good", "to", "see", "hear", "know");
        addTrigram("nice", "to", "meet", "see", "hear");
        addTrigram("it", "was", "good", "great", "nice", "fun", "amazing", "wonderful");
        addTrigram("let", "us", "go", "know", "see", "start");
        addTrigram("i", "hope", "you", "so", "to", "all");

        addTrigram("bye", "bye", "take", "care");
        addBigram("ok", "bro", "thanks", "done", "ji", "bye", "sir");
        addBigram("yes", "bro", "sure", "okay", "sir", "ji");
        addBigram("no", "problem", "worry", "thanks");
        addBigram("hello", "bro", "sir", "hi", "ji");
        addBigram("hi", "bro", "there");

        addBigram("are", "you", "we", "they");
        addBigram("is", "it", "this", "he", "she");
        addBigram("this", "is", "was", "has");
        addBigram("that", "is", "was", "has");

        addTrigram("are", "you", "okay", "there", "ready", "coming");
        addTrigram("is", "it", "working", "done", "ready", "good");
        addTrigram("this", "is", "good", "done", "great", "nice");
        addTrigram("that", "is", "true", "good", "fine", "great");
        addTrigram("no", "problem", "bro", "yaar", "sir");
        addTrigram("ok", "bro", "done", "bye", "thik");
        addTrigram("yes", "bro", "coming", "done");
        addTrigram("hello", "bro", "what");
        addTrigram("hi", "bro", "how");
    }
}

