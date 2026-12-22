package com.cherubinivocabulary;

import module java.base;
import module java.logging;
// Single-type imports rather than "import module javafx.controls": IntelliJ compiles the tests
// on the classpath, where JavaFX is not a module.
import atlantafx.base.controls.ModalPane;
import com.cherubinivocabulary.view.PrintSelection;
import javafx.application.Platform;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.skin.VirtualFlow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.robot.Robot;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Drives the real window with the JavaFX robot: clicks and key presses go through the same
 * event handling as a user's. The JavaFX headless platform (see the surefire configuration)
 * lets it run without a screen, in CI too.
 */
class InterfaceTest {
    private static final long TIMEOUT_SECONDS = 5;
    private static final long STILL_NANOS = TimeUnit.MILLISECONDS.toNanos(300);
    private static final String FERRO = "ferro";
    private static final String ANELL = "Anèll";
    private static final String LENTE = "lente";
    private static final String BIG_SEARCH = "bigSearch";
    private static final String BAR_SEARCH = "barSearch";
    private static final String RECENT_PANE = "recentPane";

    private Stage stage;
    private Robot robot;

    @BeforeAll
    static void startJavaFx() throws InterruptedException {
        var started = new CountDownLatch(1);
        Platform.startup(started::countDown);
        assertTrue(started.await(TIMEOUT_SECONDS, TimeUnit.SECONDS), "JavaFX did not start");
        // Every test closes its window: JavaFX must keep running for the next one.
        Platform.setImplicitExit(false);
    }

    @BeforeEach
    void openTheWindow() {
        onFx(() -> {
            stage = new Stage();
            stage.setScene(CherubiniApp.scene(new History(new MemoryPreferences()), null));
            stage.show();
            // The headless screen is 1000 × 1000: the whole window must fit on it.
            stage.setX(0);
            stage.setY(0);
            stage.setWidth(1000);
            robot = new Robot();
            return stage;
        });
        waitUntil("the start page is shown", () -> node(LENTE).isVisible());
    }

    @AfterEach
    void closeTheWindow() {
        run(stage::close);
    }

    @Test
    void startsWithoutFocusOnTheSearchSoThePlaceholderIsVisible() {
        assertFalse(onFx(() -> node(BIG_SEARCH).isFocused()));
        assertFalse(onFx(() -> stage.getScene().getFocusOwner() instanceof TextInputControl));
    }

    @Test
    void theFooterShowsTheVersionWrittenByMaven() {
        assertTrue(onFx(() -> node("versionLabel", Label.class).getText()).matches("v\\d+\\.\\d+\\.\\d+"));
    }

    @Test
    void aProblemIsExplainedCalmlyWithTheDetailsFoldedAway() {
        var alert = onFx(() -> Problems.dialog("Qualcosa è andato storto", "Puoi continuare.", new IllegalStateException("Broken entry.")));
        assertEquals("Qualcosa è andato storto", onFx(alert::getHeaderText));
        assertEquals("Puoi continuare.", onFx(alert::getContentText));
        assertFalse(onFx(() -> alert.getDialogPane().isExpanded()));
        assertTrue(onFx(() -> ((TextInputControl) alert.getDialogPane().getExpandableContent()).getText()).contains("Broken entry."));
    }

    @Test
    void clickingOutsideTheSearchTakesTheFocusAway() {
        click(node(BIG_SEARCH));
        waitUntil("the search is focused", () -> node(BIG_SEARCH).isFocused());
        click(onFx(() -> stage.getScene().lookup(".lente-title")));
        waitUntil("the search loses the focus", () -> !node(BIG_SEARCH).isFocused());
    }

    @Test
    void typingSearchesTheDefinitions() {
        search(FERRO);
        assertEquals("Definizioni   97", onFx(() -> node("definitionsTab", ToggleButton.class).getText()));
        assertEquals(ANELL, selectedLemma());
    }

    @Test
    void partsOfAWordAlreadyFindResults() {
        search("tel");
        assertEquals(true, onFx(() -> !lemmaList().getItems().isEmpty()));
    }

