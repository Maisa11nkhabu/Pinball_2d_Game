package com.lesotho.pinball.physics;

import javafx.scene.paint.Color;

public record CollisionEvent(int score, String label, double x, double y, Color color, boolean strongHit, boolean targetHit, boolean secret) {
}
