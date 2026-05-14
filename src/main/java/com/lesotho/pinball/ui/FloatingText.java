package com.lesotho.pinball.ui;

import javafx.scene.paint.Color;

public final class FloatingText {
    public String text;
    public double x;
    public double y;
    public double life;
    public Color color;

    public FloatingText(String text, double x, double y, double life, Color color) {
        this.text = text;
        this.x = x;
        this.y = y;
        this.life = life;
        this.color = color;
    }
}
