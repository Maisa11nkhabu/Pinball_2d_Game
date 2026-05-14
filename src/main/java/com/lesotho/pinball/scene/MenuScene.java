package com.lesotho.pinball.scene;

import com.lesotho.pinball.app.AppContext;
import com.lesotho.pinball.fx.ParticleSystem;
import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public final class MenuScene {
    private final AppContext context;

    public MenuScene(AppContext context) {
        this.context = context;
    }

    public Scene createScene() {
        StackPane root = new StackPane();
        Canvas canvas = new Canvas(1280, 820);
        canvas.widthProperty().bind(root.widthProperty());
        canvas.heightProperty().bind(root.heightProperty());
        root.getChildren().add(canvas);

        Text title = new Text("Kingdom Pinball:\nLesotho Legends");
        title.setFont(Font.font("Verdana", 54));
        title.setFill(Color.web("#fff3be"));
        Text subtitle = new Text("A glowing journey across the mountain kingdom");
        subtitle.setFont(Font.font("Verdana", 18));
        subtitle.setFill(Color.web("#9aefff"));

        Button play = sceneButton("Play");
        play.setOnAction(event -> context.setCurrentScene(new MapScene(context).createScene()));
        Button settings = sceneButton("Settings");
        settings.setOnAction(event -> context.setCurrentScene(new SettingsScene(context).createScene()));
        Button exit = sceneButton("Exit");
        exit.setOnAction(event -> context.stage().close());

        VBox menu = new VBox(16, title, subtitle, play, settings, exit);
        menu.setAlignment(Pos.CENTER);
        root.getChildren().add(menu);

        ParticleSystem particles = new ParticleSystem();
        AnimationTimer timer = new AnimationTimer() {
            private long last;
            private double drift;

            @Override
            public void handle(long now) {
                if (last == 0) {
                    last = now;
                    return;
                }
                double delta = Math.min(0.033, (now - last) / 1_000_000_000.0);
                last = now;
                drift += delta;
                particles.burst(220 + Math.sin(drift) * 160, 180 + Math.cos(drift * 0.6) * 90, Color.web("#f8d86d"), 1, 18);
                particles.update(delta);
                render(canvas.getGraphicsContext2D(), canvas.getWidth(), canvas.getHeight(), drift, particles);
            }
        };
        timer.start();

        Scene scene = new Scene(root, 1280, 820);
        scene.windowProperty().addListener((obs, oldWindow, newWindow) -> {
            if (newWindow == null) {
                timer.stop();
            }
        });
        context.audioManager().playSceneMusic("menu");
        return scene;
    }

    private Button sceneButton(String label) {
        Button button = new Button(label);
        button.setFont(Font.font("Verdana", 20));
        button.setStyle("-fx-background-color: rgba(14,35,64,0.86); -fx-text-fill: #f5f1d4; -fx-background-radius: 18; -fx-padding: 12 34 12 34; -fx-border-color: rgba(126,252,255,0.55); -fx-border-radius: 18;");
        return button;
    }

    private void render(GraphicsContext graphics, double width, double height, double drift, ParticleSystem particles) {
        graphics.setFill(Color.web("#071019"));
        graphics.fillRect(0, 0, width, height);
        graphics.setFill(Color.web("#102742"));
        graphics.fillOval(-100 + Math.sin(drift * 0.4) * 30, 60, width * 0.6, height * 0.45);
        graphics.setFill(Color.web("#15395e"));
        graphics.fillOval(width * 0.38 + Math.cos(drift * 0.5) * 25, height * 0.08, width * 0.52, height * 0.50);
        graphics.setFill(Color.color(1.0, 0.78, 0.38, 0.22));
        graphics.fillOval(width * 0.46, height * 0.16, 260, 260);
        graphics.setStroke(Color.color(0.65, 0.95, 1.0, 0.45));
        graphics.setLineWidth(7);
        for (int i = 0; i < 8; i++) {
            double y = height * 0.72 - i * 52;
            graphics.strokeArc(120, y, width - 240, 160, 200, 140, javafx.scene.shape.ArcType.OPEN);
        }
        particles.render(graphics);
    }
}
