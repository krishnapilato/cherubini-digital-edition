package com.cherubinivocabulary.view;

import module java.base;
import module javafx.controls;
import javafx.util.Duration;

/**
 * How things move, with the timing and the easing of the web edition (web/src/motion.ts). A
 * node has one movement at a time: a new one takes over from the one still running.
 */
public final class Motion {
    public static final Duration ENTER = Duration.millis(500);
    public static final Duration EXIT = Duration.millis(300);

    private static final Interpolator SOFT = Interpolator.ofSpline(0.37, 0, 0.63, 1);
    private static final Duration CARD_STEP = Duration.millis(70);
    private static final Duration ROW_STEP = Duration.millis(30);
    private static final Duration PILL_STEP = Duration.millis(14);
    private static final double RISE = 20;
    // Still readable at the start, for when an arrow key is held down.
    private static final double FADED = 0.3;

    private Motion() {}

    public static void riseInTurn(List<? extends Node> blocks) {
        inTurn(blocks, CARD_STEP, block -> arrival(block, 0, RISE, 0, ENTER));
    }

    static void riseAsRows(List<? extends Node> rows) {
        inTurn(rows, ROW_STEP, row -> arrival(row, 0, RISE / 2, 0, ENTER));
    }

    public static void growInTurn(List<? extends Node> pills) {
        inTurn(pills, PILL_STEP, pill -> scaling(pill, 0.6, ENTER));
    }

    static void slideIn(Node node, double fromX) {
        play(node, arrival(node, fromX, 0, FADED, Duration.millis(350)));
    }

    /**
     * Brings a node to its place from where another one was in the scene.
     */
    public static void travel(Node node, Bounds origin) {
        var place = node.localToScene(node.getLayoutBounds());
        play(node, arrival(node, origin.getCenterX() - place.getCenterX(), origin.getCenterY() - place.getCenterY(), 1, ENTER));
    }

    static void shrinkIntoPlace(Node node) {
        play(node, scaling(node, 1.4, ENTER));
    }

    static void scrollTo(ScrollPane pane, double position) {
        play(pane, new Timeline(
                new KeyFrame(Duration.ZERO, to(pane.vvalueProperty(), pane.getVvalue())),
                new KeyFrame(ENTER, to(pane.vvalueProperty(), position))));
    }

    static void showFor(Node node, Duration time) {
        var arrival = arrival(node, 0, RISE, 0, ENTER);
        var visit = new SequentialTransition(arrival, new PauseTransition(time), departure(node, 0, RISE / 2));
        visit.setOnFinished(_ -> node.setVisible(false));
        node.setVisible(true);
        play(node, visit);
    }

    static void slideAway(Node node, Runnable onGone) {
        var departure = departure(node, RISE, 0);
        departure.setOnFinished(_ -> onGone.run());
        play(node, departure);
    }

    static void stop(Node node) {
        if (node.getProperties().remove(Motion.class) instanceof Animation running) running.stop();
    }

    private static void inTurn(List<? extends Node> nodes, Duration step, Function<Node, Animation> movement) {
        IntStream.range(0, nodes.size()).forEach(turn -> {
            var node = nodes.get(turn);
            var animation = movement.apply(node);
            animation.setDelay(step.multiply(turn));
            play(node, animation);
        });
    }

    private static Animation arrival(Node node, double x, double y, double opacity, Duration time) {
        node.setTranslateX(x);
        node.setTranslateY(y);
        node.setOpacity(opacity);
        return new Timeline(place(node, Duration.ZERO, x, y, opacity), place(node, time, 0, 0, 1));
    }

    private static Animation departure(Node node, double x, double y) {
        return new Timeline(place(node, Duration.ZERO, 0, 0, 1), place(node, EXIT, x, y, 0));
    }

    private static Animation scaling(Node node, double from, Duration time) {
        node.setScaleX(from);
        node.setScaleY(from);
        return new Timeline(
                new KeyFrame(Duration.ZERO, to(node.scaleXProperty(), from), to(node.scaleYProperty(), from)),
                new KeyFrame(time, to(node.scaleXProperty(), 1), to(node.scaleYProperty(), 1)));
    }

    private static KeyFrame place(Node node, Duration time, double x, double y, double opacity) {
        return new KeyFrame(time, to(node.translateXProperty(), x), to(node.translateYProperty(), y), to(node.opacityProperty(), opacity));
    }

    private static KeyValue to(DoubleProperty property, double value) {
        return new KeyValue(property, value, SOFT);
    }

    private static void play(Node node, Animation animation) {
        stop(node);
        node.getProperties().put(Motion.class, animation);
        animation.play();
    }
}
