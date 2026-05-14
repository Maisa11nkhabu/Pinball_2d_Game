package com.lesotho.pinball.entity;

public final class BonusZone {
    public final double x;
    public final double y;
    public final double width;
    public final double height;
    public final double multiplier;
    public final boolean secret;
    public double flash = 0.0;

    public BonusZone(double x, double y, double width, double height, double multiplier, boolean secret) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.multiplier = multiplier;
        this.secret = secret;
    }
}
