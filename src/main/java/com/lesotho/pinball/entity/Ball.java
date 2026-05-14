package com.lesotho.pinball.entity;

import javafx.scene.paint.Color;

public final class Ball {
    public double x;
    public double y;
    public double vx;
    public double vy;
    public final double radius;
    public final Color trailColor;
    public boolean active = true;

    public Ball(double x, double y, double radius, Color trailColor) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.trailColor = trailColor;
    }
}
