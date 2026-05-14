package com.lesotho.pinball.physics;

import com.lesotho.pinball.entity.Ball;
import com.lesotho.pinball.entity.Flipper;
import java.util.ArrayList;
import java.util.List;

public final class PhysicsEngine {
    private final CollisionManager collisionManager = new CollisionManager();

    public List<CollisionEvent> update(Ball ball, TableLayout layout, Flipper leftFlipper, Flipper rightFlipper, double deltaSeconds, double gravityScale) {
        List<CollisionEvent> events = new ArrayList<>();
        int subSteps = gravityScale > 1.45 ? 5 : gravityScale > 1.20 ? 4 : 3;
        double step = deltaSeconds / subSteps;
        double drag = 0.9987 - Math.min(0.0010, (gravityScale - 1.0) * 0.0006);
        double gravity = 560 + Math.max(0, gravityScale - 1.0) * 120;
        for (int i = 0; i < subSteps; i++) {
            ball.vy += gravity * gravityScale * step;
            ball.vx *= drag;
            ball.vy *= drag;
            ball.x += ball.vx * step;
            ball.y += ball.vy * step;
            events.addAll(collisionManager.resolve(ball, layout, leftFlipper, rightFlipper));
        }

        double speed = Math.hypot(ball.vx, ball.vy);
        double maxSpeed = 970 + Math.max(0, gravityScale - 1.0) * 120;
        if (speed > maxSpeed) {
            double scale = maxSpeed / speed;
            ball.vx *= scale;
            ball.vy *= scale;
        }
        return events;
    }
}
