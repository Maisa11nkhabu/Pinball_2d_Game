package com.lesotho.pinball.physics;

import com.lesotho.pinball.entity.Ball;
import com.lesotho.pinball.entity.BonusZone;
import com.lesotho.pinball.entity.Bumper;
import com.lesotho.pinball.entity.Flipper;
import com.lesotho.pinball.entity.Obstacle;
import com.lesotho.pinball.entity.Target;
import com.lesotho.pinball.entity.Wall;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;

public final class CollisionManager {
    public List<CollisionEvent> resolve(Ball ball, TableLayout layout, Flipper leftFlipper, Flipper rightFlipper) {
        List<CollisionEvent> events = new ArrayList<>();
        resolveWalls(ball, layout.walls);
        resolveBumpers(ball, layout.bumpers, events);
        resolveTargets(ball, layout.targets, events);
        resolveBonusZones(ball, layout.bonusZones, events);
        resolveObstacles(ball, layout.obstacles, events);
        resolveFlipper(ball, leftFlipper);
        resolveFlipper(ball, rightFlipper);
        return events;
    }

    private void resolveWalls(Ball ball, List<Wall> walls) {
        for (Wall wall : walls) {
            Point2D closest = closestPoint(ball.x, ball.y, wall.x1(), wall.y1(), wall.x2(), wall.y2());
            double dx = ball.x - closest.getX();
            double dy = ball.y - closest.getY();
            double distSq = dx * dx + dy * dy;
            if (distSq < ball.radius * ball.radius && distSq > 0.0001) {
                double distance = Math.sqrt(distSq);
                double nx = dx / distance;
                double ny = dy / distance;
                double penetration = ball.radius - distance;
                ball.x += nx * penetration;
                ball.y += ny * penetration;
                double dot = ball.vx * nx + ball.vy * ny;
                if (dot < 0) {
                    ball.vx -= (1 + wall.restitution()) * dot * nx;
                    ball.vy -= (1 + wall.restitution()) * dot * ny;
                }
            }
        }
    }

    private void resolveBumpers(Ball ball, List<Bumper> bumpers, List<CollisionEvent> events) {
        for (Bumper bumper : bumpers) {
            double dx = ball.x - bumper.x;
            double dy = ball.y - bumper.y;
            double distance = Math.hypot(dx, dy);
            double minDistance = ball.radius + bumper.radius;
            if (distance < minDistance && distance > 0.001) {
                double nx = dx / distance;
                double ny = dy / distance;
                double penetration = minDistance - distance;
                ball.x += nx * penetration;
                ball.y += ny * penetration;
                ball.vx = nx * bumper.impulse;
                ball.vy = ny * bumper.impulse;
                bumper.glow = 0.8;
                events.add(new CollisionEvent(bumper.scoreValue, "+" + bumper.scoreValue, bumper.x, bumper.y, bumper.color, true, false, false));
            }
        }
    }

    private void resolveTargets(Ball ball, List<Target> targets, List<CollisionEvent> events) {
        for (Target target : targets) {
            double dx = ball.x - target.x;
            double dy = ball.y - target.y;
            double distance = Math.hypot(dx, dy);
            if (distance < ball.radius + target.radius) {
                double nx = dx / Math.max(0.01, distance);
                double ny = dy / Math.max(0.01, distance);
                double dot = ball.vx * nx + ball.vy * ny;
                ball.vx -= 2 * dot * nx;
                ball.vy -= 2 * dot * ny;
                target.flash = 0.95;
                if (target.lit) {
                    target.lit = false;
                    events.add(new CollisionEvent(target.scoreValue, "TARGET +" + target.scoreValue, target.x, target.y, target.color, false, true, false));
                }
            }
        }
    }

    private void resolveBonusZones(Ball ball, List<BonusZone> zones, List<CollisionEvent> events) {
        for (BonusZone zone : zones) {
            if (ball.x > zone.x && ball.x < zone.x + zone.width && ball.y > zone.y && ball.y < zone.y + zone.height) {
                zone.flash = 0.95;
                int score = (int) (500 * zone.multiplier);
                events.add(new CollisionEvent(score, zone.secret ? "SECRET x" + zone.multiplier : "ZONE x" + zone.multiplier, ball.x, ball.y, zone.secret ? Color.web("#ff90d0") : Color.web("#8ffff0"), false, false, zone.secret));
            }
        }
    }

