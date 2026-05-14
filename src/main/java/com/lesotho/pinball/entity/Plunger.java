package com.lesotho.pinball.entity;

public final class Plunger {
    private double charge;
    private boolean charging;

    public void startCharge() {
        charging = true;
    }

    public void stopCharge() {
        charging = false;
    }

    public void update(double deltaSeconds) {
        if (charging) {
            charge = Math.min(1.0, charge + deltaSeconds * 0.55);
        } else {
            charge = Math.max(0.0, charge - deltaSeconds * 0.9);
        }
    }

    public double consumeLaunchPower() {
        double power = 0.32 + charge * 0.68;
        charge = 0.0;
        charging = false;
        return power;
    }

    public double getCharge() {
        return charge;
    }

    public boolean isCharging() {
        return charging;
    }
}