    @Test
    void withNoResultsTheListOffersContainedWordsAndTheEntryHidesItsCommands() {
        search("tel");
        click(node("barContained"));
        waitUntil("the offer is shown", () -> stage.getScene().lookup("#containedOffer") != null);
        assertFalse(onFx(() -> node("readingToolbar").isVisible()));
        assertFalse(onFx(() -> node("readingFooter").isVisible()));
        click(node("containedOffer"));
        waitUntil("the results are back", () -> lemmaList().getSelectionModel().getSelectedItem() != null && node("readingToolbar").isVisible());
    }

    @Test
    void aLetterWithASingleEntrySaysLemmaInTheSingular() {
        click(onFx(() -> stage.getScene().getRoot().lookupAll(".pill").stream()
                .filter(pill -> "J".equals(((Button) pill).getText()))
                .findFirst()
                .orElseThrow()));
        waitUntil("the letter J is open", () -> "1 lemma".equals(node("listCount", Label.class).getText()));
    }

    @Test
    void browsesALetterFromTheStartPage() {
        click(onFx(() -> stage.getScene().getRoot().lookupAll(".pill").stream()
                .filter(pill -> "J".equals(((Button) pill).getText()))
                .findFirst()
                .orElseThrow()));
        waitUntil("the letter J is open", () -> "J".equals(node("listTitle", Label.class).getText()));
        assertEquals(1, onFx(() -> lemmaList().getItems().size()));
        assertEquals("Jùre(De)", selectedLemma());
    }

    @Test
    void f3GoesToTheNextOccurrenceAndThenToTheNextEntry() {
        search(FERRO);
        // Anèll has a single occurrence: the first F3 reaches it, the second moves on.
        press(KeyCode.F3);
        assertEquals(ANELL, selectedLemma());
        press(KeyCode.F3);
        waitUntil("the next entry is open", () -> "Bocchètta".equals(lemmaList().getSelectionModel().getSelectedItem().lemma()));
    }

    @Test
    void shiftF3GoesBackToThePreviousOccurrence() {
        search(FERRO);
        run(() -> {
            robot.keyPress(KeyCode.SHIFT);
            robot.keyType(KeyCode.F3);
            robot.keyRelease(KeyCode.SHIFT);
        });
        // From no current occurrence, going back wraps around to the last one, the only one here.
        waitUntil("the occurrence is current", () -> "Occorrenza 1 di 1".equals(node("occurrenceLabel", Label.class).getText()));
        assertEquals(ANELL, selectedLemma());
    }

    @Test
    void theArrowsMoveBetweenEntriesFromAnywhere() {
        search(FERRO);
        click(onFx(() -> stage.getScene().lookup(".lemma-title")));
        press(KeyCode.DOWN);
        waitUntil("the next entry is open", () -> "Bocchètta".equals(lemmaList().getSelectionModel().getSelectedItem().lemma()));
        press(KeyCode.UP);
        waitUntil("the previous entry is open again", () -> ANELL.equals(lemmaList().getSelectionModel().getSelectedItem().lemma()));
    }

    @Test
    void theLastOccurrenceOfALongEntryIsBroughtIntoView() {
        run(() -> stage.setHeight(420));
        search("di");
        run(() -> lemmaList().getSelectionModel().select(lemmaList().getItems().stream()
                .max(Comparator.comparingInt(lemma -> lemma.definition().length()))
                .orElseThrow()));
        run(() -> node("previousOccurrenceButton", Button.class).fire());
        var pane = node("definitionPane", ScrollPane.class);
        var mark = onFx(() -> pane.lookup(".hit-current"));
        waitUntil("the occurrence is in view", () -> pane.getVvalue() > 0
                && pane.localToScene(pane.getLayoutBounds()).contains(mark.localToScene(mark.getLayoutBounds())));
    }

    @Test
    void enterRightAfterTypingStillSavesTheSearch() {
        click(node(BIG_SEARCH));
        type(FERRO);
        press(KeyCode.ENTER);
        waitUntil("the search is saved among the recent ones", () -> node(RECENT_PANE).isVisible());
        // The search itself starts a moment later: closing the window before it would leave it half done.
        waitUntil("the results are shown", () -> lemmaList().getSelectionModel().getSelectedItem() != null);
    }

