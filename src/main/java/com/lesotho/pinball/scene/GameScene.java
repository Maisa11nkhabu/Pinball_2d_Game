package com.lesotho.pinball.scene;

import com.lesotho.pinball.app.AppContext;
import com.lesotho.pinball.engine.GameEngine;
import com.lesotho.pinball.engine.GameResult;
import com.lesotho.pinball.engine.GameState;
import com.lesotho.pinball.entity.Ball;
import com.lesotho.pinball.entity.BonusZone;
import com.lesotho.pinball.entity.Bumper;
import com.lesotho.pinball.entity.Flipper;
import com.lesotho.pinball.entity.Obstacle;
import com.lesotho.pinball.entity.Target;
import com.lesotho.pinball.entity.Wall;
import com.lesotho.pinball.level.Level;
import com.lesotho.pinball.physics.TableLayout;
import com.lesotho.pinball.util.AssetLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public final class GameScene {
    private static final double LOGICAL_WIDTH = 1280;
    private static final double LOGICAL_HEIGHT = 820;
    private final AppContext context;
    private final Level level;

    public GameScene(AppContext context, Level level) {
        this.context = context;
        this.level = level;
    }

    public Scene createScene() {
        StackPane root = new StackPane();
        Canvas canvas = new Canvas(1280, 820);
        canvas.widthProperty().bind(root.widthProperty());
        canvas.heightProperty().bind(root.heightProperty());
        root.getChildren().add(canvas);

        VBox overlay = new VBox(12);
        overlay.setAlignment(Pos.CENTER);
        overlay.setMouseTransparent(true);
        root.getChildren().add(overlay);

        GameEngine engine = new GameEngine(context.audioManager());
        engine.loadLevel(level, LOGICAL_WIDTH, LOGICAL_HEIGHT);
        engine.setOnGameResult(result -> handleResult(engine, overlay, result));
        Image background = AssetLoader.loadImage(level.backgroundPath());

        engine.attachLoop(delta -> render(engine, canvas.getGraphicsContext2D(), canvas.getWidth(), canvas.getHeight(), background));
        context.audioManager().playSceneMusic(level.musicKey());

        VBox controls = new VBox(12);
        controls.setAlignment(Pos.TOP_RIGHT);
        controls.setPadding(new Insets(92, 24, 0, 0));
        controls.setPickOnBounds(false);
        controls.setMaxWidth(120);

        Button mainMenu = smallButton("Main Menu");
        mainMenu.setOnAction(event -> {
            engine.returnToMap();
            context.setCurrentScene(new MenuScene(context).createScene());
        });

        Button pause = smallButton("Pause");
        pause.setOnAction(event -> {
            if (engine.snapshot().paused()) {
                engine.resume();
                resetOverlay(overlay);
            } else {
                engine.pause();
                showPauseMenu(engine, overlay);
            }
            root.requestFocus();
        });

        Button restart = smallButton("Restart");
        restart.setOnAction(event -> {
            engine.restartLevel();
            resetOverlay(overlay);
            root.requestFocus();
        });

        controls.getChildren().addAll(mainMenu, pause, restart);
        StackPane.setAlignment(controls, Pos.TOP_RIGHT);
        root.getChildren().add(controls);

        Scene scene = new Scene(root, 1280, 820);
        bindKeys(scene, engine, overlay, root);
        return scene;
    }

    private void handleResult(GameEngine engine, VBox overlay, GameResult result) {
        context.levelManager().recordResult(level, result.score(), result.achievements());
        context.saveSystem().saveProgress(context.levelManager().getProgress());
        overlay.getChildren().clear();
        overlay.setMouseTransparent(false);
        Level nextLevel = context.levelManager().nextLevel(level);
        boolean campaignFinished = result.completed() && nextLevel == null;

        Text title = new Text(result.completed() ? (campaignFinished ? "Kingdom Complete" : "District Cleared") : "Game Over");
        title.setFont(Font.font("Verdana", 38));
        title.setFill(Color.web("#fff1a0"));
        String subtitleText = result.completed()
            ? "Score " + result.score() + "   Stars " + result.stars()
            : "All balls lost   Score " + result.score() + "   Stars " + result.stars();
        Text subtitle = new Text(subtitleText);
        subtitle.setFont(Font.font("Verdana", 18));
        subtitle.setFill(Color.web("#c9f6ff"));

        Text prompt = new Text(
            result.completed()
                ? (campaignFinished ? "You cleared every district in Lesotho Legends." : "Continue to the next district or replay this board.")
                : "Try the district again or head back to the map."
        );
        prompt.setFont(Font.font("Verdana", 15));
        prompt.setFill(Color.web("#eef8ff"));

        Button replay = button("Replay");
        replay.setOnAction(event -> {
            engine.restartLevel();
            resetOverlay(overlay);
        });

        Button action = button(result.completed() ? (campaignFinished ? "Main Menu" : "Next District") : "Try Again");
        action.setOnAction(event -> {
            engine.returnToMap();
            if (result.completed()) {
                if (campaignFinished) {
                    context.setCurrentScene(new MenuScene(context).createScene());
                } else {
                    context.setCurrentScene(new GameScene(context, nextLevel).createScene());
                }
            } else {
                engine.restartLevel();
                resetOverlay(overlay);
            }
        });

        Button map = button("World Map");
        map.setOnAction(event -> {
            engine.returnToMap();
            context.setCurrentScene(new MapScene(context).createScene());
        });
        Button menu = button("Main Menu");
        menu.setOnAction(event -> {
            engine.returnToMap();
            context.setCurrentScene(new MenuScene(context).createScene());
        });

        if (result.completed()) {
            overlay.getChildren().addAll(title, subtitle, prompt, action, replay, map, menu);
        } else {
            overlay.getChildren().addAll(title, subtitle, prompt, action, map, menu);
        }
        overlay.setStyle("-fx-background-color: rgba(3,10,19,0.78); -fx-padding: 28; -fx-background-radius: 26;");
    }

    private Button button(String label) {
        Button button = new Button(label);
        button.setFont(Font.font("Verdana", 18));
        button.setStyle("-fx-background-color: rgba(16,44,76,0.92); -fx-text-fill: #fff7d5; -fx-background-radius: 18; -fx-padding: 11 20 11 20;");
        button.setFocusTraversable(false);
        return button;
    }

    private Button smallButton(String label) {
        Button button = new Button(label);
        button.setFont(Font.font("Verdana", 14));
        button.setStyle("-fx-background-color: rgba(16,44,76,0.88); -fx-text-fill: #fff7d5; -fx-background-radius: 16; -fx-padding: 8 16 8 16;");
        button.setFocusTraversable(false);
        button.setPrefWidth(112);
        button.setMaxWidth(112);
        return button;
    }

    private void bindKeys(Scene scene, GameEngine engine, VBox overlay, StackPane root) {
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.LEFT) {
                engine.setLeftFlipper(true);
            } else if (event.getCode() == KeyCode.RIGHT) {
                engine.setRightFlipper(true);
            } else if (event.getCode() == KeyCode.SPACE) {
                engine.startPlungerCharge();
            } else if (event.getCode() == KeyCode.R) {
                engine.restartLevel();
            } else if (event.getCode() == KeyCode.P) {
                if (engine.snapshot().paused()) {
                    engine.resume();
                    resetOverlay(overlay);
                } else {
                    engine.pause();
                    showPauseMenu(engine, overlay);
                }
                root.requestFocus();
            }
        });
        scene.setOnKeyReleased(event -> {
            if (event.getCode() == KeyCode.LEFT) {
                engine.setLeftFlipper(false);
            } else if (event.getCode() == KeyCode.RIGHT) {
                engine.setRightFlipper(false);
            } else if (event.getCode() == KeyCode.SPACE) {
                engine.releasePlunger();
            }
        });
    }

    private void render(GameEngine engine, GraphicsContext graphics, double width, double height, Image background) {
        graphics.setFill(Color.web("#040b14"));
        graphics.fillRect(0, 0, width, height);
        double scale = Math.min(width / LOGICAL_WIDTH, height / LOGICAL_HEIGHT);
        double offsetX = (width - LOGICAL_WIDTH * scale) / 2.0;
        double offsetY = (height - LOGICAL_HEIGHT * scale) / 2.0;

        graphics.save();
        graphics.translate(offsetX, offsetY);
        graphics.scale(scale, scale);

        if (background != null) {
            graphics.setGlobalAlpha(0.84);
            graphics.drawImage(background, 0, 0, LOGICAL_WIDTH, LOGICAL_HEIGHT);
            graphics.setGlobalAlpha(1.0);
        }

        TableLayout layout = engine.tableLayout();
        GameState state = engine.snapshot();
        drawBoardFrame(graphics, layout, state, LOGICAL_WIDTH, LOGICAL_HEIGHT);
        drawEntities(graphics, engine, layout);
        engine.particleSystem().render(graphics);
        engine.uiManager().renderHud(graphics, LOGICAL_WIDTH, state);
        drawChargeMeter(graphics, engine, layout);
        drawReserveBalls(graphics, state, layout);
        if (state.paused() && !state.gameOver() && !state.levelComplete()) {
            drawPauseOverlay(graphics, LOGICAL_WIDTH, LOGICAL_HEIGHT);
        }
        graphics.restore();
    }

    private void drawBoardFrame(GraphicsContext graphics, TableLayout layout, GameState state, double width, double height) {
        graphics.setFill(new Color(0, 0, 0, 0.28));
        graphics.fillRoundRect(layout.playfieldX - 28, layout.playfieldY - 28, layout.playfieldWidth + 56, layout.playfieldHeight + 56, 34, 34);
        graphics.setStroke(state.level().palette().lane());
        graphics.setLineWidth(5);
        graphics.strokeRoundRect(layout.playfieldX, layout.playfieldY, layout.playfieldWidth, layout.playfieldHeight, 28, 28);

        if (state.dangerActive()) {
            graphics.setFill(new Color(state.level().palette().danger().getRed(), state.level().palette().danger().getGreen(), state.level().palette().danger().getBlue(), 0.08));
            graphics.fillRect(0, 0, width, height);
        }
    }

    private void drawShooterLaneHousing(GraphicsContext graphics, TableLayout layout, GameState state) {
        double housingX = layout.shooterLaneX - 18;
        double housingY = layout.shooterLaneY - 16;
        double housingWidth = layout.shooterLaneWidth + 36;
        double housingHeight = layout.shooterLaneHeight + 32;

        graphics.setFill(new Color(0.03, 0.07, 0.12, 0.58));
        graphics.fillRoundRect(housingX, housingY, housingWidth, housingHeight, 26, 26);
        graphics.setStroke(new Color(state.level().palette().lane().getRed(), state.level().palette().lane().getGreen(), state.level().palette().lane().getBlue(), 0.75));
        graphics.setLineWidth(3);
        graphics.strokeRoundRect(housingX, housingY, housingWidth, housingHeight, 26, 26);

        graphics.setFill(new Color(0.80, 0.90, 1.0, 0.92));
        graphics.fillRoundRect(layout.shooterLaneX + 6, layout.shooterLaneY + 6, layout.shooterLaneWidth - 12, layout.shooterLaneHeight - 12, 18, 18);
        graphics.setFill(new Color(0.20, 0.33, 0.42, 0.90));
        graphics.fillRoundRect(layout.shooterLaneX + 15, layout.shooterLaneY + 18, layout.shooterLaneWidth - 30, layout.shooterLaneHeight - 36, 12, 12);

        graphics.setFill(new Color(1.0, 1.0, 1.0, 0.28));
        graphics.fillRoundRect(layout.shooterLaneX + 9, layout.shooterLaneY + 10, 8, layout.shooterLaneHeight - 20, 8, 8);
    }

    private void drawEntities(GraphicsContext graphics, GameEngine engine, TableLayout layout) {
        drawWalls(graphics, layout);

        for (Bumper bumper : layout.bumpers) {
            graphics.setFill(new Color(bumper.color.getRed(), bumper.color.getGreen(), bumper.color.getBlue(), 0.18 + bumper.glow * 0.32));
            graphics.fillOval(bumper.x - bumper.radius * 1.9, bumper.y - bumper.radius * 1.9, bumper.radius * 3.8, bumper.radius * 3.8);
            graphics.setFill(bumper.color);
            graphics.fillOval(bumper.x - bumper.radius, bumper.y - bumper.radius, bumper.radius * 2, bumper.radius * 2);
            graphics.setFill(Color.WHITE);
            graphics.fillOval(bumper.x - bumper.radius * 0.35, bumper.y - bumper.radius * 0.35, bumper.radius * 0.7, bumper.radius * 0.7);
        }

        for (Target target : layout.targets) {
            graphics.setFill(target.lit ? target.color : new Color(target.color.getRed(), target.color.getGreen(), target.color.getBlue(), 0.35));
            graphics.fillOval(target.x - target.radius, target.y - target.radius, target.radius * 2, target.radius * 2);
            if (target.flash > 0) {
                graphics.setStroke(new Color(1, 1, 1, target.flash));
                graphics.setLineWidth(4);
                graphics.strokeOval(target.x - target.radius * 1.4, target.y - target.radius * 1.4, target.radius * 2.8, target.radius * 2.8);
            }
        }

        for (BonusZone zone : layout.bonusZones) {
            graphics.setFill(zone.secret ? new Color(1, 0.45, 0.76, 0.15 + zone.flash * 0.25) : new Color(0.48, 0.95, 1.0, 0.15 + zone.flash * 0.20));
            graphics.fillRoundRect(zone.x, zone.y, zone.width, zone.height, 18, 18);
        }

        for (Obstacle obstacle : layout.obstacles) {
            graphics.save();
            graphics.translate(obstacle.x, obstacle.y);
            graphics.rotate(obstacle.rotation);
            graphics.setFill(obstacle.color);
            graphics.fillRoundRect(-obstacle.width / 2, -obstacle.height / 2, obstacle.width, obstacle.height, 12, 12);
            graphics.setStroke(new Color(1.0, 1.0, 1.0, Math.min(0.88, obstacle.color.getOpacity() + 0.12)));
            graphics.setLineWidth(2.5);
            graphics.strokeRoundRect(-obstacle.width / 2, -obstacle.height / 2, obstacle.width, obstacle.height, 12, 12);
            graphics.restore();
        }

        drawFlipper(graphics, engine.leftFlipper());
        drawFlipper(graphics, engine.rightFlipper());
        drawBall(graphics, engine.primaryBall());
        if (engine.bonusBall() != null) {
            drawBall(graphics, engine.bonusBall());
        }
    }

    private void drawWalls(GraphicsContext graphics, TableLayout layout) {
        graphics.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        for (Wall wall : layout.walls) {
            graphics.setStroke(Color.color(1.0, 0.88, 0.54, 0.22));
            graphics.setLineWidth(18);
            graphics.strokeLine(wall.x1(), wall.y1(), wall.x2(), wall.y2());
            graphics.setStroke(Color.color(0.99, 0.78, 0.42, 0.82));
            graphics.setLineWidth(6);
            graphics.strokeLine(wall.x1(), wall.y1(), wall.x2(), wall.y2());
            graphics.setStroke(Color.color(1.0, 0.98, 0.88, 0.52));
            graphics.setLineWidth(2);
            graphics.strokeLine(wall.x1(), wall.y1(), wall.x2(), wall.y2());
        }
    }

    private void drawFlipper(GraphicsContext graphics, Flipper flipper) {
        graphics.setStroke(flipper.color());
        graphics.setLineWidth(18);
        graphics.strokeLine(flipper.pivot().getX(), flipper.pivot().getY(), flipper.tip().getX(), flipper.tip().getY());
        graphics.setFill(Color.WHITE);
        graphics.fillOval(flipper.pivot().getX() - 8, flipper.pivot().getY() - 8, 16, 16);
    }

    private void drawBall(GraphicsContext graphics, Ball ball) {
        if (ball == null) {
            return;
        }
        graphics.setFill(new Color(ball.trailColor.getRed(), ball.trailColor.getGreen(), ball.trailColor.getBlue(), 0.22));
        graphics.fillOval(ball.x - ball.radius * 2.4, ball.y - ball.radius * 2.4, ball.radius * 4.8, ball.radius * 4.8);
        graphics.setFill(Color.WHITE);
        graphics.fillOval(ball.x - ball.radius, ball.y - ball.radius, ball.radius * 2, ball.radius * 2);
    }

    private void drawChargeMeter(GraphicsContext graphics, GameEngine engine, TableLayout layout) {
        double charge = engine.plunger().getCharge();
        double meterHeight = layout.playfieldHeight - 260;
        double meterX = layout.playfieldX - 78;
        double meterY = layout.playfieldY + 138;
        double meterWidth = 30;

        graphics.setFill(new Color(0.03, 0.08, 0.14, 0.70));
        graphics.fillRoundRect(meterX - 18, meterY - 52, 66, meterHeight + 88, 26, 26);

        graphics.setStroke(Color.web("#dce8ff"));
        graphics.setLineWidth(3);
        graphics.strokeRoundRect(meterX, meterY, meterWidth, meterHeight, 16, 16);

        graphics.setFill(new Color(level.palette().glow().getRed(), level.palette().glow().getGreen(), level.palette().glow().getBlue(), 0.80));
        double fillHeight = meterHeight * charge;
        graphics.fillRoundRect(meterX + 4, meterY + (meterHeight - fillHeight) + 4, meterWidth - 8, Math.max(0, fillHeight - 8), 12, 12);

        graphics.setFill(Color.web("#f8f0c4"));
        graphics.setFont(Font.font("Verdana", FontWeight.BOLD, 14));
        graphics.fillText("POWER", meterX - 18, meterY - 18);
        graphics.setFill(Color.web("#9fdff8"));
        graphics.setFont(Font.font("Verdana", 11));
        graphics.fillText("HOLD", meterX - 10, meterY + meterHeight + 24);
        graphics.fillText("SPACE", meterX - 12, meterY + meterHeight + 40);
    }

    private void drawReserveBalls(GraphicsContext graphics, GameState state, TableLayout layout) {
        double startX = layout.shooterLaneX + layout.shooterLaneWidth + 24;
        double startY = layout.shooterLaneY + 20;
        Color[] colors = new Color[] {
            Color.web("#f8f6ff"),
            Color.web("#7ef7ff"),
            Color.web("#ffd166")
        };

        graphics.setFill(new Color(0.02, 0.06, 0.12, 0.60));
        graphics.fillRoundRect(startX - 18, startY - 16, 56, 116, 18, 18);

        for (int i = 0; i < 3; i++) {
            double cy = startY + i * 30;
            Color color = colors[i];
            graphics.setFill(i < state.ballsRemaining() ? color : new Color(color.getRed(), color.getGreen(), color.getBlue(), 0.18));
            graphics.fillOval(startX, cy, 18, 18);
        }
    }

    private void resetOverlay(VBox overlay) {
        overlay.getChildren().clear();
        overlay.setMouseTransparent(true);
        overlay.setStyle("");
    }

    private void showPauseMenu(GameEngine engine, VBox overlay) {
        overlay.getChildren().clear();
        overlay.setMouseTransparent(false);

        Text title = new Text("Paused");
        title.setFont(Font.font("Verdana", 34));
        title.setFill(Color.web("#fff1a0"));

        Text subtitle = new Text("Resume, restart, or leave this district.");
        subtitle.setFont(Font.font("Verdana", 16));
        subtitle.setFill(Color.web("#c9f6ff"));

        Button resume = button("Resume");
        resume.setOnAction(event -> {
            engine.resume();
            resetOverlay(overlay);
        });

        Button restart = button("Restart");
        restart.setOnAction(event -> {
            engine.restartLevel();
            resetOverlay(overlay);
        });

        Button map = button("World Map");
        map.setOnAction(event -> {
            engine.returnToMap();
            context.setCurrentScene(new MapScene(context).createScene());
        });

        Button menu = button("Main Menu");
        menu.setOnAction(event -> {
            engine.returnToMap();
            context.setCurrentScene(new MenuScene(context).createScene());
        });

        overlay.getChildren().addAll(title, subtitle, resume, restart, map, menu);
        overlay.setStyle("-fx-background-color: rgba(3,10,19,0.78); -fx-padding: 28; -fx-background-radius: 26;");
    }

    private void drawPauseOverlay(GraphicsContext graphics, double width, double height) {
        graphics.setFill(new Color(0, 0, 0, 0.52));
        graphics.fillRect(0, 0, width, height);
        graphics.setFill(Color.web("#fff4bf"));
        graphics.setFont(Font.font("Verdana", 40));
        graphics.fillText("Paused", width / 2 - 72, height / 2 - 20);
        graphics.setFont(Font.font("Verdana", 18));
        graphics.fillText("Press P to resume", width / 2 - 80, height / 2 + 24);
        graphics.strokeArc(width / 2 - 88, height / 2 - 96, 176, 176, 35, 290, ArcType.OPEN);
    }
}
