package com.lesotho.pinball.fx;

import javafx.scene.paint.Color;

public final class Particle {
    public double x;
    public double y;
    public double vx;
    public double vy;
    public double size;
    public double life;
    public final Color color;

    public Particle(double x, double y, double vx, double vy, double size, double life, Color color) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.size = size;
        this.life = life;
        this.color = color;
    }
}
