package com.lesotho.pinball.ui;

import com.lesotho.pinball.engine.GameState;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.Glow;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

public final class UIManager {
    private final List<FloatingText> floatingTexts = new ArrayList<>();
    private String toast = "";
    private double toastLife = 0;

    public void addFloatingText(String text, double x, double y, Color color) {
        floatingTexts.add(new FloatingText(text, x, y, 1.1, color));
    }

    public void showToast(String text) {
        toast = text;
        toastLife = 2.2;
    }

    public void update(double deltaSeconds) {
        Iterator<FloatingText> iterator = floatingTexts.iterator();
        while (iterator.hasNext()) {
            FloatingText entry = iterator.next();
            entry.life -= deltaSeconds;
            entry.y -= 42 * deltaSeconds;
            if (entry.life <= 0) {
                iterator.remove();
            }
        }
        toastLife = Math.max(0, toastLife - deltaSeconds);
    }

    public void renderHud(GraphicsContext graphics, double width, GameState state) {
        graphics.save();
        graphics.setTextBaseline(VPos.CENTER);
        graphics.setEffect(new Glow(0.75));
        graphics.setFont(Font.font("Verdana", 24));
        graphics.setFill(Color.web("#f8f7d2"));
        graphics.fillText("SCORE " + state.score(), 40, 36);
        graphics.setFill(Color.web("#79f7ff"));
        graphics.fillText("BALLS " + state.ballsRemaining(), 260, 36);
        graphics.setFill(Color.web("#ffcb68"));
        graphics.fillText("COMBO x" + state.comboMultiplier(), 430, 36);
        graphics.setFill(Color.web("#8df2a2"));
        graphics.fillText("LEVEL " + (state.level().orderIndex() + 1) + " " + state.level().displayName(), width - 360, 36);
        graphics.restore();

        graphics.setTextAlign(TextAlignment.CENTER);
        graphics.setFont(Font.font("Verdana", 16));
        if (state.dangerActive()) {
            graphics.setFill(Color.web("#ff6377"));
            graphics.fillText("DANGER", width / 2, 40);
        }
        graphics.setTextAlign(TextAlignment.LEFT);

        for (FloatingText entry : floatingTexts) {
            double alpha = Math.max(0.0, Math.min(1.0, entry.life));
            graphics.setFill(new Color(entry.color.getRed(), entry.color.getGreen(), entry.color.getBlue(), alpha));
            graphics.setFont(Font.font("Verdana", 20));
            graphics.fillText(entry.text, entry.x, entry.y);
        }

        if (toastLife > 0) {
            graphics.setTextAlign(TextAlignment.CENTER);
            graphics.setFill(new Color(1, 1, 1, Math.min(1.0, toastLife)));
            graphics.setFont(Font.font("Verdana", 26));
            graphics.fillText(toast, width / 2, 86);
            graphics.setTextAlign(TextAlignment.LEFT);
        }
    }
}
