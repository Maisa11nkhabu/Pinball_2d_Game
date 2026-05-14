package com.lesotho.pinball.scene;

import com.lesotho.pinball.app.AppContext;
import com.lesotho.pinball.save.GameSettings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public final class SettingsScene {
    private final AppContext context;

    public SettingsScene(AppContext context) {
        this.context = context;
    }

    public Scene createScene() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0a1320, #14253b, #1d385b);");

        GameSettings settings = context.levelManager().getProgress().settings();
        Slider music = slider(settings.musicVolume());
        Slider sfx = slider(settings.sfxVolume());
        CheckBox fullscreen = new CheckBox("Fullscreen");
        fullscreen.setTextFill(Color.web("#f5efcf"));
        fullscreen.setSelected(settings.fullscreen());

        Button save = button("Save");
        save.setOnAction(event -> {
            GameSettings updated = new GameSettings(music.getValue(), sfx.getValue(), fullscreen.isSelected());
            context.levelManager().updateSettings(updated);
            context.saveSystem().saveProgress(context.levelManager().getProgress());
            context.audioManager().applySettings(updated);
            context.stage().setFullScreen(updated.fullscreen());
            context.setCurrentScene(new MenuScene(context).createScene());
        });

        Button back = button("Back");
        back.setOnAction(event -> context.setCurrentScene(new MenuScene(context).createScene()));

        VBox box = new VBox(16,
            title("Settings"),
            label("Music Volume"), music,
            label("SFX Volume"), sfx,
            fullscreen,
            save,
            back
        );
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(24));
        box.setMaxWidth(420);
        box.setStyle("-fx-background-color: rgba(7,18,33,0.84); -fx-background-radius: 24; -fx-border-color: rgba(255,226,122,0.35); -fx-border-radius: 24;");
        root.getChildren().add(box);
        return new Scene(root, 1280, 820);
    }

    private Text title(String value) {
        Text text = new Text(value);
        text.setFont(Font.font("Verdana", 38));
        text.setFill(Color.web("#f8f4d3"));
        return text;
    }

    private Label label(String value) {
        Label label = new Label(value);
        label.setTextFill(Color.web("#bcecff"));
        label.setFont(Font.font("Verdana", 17));
        return label;
    }

    private Slider slider(double value) {
        Slider slider = new Slider(0, 1, value);
        slider.setPrefWidth(260);
        return slider;
    }

    private Button button(String label) {
        Button button = new Button(label);
        button.setFont(Font.font("Verdana", 18));
        button.setStyle("-fx-background-color: rgba(15,44,73,0.95); -fx-text-fill: #fffbe0; -fx-background-radius: 18; -fx-padding: 10 22 10 22;");
        return button;
    }
}
