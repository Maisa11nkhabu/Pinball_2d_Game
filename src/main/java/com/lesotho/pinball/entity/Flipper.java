package com.lesotho.pinball.entity;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;

public final class Flipper {
    private final Point2D pivot;
    private final double length;
    private final double baseAngle;
    private final double activeAngle;
    private final boolean leftSide;
    private final Color color;

    private double angle;
    private double angularVelocity;
    private boolean engaged;

    public Flipper(Point2D pivot, double length, double baseAngle, double activeAngle, boolean leftSide, Color color) {
        this.pivot = pivot;
        this.length = length;
        this.baseAngle = baseAngle;
        this.activeAngle = activeAngle;
        this.leftSide = leftSide;
        this.color = color;
        this.angle = baseAngle;
    }

    public void setEngaged(boolean engaged) {
        this.engaged = engaged;
    }

    public void update(double deltaSeconds) {
        double target = engaged ? activeAngle : baseAngle;
        double stiffness = engaged ? 24.0 : 16.0;
        double delta = target - angle;
        angularVelocity += delta * stiffness * deltaSeconds;
        angularVelocity *= engaged ? 0.84 : 0.80;
        angle += angularVelocity * deltaSeconds * 60.0;
    }

    public Point2D pivot() {
        return pivot;
    }

    public Point2D tip() {
        return pivot.add(Math.cos(Math.toRadians(angle)) * length, Math.sin(Math.toRadians(angle)) * length);
    }

    public double angle() {
        return angle;
    }

    public double length() {
        return length;
    }

    public double angularVelocity() {
        return angularVelocity;
    }

    public boolean leftSide() {
        return leftSide;
    }

    public Color color() {
        return color;
    }
}
