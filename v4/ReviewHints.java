package com.luxhome.phiendich;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

final class ReviewHints {
    private static final String[][] WORDS = {
        {"mô","ở đâu"}, {"ni","này"}, {"nớ","đó"}, {"tê","kia"},
        {"răng","tại sao"}, {"rứa","vậy"}, {"chi","gì"}
    };

    // Hints are for the reviewer only. Never rewrite the translation input.
    static String forVietnamese(String original) {
        String text = Normalizer.normalize(original, Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
        StringBuilder hints = new StringBuilder();
        for (String[] word : WORDS) {
            if (Pattern.compile("(?<![\\p{L}\\p{M}])"+word[0]+"(?![\\p{L}\\p{M}])").matcher(text).find()) {
                if (hints.length()>0) hints.append(", ");
                hints.append(word[0]).append(" ≈ ").append(word[1]);
            }
        }
        return hints.length()==0 ? "" : "\nGợi ý tùy ngữ cảnh: "+hints+".";
    }
}
