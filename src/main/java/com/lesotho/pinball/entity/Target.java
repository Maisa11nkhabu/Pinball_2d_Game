package com.lesotho.pinball.entity;

import javafx.scene.paint.Color;

public final class Target {
    public final double x;
    public final double y;
    public final double radius;
    public final int scoreValue;
    public final Color color;
    public boolean lit = true;
    public double flash = 0.0;

    public Target(double x, double y, double radius, int scoreValue, Color color) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.scoreValue = scoreValue;
        this.color = color;
    }
}
