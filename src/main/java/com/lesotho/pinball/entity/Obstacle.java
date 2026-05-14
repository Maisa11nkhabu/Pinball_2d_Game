package com.lesotho.pinball.entity;

import javafx.scene.paint.Color;

public final class Obstacle {
    public final double baseX;
    public final double baseY;
    public final double width;
    public final double height;
    public final double baseRotation;
    public double x;
    public double y;
    public double rotation;
    public final double movementXAmplitude;
    public final double movementYAmplitude;
    public final double movementSpeed;
    public final double spinSpeed;
    public final Color color;

    public Obstacle(double x, double y, double width, double height, double rotation, Color color) {
        this(x, y, width, height, rotation, 0, 0, 0, 0, color);
    }

    public Obstacle(
        double x,
        double y,
        double width,
        double height,
        double rotation,
        double movementXAmplitude,
        double movementYAmplitude,
        double movementSpeed,
        double spinSpeed,
        Color color
    ) {
        this.baseX = x;
        this.baseY = y;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.baseRotation = rotation;
        this.rotation = rotation;
        this.movementXAmplitude = movementXAmplitude;
        this.movementYAmplitude = movementYAmplitude;
        this.movementSpeed = movementSpeed;
        this.spinSpeed = spinSpeed;
        this.color = color;
    }

    public void update(double elapsedSeconds) {
        if (movementSpeed == 0 && spinSpeed == 0) {
            x = baseX;
            y = baseY;
            rotation = baseRotation;
            return;
        }
        double phase = elapsedSeconds * movementSpeed;
        x = baseX + Math.sin(phase) * movementXAmplitude;
        y = baseY + Math.cos(phase) * movementYAmplitude;
        rotation = baseRotation + Math.sin(phase * 0.8) * spinSpeed;
    }
}
