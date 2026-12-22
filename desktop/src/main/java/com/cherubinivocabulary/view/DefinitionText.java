package com.cherubinivocabulary.view;

import module java.base;
import module javafx.graphics;
import com.cherubinivocabulary.Search;
import javafx.scene.shape.Path;

/**
 * The text of a definition, with its matches marked behind the words as with a highlighter.
 */
final class DefinitionText extends TextFlow {
    private final Path marks = mark("hit");
    private final Path currentMark = mark("hit-current");
    private List<Search.Range> ranges = List.of();
    private int current;

    DefinitionText() {
        getStyleClass().add("definition");
    }

    void show(String text, List<Search.Range> matches, int currentMatch) {
        ranges = matches;
        current = currentMatch;
        var words = Highlight.texts(text, matches);
        if (current >= 0) words.stream().filter(Highlight::isMatch).skip(current).findFirst().orElseThrow().getStyleClass().add("current");
        getChildren().setAll(Stream.concat(Stream.of(marks, currentMark), words.stream()).toList());
    }

    Path markOfCurrent() {
        return currentMark;
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        marks.getElements().setAll(outline(index -> index != current));
        currentMark.getElements().setAll(outline(index -> index == current));
    }

    private List<PathElement> outline(IntPredicate chosen) {
        return IntStream.range(0, ranges.size())
                .filter(chosen)
                .mapToObj(ranges::get)
                .flatMap(range -> Arrays.stream(getRangeShape(range.start(), range.end(), false)))
                .toList();
    }

    // Unmanaged, so the text flows as if the marks were not there.
    private static Path mark(String style) {
        var path = new Path();
        path.setManaged(false);
        path.getStyleClass().add(style);
        return path;
    }
}