    @Test
    void escapeClearsTheSearchAndGoesBackToTheStartPage() {
        search(FERRO);
        press(KeyCode.ESCAPE);
        waitUntil("the start page is shown again", () -> node(LENTE).isVisible());
    }

    @Test
    void enterSavesARecentSearchWhichCanBeRemoved() {
        search(FERRO);
        press(KeyCode.ENTER);
        press(KeyCode.ESCAPE);
        waitUntil("the start page shows the recent search", () -> node(LENTE).isVisible() && node(RECENT_PANE).isVisible());
        click(onFx(() -> node(RECENT_PANE).lookup(".chip-remove")));
        waitUntil("the recent search is removed", () -> !node(RECENT_PANE).isVisible());
    }

    @Test
    void thePrintPanelOpensAndCloses() {
        click(onFx(() -> ((Pane) node("lenteActions")).getChildren().stream()
                .filter(child -> child instanceof Button button && "Stampa".equals(button.getText()))
                .findFirst()
                .orElseThrow()));
        waitUntil("the print panel is open", this::printPanelIsOpen);
        click(onFx(() -> node("printPanel").lookup(".button-icon")));
        waitUntil("the print panel is closed", () -> !printPanelIsOpen());
    }

    @Test
    void escapeClosesThePrintPanelAndKeepsTheSearch() {
        search(FERRO);
        click(onFx(() -> node("workspace").lookupAll(".button").stream()
                .filter(child -> child instanceof Button button && "Stampa".equals(button.getText()))
                .findFirst()
                .orElseThrow()));
        waitUntil("the print panel is open", this::printPanelIsOpen);
        press(KeyCode.ESCAPE);
        waitUntil("the print panel is closed", () -> !printPanelIsOpen());
        assertEquals(FERRO, onFx(() -> node(BAR_SEARCH, TextInputControl.class).getText()));
    }

    @Test
    void changingSearchesAndBrowsingKeepsTheInterfaceResponsive() {
        search("a");
        changeSearchAndBrowse("l");
        changeSearchAndBrowse("ll");
        changeSearchAndBrowse(FERRO);
        changeSearchAndBrowse("zzzzzzzz");
        changeSearchAndBrowse("a");
        run(() -> node(BAR_SEARCH, TextInputControl.class).setText(""));
        waitUntil("the start page is shown", () -> node(LENTE).isVisible());
        changeSearchAndBrowse("tel");
        changeSearchAndBrowse(FERRO);
        assertEquals(ANELL, selectedLemma());
    }

    @Test
    void theSearchStopsAtItsMaximumLengthWithoutComplaining() {
        var pasted = "ferro ".repeat(30);
        click(node(BIG_SEARCH));
        // The same path as pasting.
        run(() -> node(BIG_SEARCH, TextInputControl.class).replaceSelection(pasted));
        waitUntil("the bar search has the focus", () -> node(BAR_SEARCH).isFocused());
        type("x");
        assertEquals(pasted.substring(0, Search.MAX_LENGTH), onFx(() -> node(BAR_SEARCH, TextInputControl.class).getText()));
    }

    @Test
    void aNewSearchStartsFromItsFirstResult() {
        search("l");
        // An entry deep in the list that the next search finds too.
        run(() -> {
            var list = lemmaList();
            var deep = IntStream.range(40, list.getItems().size())
                    .filter(index -> list.getItems().get(index).searchableDefinition().contains("ll"))
                    .findFirst().orElseThrow();
            list.getSelectionModel().clearAndSelect(deep);
        });
        run(() -> node(BAR_SEARCH, TextInputControl.class).setText("ll"));
        waitUntil("the results reflect the new query", () -> node("searchSummary", Label.class).getText().startsWith("«ll»"));
        assertEquals(0, onFx(() -> lemmaList().getSelectionModel().getSelectedIndex()));
    }

    @Test
    void scrollingQuicklyThroughTheResultsKeepsTheCellSizesConsistent() {
        var warnings = captureControlWarnings(() -> {
            search("a");
            var flow = onFx(() -> (VirtualFlow<?>) lemmaList().lookup(".virtual-flow"));
            scrollBackAndForth(flow);
        });
        assertEquals(List.of(), warnings);
    }

