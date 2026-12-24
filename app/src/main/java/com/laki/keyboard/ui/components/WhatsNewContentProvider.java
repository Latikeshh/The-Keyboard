package com.laki.keyboard.ui.components;

import com.laki.keyboard.utils.ui.icon.IconType;
import java.util.ArrayList;
import java.util.List;

/**
 * Centered location to manage "What's New" content updates.
 */
public class WhatsNewContentProvider {

    /**
     * Unique ID for the current update content. 
     * Change this string whenever you want to force the dialog to show 
     * even if the app version hasn't changed.
     */
    public static String getContentId() {
        return "v1.1";
    }

    public static List<WhatsNewRenderer.Feature> getFeatures() {
        List<WhatsNewRenderer.Feature> features = new ArrayList<>();
        
        // Add your new app updates here
        features.add(new WhatsNewRenderer.Feature(
                "Vocabulary Expansion",
                "Over 90,000 new words added to our dictionary for better accuracy and suggestions.",
                IconType.HINT, 0xFF00E676));

        features.add(new WhatsNewRenderer.Feature(
                "Bug Fixes & Stability",
                "Resolved various known bugs and improved overall app stability for a smoother experience.",
                IconType.SETTING, 0xFF2196F3));

        features.add(new WhatsNewRenderer.Feature(
                "Neural Integration",
                "Optimized neural network support for more intelligent and context-aware predictions.",
                IconType.STAR, 0xFFFFD740));

        return features;
    }
}
