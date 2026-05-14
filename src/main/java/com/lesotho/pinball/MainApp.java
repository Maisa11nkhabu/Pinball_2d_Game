package com.lesotho.pinball;

import com.lesotho.pinball.app.AppContext;
import com.lesotho.pinball.scene.LoadingScene;
import javafx.application.Application;
import javafx.stage.Stage;

public final class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        AppContext context = new AppContext(stage);
        context.setCurrentScene(new LoadingScene(context).createScene());
        stage.setTitle("Kingdom Pinball: Lesotho Legends");
        stage.setMinWidth(1120);
        stage.setMinHeight(760);
        stage.show();
        stage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