    @Test
    void changingSearchesKeepsThePrintSelectionAndUpdatesItsCommands() {
        search(FERRO);
        run(() -> node("selectedToPrint", CheckBox.class).fire());
        run(() -> ((Pane) stage.getScene().lookup(".topbar")).getChildren().stream()
                .filter(child -> child instanceof Button button && "Stampa".equals(button.getText()))
                .map(Button.class::cast).findFirst().orElseThrow().fire());
        var modal = node("modal", ModalPane.class);
        waitUntil("the print panel is open", modal::isDisplay);
        var panel = node("printPanel");
        var badge = node("barPrintBadge", Label.class);
        var printList = onFx(() -> (ListView<?>) panel.lookup("#printList"));
        var selectAll = onFx(() -> (Button) panel.lookup("#selectAllFoundButton"));
        run(() -> ((Button) panel.lookup(".button-icon")).fire());
        waitUntil("the print panel is closed", () -> !modal.isDisplay());
        var selected = onFx(() -> printList.getItems().getFirst());
        assertEquals("1", onFx(badge::getText));
        assertFalse(onFx(selectAll::isDisabled));

        run(() -> node(BAR_SEARCH, TextInputControl.class).setText("zzzzzzzz"));
        waitUntil("the search has no results", () -> lemmaList().getItems().isEmpty());
        assertEquals(List.of(selected), onFx(() -> List.copyOf(printList.getItems())));
        assertTrue(onFx(selectAll::isDisabled));

        run(() -> node(BAR_SEARCH, TextInputControl.class).setText(FERRO));
        waitUntil("the results are back", () -> !lemmaList().getItems().isEmpty());
        assertTrue(onFx(() -> node("selectedToPrint", CheckBox.class).isSelected()));
        assertFalse(onFx(selectAll::isDisabled));
        run(() -> ((Button) stage.getScene().lookup(".home")).fire());
        assertTrue(onFx(() -> node(LENTE).isVisible()));
        assertTrue(onFx(selectAll::isDisabled));
        assertEquals(List.of(selected), onFx(() -> List.copyOf(printList.getItems())));
    }

    @Test
    void printSelectionPublishesWholeBatchesAndKeepsControlsInSync() {
        run(() -> {
            var first = Lemma.of(1, "A", "prima voce");
            var second = Lemma.of(2, "B", "seconda voce");
            var list = new ListView<Lemma>();
            var print = new Button();
            var clear = new Button();
            var badge = new Label();
            var selection = new PrintSelection(List.of(first, second), list, new Label(), print, clear, List.of(badge));
            var updates = new ArrayList<List<Lemma>>();
            selection.onChange(() -> {
                assertEquals(selection.chosenLemmas(), list.getItems());
                updates.add(selection.chosenLemmas());
            });
            assertTrue(print.isDisabled());
            assertTrue(clear.isDisabled());
            assertFalse(badge.isVisible());
            assertFalse(badge.isManaged());

            selection.addAll(List.of(second, first, second));
            assertEquals(List.of(List.of(first, second)), updates);
            assertEquals(List.of(first, second), list.getItems());
            assertFalse(print.isDisabled());
            assertFalse(clear.isDisabled());
            assertEquals("2", badge.getText());
            assertTrue(badge.isVisible());
            assertTrue(badge.isManaged());

            selection.addAll(List.of(first, second));
            selection.addAll(List.of());
            assertEquals(1, updates.size());
            selection.toggle(first);
            assertEquals(List.of(second), list.getItems());
            assertEquals("1", badge.getText());
            selection.clear();
            selection.clear();
            assertEquals(List.of(List.of(first, second), List.of(second), List.of()), updates);
            assertTrue(list.getItems().isEmpty());
            assertTrue(print.isDisabled());
            assertTrue(clear.isDisabled());
            assertEquals("0", badge.getText());
            assertFalse(badge.isVisible());
            assertFalse(badge.isManaged());
        });
    }

    private void changeSearchAndBrowse(String term) {
        run(() -> node(BAR_SEARCH, TextInputControl.class).setText(term));
        waitUntil("the results reflect the new query", () -> node("searchSummary", Label.class).getText().startsWith("«" + term + "»"));
        run(() -> lemmaList().getSelectionModel().selectLast());
        run(() -> lemmaList().getSelectionModel().selectFirst());
    }

