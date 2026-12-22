package com.cherubinivocabulary.view;

import module java.base;
import module javafx.controls;
import com.cherubinivocabulary.Lemma;
import com.cherubinivocabulary.Search;
import javafx.scene.control.Label;

/**
 * The open entry: its number, its lemma and its definition, with the matches marked and the
 * current occurrence followed.
 */
public final class EntryView {
    public static final int NO_OCCURRENCE = -1;
    private static final long NO_ENTRY = -1;
    private static final double SLIDE = 28;

    private final DefinitionText definition = new DefinitionText();
    private final ScrollPane definitionPane;
    private final Node page;
    private final Label number;
    private final TextFlow title;
    private final Label occurrenceLabel;
    private final List<Button> occurrenceButtons;
    private long openId = NO_ENTRY;
    private int occurrence = NO_OCCURRENCE;

    public EntryView(Node page, ScrollPane definitionPane, Label number, TextFlow title, Label occurrenceLabel, List<Button> occurrenceButtons) {
        this.page = page;
        this.definitionPane = definitionPane;
        this.number = number;
        this.title = title;
        this.occurrenceLabel = occurrenceLabel;
        this.occurrenceButtons = occurrenceButtons;
        definitionPane.setContent(definition);
    }

    public int currentOccurrence() {
        return occurrence;
    }

    public void clear() {
        openId = NO_ENTRY;
        occurrence = NO_OCCURRENCE;
        number.setText("");
        title.getChildren().setAll(new Text("Nessuna voce"));
        definition.show("", List.of(), NO_OCCURRENCE);
        occurrenceLabel.setText("");
    }

    public void show(Lemma lemma, List<Search.Range> lemmaMatches, List<Search.Range> definitionMatches) {
        number.setText("N° " + lemma.id() + " · lettera " + lemma.initial());
        title.getChildren().setAll(Highlight.texts(lemma.lemma(), lemmaMatches));
        showDefinition(lemma, definitionMatches, NO_OCCURRENCE);
        if (lemma.id() != openId) Motion.slideIn(page, lemma.id() < openId ? -SLIDE : SLIDE);
        openId = lemma.id();
    }

    public void showDefinition(Lemma lemma, List<Search.Range> ranges, int current) {
        occurrence = current;
        definition.show(lemma.definition(), ranges, current);
        occurrenceLabel.setText(occurrenceText(ranges.size()));
        occurrenceButtons.forEach(button -> button.setDisable(ranges.isEmpty()));
        if (current == NO_OCCURRENCE) backToTop();
        else followOccurrence();
    }

    private void backToTop() {
        Motion.stop(definitionPane);
        definitionPane.setVvalue(0);
    }

    private void followOccurrence() {
        definitionPane.applyCss();
        definitionPane.layout();
        var mark = definition.markOfCurrent();
        var viewHeight = definitionPane.getViewportBounds().getHeight();
        var hidden = definition.getHeight() - viewHeight;
        var top = definitionPane.getVvalue() * hidden;
        var bounds = mark.getLayoutBounds();
        if (hidden > 0 && (bounds.getMinY() < top || bounds.getMaxY() > top + viewHeight))
            Motion.scrollTo(definitionPane, Math.clamp((bounds.getMinY() - viewHeight / 3) / hidden, 0, 1));
        Motion.shrinkIntoPlace(mark);
    }

    private String occurrenceText(int count) {
        if (count == 0) return "Nessuna occorrenza";
        return occurrence < 0 ? Ui.quantity(count, "occorrenza", "occorrenze") : "Occorrenza " + (occurrence + 1) + " di " + count;
    }
}