    private void resolveObstacles(Ball ball, List<Obstacle> obstacles, List<CollisionEvent> events) {
        for (Obstacle obstacle : obstacles) {
            double radians = Math.toRadians(obstacle.rotation);
            double cos = Math.cos(radians);
            double sin = Math.sin(radians);

            // Transform the ball into the obstacle's local space so angled bars behave like actual slopes.
            double relX = ball.x - obstacle.x;
            double relY = ball.y - obstacle.y;
            double localX = relX * cos + relY * sin;
            double localY = -relX * sin + relY * cos;

            double halfW = obstacle.width / 2;
            double halfH = obstacle.height / 2;
            double closestX = clamp(localX, -halfW, halfW);
            double closestY = clamp(localY, -halfH, halfH);
            double dx = localX - closestX;
            double dy = localY - closestY;
            double distSq = dx * dx + dy * dy;

            if (distSq <= ball.radius * ball.radius) {
                double distance = Math.sqrt(Math.max(distSq, 0.000001));
                double normalLocalX;
                double normalLocalY;

                if (distSq > 0.000001) {
                    normalLocalX = dx / distance;
                    normalLocalY = dy / distance;
                } else {
                    double penLeft = Math.abs(localX + halfW);
                    double penRight = Math.abs(halfW - localX);
                    double penTop = Math.abs(localY + halfH);
                    double penBottom = Math.abs(halfH - localY);
                    double minPen = Math.min(Math.min(penLeft, penRight), Math.min(penTop, penBottom));
                    if (minPen == penLeft) {
                        normalLocalX = -1;
                        normalLocalY = 0;
                    } else if (minPen == penRight) {
                        normalLocalX = 1;
                        normalLocalY = 0;
                    } else if (minPen == penTop) {
                        normalLocalX = 0;
                        normalLocalY = -1;
                    } else {
                        normalLocalX = 0;
                        normalLocalY = 1;
                    }
                    distance = 0;
                }

                double penetration = ball.radius - distance;
                localX += normalLocalX * penetration;
                localY += normalLocalY * penetration;

                double worldNormalX = normalLocalX * cos - normalLocalY * sin;
                double worldNormalY = normalLocalX * sin + normalLocalY * cos;
                ball.x = obstacle.x + localX * cos - localY * sin;
                ball.y = obstacle.y + localX * sin + localY * cos;

                double normalVelocity = ball.vx * worldNormalX + ball.vy * worldNormalY;
                if (normalVelocity < 0) {
                    ball.vx -= normalVelocity * worldNormalX * 1.72;
                    ball.vy -= normalVelocity * worldNormalY * 1.72;
                }

                // Let the ball slide down angled surfaces instead of sticking unnaturally on them.
                double tangentX = worldNormalY;
                double tangentY = -worldNormalX;
                if (tangentY < 0) {
                    tangentX *= -1;
                    tangentY *= -1;
                }
                double tangentVelocity = ball.vx * tangentX + ball.vy * tangentY;
                double outwardNormalVelocity = Math.max(0, ball.vx * worldNormalX + ball.vy * worldNormalY);
                double downhillBoost = Math.abs(obstacle.rotation) > 4 ? 34 + Math.abs(obstacle.rotation) * 0.45 : 0;
                tangentVelocity = tangentVelocity * 0.99 + downhillBoost;
                ball.vx = tangentX * tangentVelocity + worldNormalX * outwardNormalVelocity;
                ball.vy = tangentY * tangentVelocity + worldNormalY * outwardNormalVelocity;

                events.add(new CollisionEvent(120, "CLINK +120", obstacle.x, obstacle.y, Color.web("#d7e6ff"), false, false, false));
            }
        }
    }

    private void resolveFlipper(Ball ball, Flipper flipper) {
        Point2D closest = closestPoint(ball.x, ball.y, flipper.pivot().getX(), flipper.pivot().getY(), flipper.tip().getX(), flipper.tip().getY());
        double dx = ball.x - closest.getX();
        double dy = ball.y - closest.getY();
        double distance = Math.hypot(dx, dy);
        if (distance < ball.radius + 8 && distance > 0.001) {
            double nx = dx / distance;
            double ny = dy / distance;
            double impulse = 220 + Math.abs(flipper.angularVelocity()) * 80;
            ball.x += nx * (ball.radius + 8 - distance);
            ball.y += ny * (ball.radius + 8 - distance);
            ball.vx += nx * impulse;
            ball.vy += ny * impulse - 40;
        }
    }

    private Point2D closestPoint(double px, double py, double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double lengthSq = dx * dx + dy * dy;
        if (lengthSq == 0) {
            return new Point2D(x1, y1);
        }
        double t = ((px - x1) * dx + (py - y1) * dy) / lengthSq;
        t = clamp(t, 0, 1);
        return new Point2D(x1 + t * dx, y1 + t * dy);
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
