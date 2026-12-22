package com.cherubinivocabulary.view;

import javafx.scene.control.Label;
import javafx.util.Duration;

public final class Toast {
    private static final Duration READING_TIME = Duration.seconds(2.6);

    private Toast() {}

    public static void show(Label toast, String message) {
        toast.setText(message);
        Motion.showFor(toast, READING_TIME);
    }
}
