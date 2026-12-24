package com.laki.keyboard.ai.loaders;

import java.util.Map;

/**
 * Interface for different dictionary sources (Built-in, User, Community).
 */
public interface DictionarySource {
    Map<String, Long> getUnigrams();
    String getName();
}