    private static List<String> captureControlWarnings(Runnable action) {
        var warnings = new ArrayList<String>();
        var handler = new Handler() {
            @Override
            public void publish(LogRecord logRecord) {
                warnings.add(logRecord.getMessage());
            }

            @Override
            public void flush() { }

            @Override
            public void close() { }
        };
        var controls = Logger.getLogger("javafx.scene.control");
        controls.addHandler(handler);
        try {
            action.run();
        } finally {
            controls.removeHandler(handler);
        }
        return warnings;
    }

    private void scrollBackAndForth(VirtualFlow<?> flow) {
        for (var round = 0; round < 10; round++) {
            for (var step = 0; step < 30; step++) run(() -> {
                flow.scrollPixels(1500);
                lemmaList().layout();
            });
            for (var step = 0; step < 30; step++) run(() -> {
                flow.scrollPixels(-1500);
                lemmaList().layout();
            });
        }
    }

    private void search(String text) {
        click(node(BIG_SEARCH));
        type(text);
        waitUntil("the results are shown", () -> node("workspace").isVisible() && lemmaList().getSelectionModel().getSelectedItem() != null);
    }

    private String selectedLemma() {
        return onFx(() -> lemmaList().getSelectionModel().getSelectedItem().lemma());
    }

    @SuppressWarnings("unchecked")
    private ListView<Lemma> lemmaList() {
        return (ListView<Lemma>) node("lemmaList", ListView.class);
    }

    private boolean printPanelIsOpen() {
        return node("modal", ModalPane.class).isDisplay();
    }

    private Node node(String id) {
        return node(id, Node.class);
    }

    private <T extends Node> T node(String id, Class<T> type) {
        return onFx(() -> type.cast(stage.getScene().lookup("#" + id)));
    }

    /**
     * Clicks the centre of the target once it is shown inside the window and its entrance
     * animation is over: on a slow machine two checks in a row can fall between two frames,
     * so the target must stay still for a real stretch of time.
     */
    private void click(Node target) {
        var last = new AtomicReference<Bounds>();
        var stillSince = new AtomicLong();
        waitUntil("the target is shown and stays still", () -> {
            var bounds = target.localToScreen(target.getBoundsInLocal());
            if (!shown(target) || bounds == null || !insideTheWindow(bounds)) return false;
            var now = System.nanoTime();
            if (!bounds.equals(last.getAndSet(bounds))) stillSince.set(now);
            return now - stillSince.get() >= STILL_NANOS;
        });
        run(() -> {
            var bounds = target.localToScreen(target.getBoundsInLocal());
            robot.mouseMove(bounds.getCenterX(), bounds.getCenterY());
            robot.mouseClick(MouseButton.PRIMARY);
        });
    }

    private boolean insideTheWindow(Bounds bounds) {
        return new BoundingBox(stage.getX(), stage.getY(), stage.getWidth(), stage.getHeight()).contains(bounds);
    }

    private static boolean shown(Node node) {
        for (var current = node; current != null; current = current.getParent()) {
            if (!current.isVisible() || current.getOpacity() < 1) return false;
        }
        return true;
    }

    private void type(String text) {
        run(() -> text.chars().forEach(character -> robot.keyType(KeyCode.getKeyCode(Character.toString(Character.toUpperCase(character))))));
    }

    private void press(KeyCode key) {
        run(() -> robot.keyType(key));
    }

    private static void waitUntil(String what, BooleanSupplier condition) {
        var deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT_SECONDS);
        while (!onFx(condition::getAsBoolean)) {
            if (System.nanoTime() > deadline) fail("Not reached in time: " + what);
            LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(20));
        }
    }

    private static void run(Runnable action) {
        onFx(Executors.callable(action));
    }

    /** Runs on the JavaFX thread, which owns the window, and waits for the result. */
    private static <T> T onFx(Callable<T> action) {
        var task = new FutureTask<>(action);
        // Already on the JavaFX thread (inside another onFx), waiting for it would never end.
        if (Platform.isFxApplicationThread()) task.run();
        else Platform.runLater(task);
        try {
            return task.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError(e);
        } catch (ExecutionException | TimeoutException e) {
            throw new AssertionError(e);
        }
    }
}
