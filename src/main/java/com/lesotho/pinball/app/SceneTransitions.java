package com.lesotho.pinball.app;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.scene.Parent;
import javafx.util.Duration;

public final class SceneTransitions {
    private SceneTransitions() {
    }

    public static void apply(Parent root, boolean instant) {
        if (instant) {
            root.setOpacity(1.0);
            root.setScaleX(1.0);
            root.setScaleY(1.0);
            return;
        }

        root.setOpacity(0.0);
        root.setScaleX(0.97);
        root.setScaleY(0.97);

        FadeTransition fade = new FadeTransition(Duration.millis(320), root);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();

        ScaleTransition scale = new ScaleTransition(Duration.millis(320), root);
        scale.setFromX(0.97);
        scale.setFromY(0.97);
        scale.setToX(1.0);
        scale.setToY(1.0);
        scale.play();
    }
}
