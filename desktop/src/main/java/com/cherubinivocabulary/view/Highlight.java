package com.cherubinivocabulary.view;

import module java.base;
import module javafx.graphics;
import com.cherubinivocabulary.Search;

/**
 * Splits a text into the pieces that match a search and the ones between them.
 */
final class Highlight {
    private static final String MATCH = "match";

    private Highlight() {}

    static List<Text> texts(String text, List<Search.Range> ranges) {
        var parts = new ArrayList<Text>();
        var cursor = 0;
        for (var range : ranges) {
            if (range.start() > cursor) parts.add(new Text(text.substring(cursor, range.start())));
            var match = new Text(text.substring(range.start(), range.end()));
            match.getStyleClass().add(MATCH);
            parts.add(match);
            cursor = range.end();
        }
        if (cursor < text.length()) parts.add(new Text(text.substring(cursor)));
        return parts;
    }

    static boolean isMatch(Text part) {
        return part.getStyleClass().contains(MATCH);
    }
}
