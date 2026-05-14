package com.lesotho.pinball.scene;

import com.lesotho.pinball.app.AppContext;
import com.lesotho.pinball.level.Level;
import com.lesotho.pinball.level.MapNode;
import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public final class MapScene {
    private final AppContext context;

    public MapScene(AppContext context) {
        this.context = context;
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #09131d;");
        Canvas canvas = new Canvas(1280, 820);
        StackPane center = new StackPane(canvas);
        root.setCenter(center);

        Button back = navButton("Menu");
        back.setOnAction(event -> context.setCurrentScene(new MenuScene(context).createScene()));
        Button settings = navButton("Settings");
        settings.setOnAction(event -> context.setCurrentScene(new SettingsScene(context).createScene()));
        HBox topBar = new HBox(12, back, settings);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-padding: 18;");
        root.setTop(topBar);

        List<Level> levels = context.levelManager().getLevels();
        List<MapNode> nodes = context.levelManager().getMapNodes();

        center.setOnMouseMoved(event -> render(
            canvas.getGraphicsContext2D(),
            canvas.getWidth(),
            canvas.getHeight(),
            levels,
            nodes,
            event.getX(),
            event.getY(),
            System.nanoTime() / 1_000_000_000.0
        ));

        center.setOnMouseClicked(event -> {
            int hovered = hoveredLevel(canvas.getWidth(), canvas.getHeight(), nodes, event.getX(), event.getY());
            if (hovered >= 0 && context.levelManager().isUnlocked(hovered)) {
                context.setCurrentScene(new GameScene(context, levels.get(hovered)).createScene());
            }
        });

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                render(
                    canvas.getGraphicsContext2D(),
                    canvas.getWidth(),
                    canvas.getHeight(),
                    levels,
                    nodes,
                    -1,
                    -1,
                    now / 1_000_000_000.0
                );
            }
        };
        timer.start();
        context.audioManager().playSceneMusic("map");
        return new Scene(root, 1280, 820);
    }

    private Button navButton(String label) {
        Button button = new Button(label);
        button.setFont(Font.font("Verdana", 16));
        button.setStyle("-fx-background-color: rgba(8,24,42,0.88); -fx-text-fill: #eef7ff; -fx-background-radius: 15; -fx-padding: 10 18 10 18; -fx-border-color: rgba(255,244,168,0.45); -fx-border-radius: 15;");
        return button;
    }

    private void render(GraphicsContext graphics, double width, double height, List<Level> levels, List<MapNode> nodes, double mouseX, double mouseY, double time) {
        drawBackground(graphics, width, height, time);
        drawDistrictBands(graphics, width, height);
        drawRiver(graphics, width, height, time);
        drawMountains(graphics, width, height, time);
        drawVillages(graphics, width, height, time);
        drawRoute(graphics, width, height, nodes);

        graphics.setTextAlign(TextAlignment.CENTER);
        graphics.setFill(Color.web("#f4efc5"));
        graphics.setFont(Font.font("Verdana", FontWeight.BOLD, 34));
        graphics.fillText("Kingdom Route", width / 2, 66);
        graphics.setFill(Color.web("#9edff5"));
        graphics.setFont(Font.font("Verdana", 16));
        graphics.fillText("Original Lesotho-inspired campaign map", width / 2, 92);

        int hovered = hoveredLevel(width, height, nodes, mouseX, mouseY);
        for (int i = 0; i < levels.size(); i++) {
            Level level = levels.get(i);
            MapNode node = nodes.get(i);
            boolean unlocked = context.levelManager().isUnlocked(i);
            double x = node.x() * width;
            double y = node.y() * height;
            double pulse = 18 + Math.sin(time * 2.8 + i) * 3;
            double radius = hovered == i ? pulse + 8 : pulse;
            Color color = unlocked ? level.palette().glow() : Color.color(0.18, 0.20, 0.24, 0.85);

            graphics.setFill(new Color(color.getRed(), color.getGreen(), color.getBlue(), unlocked ? 0.18 : 0.55));
            graphics.fillOval(x - radius * 2, y - radius * 2, radius * 4, radius * 4);
            graphics.setFill(color);
            graphics.fillOval(x - radius, y - radius, radius * 2, radius * 2);
            graphics.setStroke(Color.WHITE);
            graphics.setLineWidth(2);
            graphics.strokeOval(x - radius, y - radius, radius * 2, radius * 2);

            graphics.setFill(Color.web("#07111a"));
            graphics.setFont(Font.font("Verdana", FontWeight.BOLD, hovered == i ? 19 : 16));
            graphics.fillText(String.valueOf(i + 1), x, y + 6);

            drawLabelChip(graphics, level, i, x, y, hovered == i, unlocked, width);

            int stars = context.levelManager().starsFor(level);
            if (stars > 0) {
                graphics.setFill(Color.web("#ffe16b"));
                graphics.setFont(Font.font("Verdana", 18));
                graphics.fillText("\u2605".repeat(stars), x, y - radius - 18);
            }
        }
    }

    private void drawBackground(GraphicsContext graphics, double width, double height, double time) {
        LinearGradient sky = new LinearGradient(
            0, 0, 0, height, false, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#0b1730")),
            new Stop(0.35, Color.web("#18395b")),
            new Stop(1, Color.web("#274868"))
        );
        graphics.setFill(sky);
        graphics.fillRect(0, 0, width, height);

        graphics.setFill(Color.color(1.0, 0.82, 0.54, 0.12));
        graphics.fillOval(width * 0.54, 22 + Math.sin(time * 0.25) * 8, 250, 150);

        graphics.setFill(Color.color(1, 1, 1, 0.08));
        for (int i = 0; i < 6; i++) {
            double cloudX = (i * 220 + Math.sin(time * 0.14 + i) * 38) % (width + 200) - 100;
            double cloudY = 90 + i * 90;
            graphics.fillOval(cloudX, cloudY, 180, 44);
            graphics.fillOval(cloudX + 46, cloudY - 18, 120, 56);
        }
    }

    private void drawDistrictBands(GraphicsContext graphics, double width, double height) {
        Color[] colors = {
            Color.web("#8dcf72"),
            Color.web("#98d978"),
            Color.web("#93bc7b"),
            Color.web("#9fcff1"),
            Color.web("#7cb0c2"),
            Color.web("#d59868"),
            Color.web("#7fb77a"),
            Color.web("#be8060"),
            Color.web("#f1a96e"),
            Color.web("#dbc86e")
        };

        double top = 118;
        double bandHeight = (height - 170) / 10.0;
        for (int i = 0; i < 10; i++) {
            double y = top + i * bandHeight;
            double shift = i % 2 == 0 ? 16 : -16;
            graphics.setFill(new Color(colors[i].getRed(), colors[i].getGreen(), colors[i].getBlue(), 0.92));
            graphics.fillRoundRect(76 + shift, y, width - 152, bandHeight + 18, 90, 90);
            graphics.setFill(Color.color(0, 0, 0, 0.08));
            graphics.fillRoundRect(92 + shift, y + bandHeight * 0.68, width - 184, bandHeight * 0.26, 80, 80);
        }
    }

    private void drawRiver(GraphicsContext graphics, double width, double height, double time) {
        graphics.setStroke(Color.color(0.72, 0.95, 1.0, 0.74));
        graphics.setLineWidth(34);
        graphics.beginPath();
        graphics.moveTo(width * 0.62, 110);
        graphics.bezierCurveTo(width * 0.72, 180, width * 0.30, 250, width * 0.46, 330);
        graphics.bezierCurveTo(width * 0.60, 395, width * 0.80, 510, width * 0.50, 570);
        graphics.bezierCurveTo(width * 0.26, 625, width * 0.73, 720, width * 0.56, height - 24);
        graphics.stroke();

        graphics.setStroke(Color.color(1, 1, 1, 0.20));
        graphics.setLineWidth(8);
        graphics.beginPath();
        graphics.moveTo(width * 0.62, 120);
        graphics.bezierCurveTo(width * 0.71, 190 + Math.sin(time) * 5, width * 0.31, 245, width * 0.47, 330);
        graphics.bezierCurveTo(width * 0.61, 404, width * 0.79, 510, width * 0.50, 562);
        graphics.bezierCurveTo(width * 0.28, 622, width * 0.72, 714, width * 0.56, height - 32);
        graphics.stroke();
    }

    private void drawMountains(GraphicsContext graphics, double width, double height, double time) {
        graphics.setFill(Color.color(0.16, 0.25, 0.34, 0.50));
        for (int i = 0; i < 7; i++) {
            double baseX = 50 + i * 184;
            double peak = 190 + (i % 3) * 28 + Math.sin(time * 0.4 + i) * 6;
            graphics.fillPolygon(
                new double[] { baseX, baseX + 86, baseX + 172 },
                new double[] { 145 + peak, 46 + peak * 0.28, 145 + peak },
                3
            );
        }
    }

    private void drawVillages(GraphicsContext graphics, double width, double height, double time) {
        double[][] huts = {
            {0.22, 0.19}, {0.73, 0.21}, {0.30, 0.37}, {0.66, 0.46},
            {0.28, 0.58}, {0.57, 0.66}, {0.78, 0.79}
        };
        for (double[] hut : huts) {
            double x = hut[0] * width + Math.sin(time * 0.5 + hut[0] * 3) * 4;
            double y = hut[1] * height;
            graphics.setFill(Color.web("#94603d"));
            graphics.fillOval(x - 20, y - 10, 40, 22);
            graphics.setFill(Color.web("#ead18a"));
            graphics.fillPolygon(new double[] { x - 22, x, x + 22 }, new double[] { y - 2, y - 28, y - 2 }, 3);
        }
    }

    private void drawRoute(GraphicsContext graphics, double width, double height, List<MapNode> nodes) {
        graphics.setStroke(Color.color(1.0, 0.92, 0.65, 0.28));
        graphics.setLineWidth(18);
        graphics.beginPath();
        for (int i = 0; i < nodes.size(); i++) {
            double x = nodes.get(i).x() * width;
            double y = nodes.get(i).y() * height;
            if (i == 0) {
                graphics.moveTo(x, y);
            } else {
                MapNode prev = nodes.get(i - 1);
                double px = prev.x() * width;
                double py = prev.y() * height;
                double cx = (px + x) / 2;
                graphics.quadraticCurveTo(cx, py, x, y);
            }
        }
        graphics.stroke();

        graphics.setStroke(Color.web("#fff1b6"));
        graphics.setLineWidth(5);
        graphics.beginPath();
        for (int i = 0; i < nodes.size(); i++) {
            double x = nodes.get(i).x() * width;
            double y = nodes.get(i).y() * height;
            if (i == 0) {
                graphics.moveTo(x, y);
            } else {
                MapNode prev = nodes.get(i - 1);
                double px = prev.x() * width;
                double py = prev.y() * height;
                double cx = (px + x) / 2;
                graphics.quadraticCurveTo(cx, py, x, y);
            }
        }
        graphics.stroke();
    }

    private void drawLabelChip(GraphicsContext graphics, Level level, int index, double x, double y, boolean hovered, boolean unlocked, double width) {
        boolean rightSide = index % 2 == 0;
        double chipWidth = Math.max(170, level.displayName().length() * 12 + 78);
        double chipHeight = hovered ? 46 : 40;
        double chipX = rightSide ? x + 24 : x - chipWidth - 24;
        double chipY = y - chipHeight / 2;
        if (chipX + chipWidth > width - 32) {
            chipX = width - chipWidth - 32;
        }
        if (chipX < 32) {
            chipX = 32;
        }

        Color base = unlocked ? level.palette().accent() : Color.web("#293240");
        graphics.setFill(new Color(base.getRed(), base.getGreen(), base.getBlue(), hovered ? 0.94 : 0.82));
        graphics.fillRoundRect(chipX, chipY, chipWidth, chipHeight, 22, 22);
        graphics.setStroke(unlocked ? level.palette().glow() : Color.color(1, 1, 1, 0.16));
        graphics.setLineWidth(2);
        graphics.strokeRoundRect(chipX, chipY, chipWidth, chipHeight, 22, 22);

        graphics.setStroke(Color.color(1, 1, 1, 0.38));
        graphics.setLineWidth(2);
        if (rightSide) {
            graphics.strokeLine(x + 10, y, chipX, chipY + chipHeight / 2);
        } else {
            graphics.strokeLine(x - 10, y, chipX + chipWidth, chipY + chipHeight / 2);
        }

        graphics.setFill(Color.WHITE);
        graphics.setTextAlign(TextAlignment.LEFT);
        graphics.setFont(Font.font("Verdana", FontWeight.BOLD, hovered ? 18 : 16));
        graphics.fillText(level.displayName(), chipX + 16, chipY + 18);
        graphics.setFill(Color.color(1, 1, 1, 0.88));
        graphics.setFont(Font.font("Verdana", 12));
        graphics.fillText(unlocked ? "Ready for play" : "Locked", chipX + 16, chipY + 33);
        graphics.setTextAlign(TextAlignment.CENTER);
    }

    private int hoveredLevel(double width, double height, List<MapNode> nodes, double mouseX, double mouseY) {
        if (mouseX < 0 || mouseY < 0) {
            return -1;
        }
        for (int i = 0; i < nodes.size(); i++) {
            double x = nodes.get(i).x() * width;
            double y = nodes.get(i).y() * height;
            if (Math.hypot(mouseX - x, mouseY - y) < 30) {
                return i;
            }
        }
        return -1;
    }
}
