package com.lesotho.pinball.scene;

import com.lesotho.pinball.app.AppContext;
import com.lesotho.pinball.util.AssetLoader;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;

public final class LoadingScene {
    private final AppContext context;

    public LoadingScene(AppContext context) {
        this.context = context;
    }

    public Scene createScene() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #08111f, #12263e, #1d3a5d);");

        Text title = new Text("KINGDOM PINBALL");
        title.setFill(Color.web("#f8f5ce"));
        title.setFont(Font.font("Verdana", 42));
        Text subtitle = new Text("Preparing Lesotho Legends");
        subtitle.setFill(Color.web("#8de8ff"));
        subtitle.setFont(Font.font("Verdana", 18));
        ProgressBar bar = new ProgressBar(0);
        bar.setPrefWidth(340);

        VBox box = new VBox(18, title, subtitle, bar);
        box.setAlignment(Pos.CENTER);
        root.getChildren().add(box);

        Scene scene = new Scene(root, 1280, 820);
        Timeline timeline = new Timeline(new KeyFrame(Duration.millis(80), event -> {
            bar.setProgress(Math.min(1.0, bar.getProgress() + 0.17));
            AssetLoader.loadImage("/images/map levels.png");
            if (bar.getProgress() >= 1.0) {
                context.setCurrentScene(new MenuScene(context).createScene());
            }
        }));
        timeline.setCycleCount(6);
        timeline.play();
        return scene;
    }
}
