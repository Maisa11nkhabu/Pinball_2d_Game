package com.lesotho.pinball.entity;

import javafx.scene.paint.Color;

public final class Bumper {
    public final double x;
    public final double y;
    public final double radius;
    public final double impulse;
    public final int scoreValue;
    public final Color color;
    public double glow = 0.0;

    public Bumper(double x, double y, double radius, double impulse, int scoreValue, Color color) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.impulse = impulse;
        this.scoreValue = scoreValue;
        this.color = color;
    }
}
