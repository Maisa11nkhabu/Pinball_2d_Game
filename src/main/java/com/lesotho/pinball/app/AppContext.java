package com.lesotho.pinball.app;

import com.lesotho.pinball.audio.AudioManager;
import com.lesotho.pinball.level.LevelManager;
import com.lesotho.pinball.save.SaveSystem;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class AppContext {
    private final Stage stage;
    private final SaveSystem saveSystem;
    private final LevelManager levelManager;
    private final AudioManager audioManager;

    public AppContext(Stage stage) {
        this.stage = stage;
        this.saveSystem = new SaveSystem();
        this.levelManager = new LevelManager(saveSystem.loadProgress());
        this.audioManager = new AudioManager();
        this.audioManager.applySettings(levelManager.getProgress().settings());
    }

    public Stage stage() {
        return stage;
    }

    public SaveSystem saveSystem() {
        return saveSystem;
    }

    public LevelManager levelManager() {
        return levelManager;
    }

    public AudioManager audioManager() {
        return audioManager;
    }

    public void setCurrentScene(Scene scene) {
        Scene previous = stage.getScene();
        stage.setScene(scene);
        SceneTransitions.apply(scene.getRoot(), previous == null);
    }
}
