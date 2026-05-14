package com.lesotho.pinball.physics;

import com.lesotho.pinball.entity.BonusZone;
import com.lesotho.pinball.entity.Bumper;
import com.lesotho.pinball.entity.Obstacle;
import com.lesotho.pinball.entity.Target;
import com.lesotho.pinball.entity.Wall;
import com.lesotho.pinball.level.Level;
import javafx.scene.paint.Color;

public final class TableFactory {
    public TableLayout create(Level level, double width, double height) {
        TableLayout layout = new TableLayout();
        layout.playfieldX = 140;
        layout.playfieldY = 70;
        layout.playfieldWidth = width - 280;
        layout.playfieldHeight = height - 130;
        createWalls(layout, level);
        createCore(layout, level);
        clearLaunchEntry(layout);
        rebalanceFlowObstacles(layout, level);
        addDistrictIdentity(layout, level);
        return layout;
    }

    private void createWalls(TableLayout layout, Level level) {
        double x = layout.playfieldX;
        double y = layout.playfieldY;
        double w = layout.playfieldWidth;
        double h = layout.playfieldHeight;
        double stage = level.orderIndex();
        double leftGuideStartY = y + 50 + stage * 3;
        double rightGuideStartY = y + 48 + stage * 4;
        double funnelStartY = y + h * (0.62 - Math.min(0.12, stage * 0.01));
        double funnelBottomY = y + h - 42;
        double leftFunnelTopX = x + 28 + stage * 2;
        double leftFunnelBottomX = x + w * (0.23 + stage * 0.008);
        double rightFunnelTopX = x + w - 26 - stage * 2;
        double rightFunnelBottomX = x + w * (0.77 - stage * 0.008);
        double leftInnerShelfX = x + w * (0.31 + Math.min(0.05, stage * 0.005));
        double rightInnerShelfX = x + w * (0.69 - Math.min(0.05, stage * 0.005));

        layout.walls.add(new Wall(x, y + 30, x, funnelStartY - 14, 1.0));
        layout.walls.add(new Wall(x + w, y + 30, x + w, funnelStartY - 14, 1.0));
        layout.walls.add(new Wall(leftFunnelTopX, leftGuideStartY, x + w * 0.12, y + h * 0.42, 1.02));
        layout.walls.add(new Wall(x + w * 0.12, y + h * 0.42, x + w * 0.19, y + h * 0.58, 1.02));
        layout.walls.add(new Wall(rightFunnelTopX, rightGuideStartY, x + w * 0.88, y + h * 0.40, 1.02));
        layout.walls.add(new Wall(x + w * 0.88, y + h * 0.40, x + w * 0.80, y + h * 0.57, 1.02));

        layout.walls.add(new Wall(leftFunnelTopX, funnelStartY, leftFunnelBottomX, funnelBottomY, 1.01));
        layout.walls.add(new Wall(rightFunnelTopX, funnelStartY, rightFunnelBottomX, funnelBottomY, 1.01));
        layout.walls.add(new Wall(x + 82, y + h - 54, leftInnerShelfX, y + h - 54, 1.0));
        layout.walls.add(new Wall(rightInnerShelfX, y + h - 54, x + w - 82, y + h - 54, 1.0));

        double shooterLeft = x + w * 0.47;
        double shooterRight = shooterLeft + 44;
        layout.shooterLaneX = shooterLeft;
        layout.shooterLaneY = y + 8;
        layout.shooterLaneWidth = shooterRight - shooterLeft;
        layout.shooterLaneHeight = 118;
        layout.shooterSpawnX = shooterLeft + layout.shooterLaneWidth * 0.50;
        layout.shooterSpawnY = layout.shooterLaneY + 30;
        layout.walls.add(new Wall(shooterLeft, layout.shooterLaneY, shooterLeft, layout.shooterLaneY + layout.shooterLaneHeight, 1.0));
        layout.walls.add(new Wall(shooterRight, layout.shooterLaneY, shooterRight, layout.shooterLaneY + layout.shooterLaneHeight, 1.0));
        layout.walls.add(new Wall(shooterLeft, layout.shooterLaneY, shooterRight, layout.shooterLaneY, 1.0));
        layout.walls.add(new Wall(x + 50, y, shooterLeft - 10, y, 1.0));
        layout.walls.add(new Wall(shooterRight + 10, y, x + w - 50, y, 1.0));

        layout.walls.add(new Wall(x + 50, y, x + 220, y - 16, 1.0));
        layout.walls.add(new Wall(x + 220, y - 16, x + w - 220, y - 16, 1.0));
        layout.walls.add(new Wall(x + w - 220, y - 16, x + w - 50, y, 1.0));
    }

    private void createCore(TableLayout layout, Level level) {
        int stage = level.orderIndex();
        Color glow = level.palette().glow();
        double x = layout.playfieldX;
        double y = layout.playfieldY;
        double w = layout.playfieldWidth;
        double h = layout.playfieldHeight;
        double speed = level.ballSpeedMultiplier();
        double bumperImpulse = 360 + stage * 18;

        layout.bumpers.add(new Bumper(x + w * 0.32, y + h * 0.24, 26, bumperImpulse * speed, 600 + stage * 40, glow));
        layout.bumpers.add(new Bumper(x + w * 0.50, y + h * 0.17, 24, (bumperImpulse - 12) * speed, 750 + stage * 50, level.palette().accent()));
        layout.bumpers.add(new Bumper(x + w * 0.68, y + h * 0.24, 26, bumperImpulse * speed, 600 + stage * 40, glow));
        layout.bumpers.add(new Bumper(x + w * 0.25, y + h * 0.45, 22, (bumperImpulse - 38) * speed, 900 + stage * 60, level.palette().accent()));
        layout.bumpers.add(new Bumper(x + w * 0.75, y + h * 0.45, 22, (bumperImpulse - 38) * speed, 900 + stage * 60, level.palette().accent()));

        if (stage == 0) {
            layout.obstacles.add(new Obstacle(x + w * 0.18, y + h * 0.31, 96, 18, -16, Color.color(1, 1, 1, 0.66)));
            layout.obstacles.add(new Obstacle(x + w * 0.72, y + h * 0.35, 104, 18, 18, Color.color(1, 1, 1, 0.66)));
            layout.obstacles.add(new Obstacle(x + w * 0.24, y + h * 0.63, 98, 16, 22, Color.color(1, 1, 1, 0.60)));
            layout.obstacles.add(new Obstacle(x + w * 0.76, y + h * 0.63, 98, 16, -22, Color.color(1, 1, 1, 0.60)));
        }

        layout.targets.add(new Target(x + w * 0.21, y + h * 0.18, 16, 1200, level.palette().accent()));
        layout.targets.add(new Target(x + w * 0.79, y + h * 0.18, 16, 1200, level.palette().accent()));
        layout.targets.add(new Target(x + w * 0.50, y + h * 0.34, 18, 1600, glow));

        if (level.supportsMultiball()) {
            layout.targets.add(new Target(x + w * 0.50, y + h * 0.57, 20, 2200, level.palette().danger()));
        }
        if (level.difficulty() > 1.3) {
            layout.bumpers.add(new Bumper(x + w * 0.50, y + h * 0.49, 18, 410 * speed, 1250, level.palette().danger()));
        }

        addDistrictChallenge(layout, level);
    }

    private void addDistrictChallenge(TableLayout layout, Level level) {
        switch (level.orderIndex()) {
            case 0 -> {
                addObstacle(layout, 0.46, 0.68, 116, 18, -24);
            }
            case 1 -> {
                addObstacle(layout, 0.42, 0.30, 132, 18, -32);
                addObstacle(layout, 0.58, 0.55, 112, 18, 28);
                addTarget(layout, level, 0.50, 0.49, 18, 1500);
            }
            case 2 -> {
                addGate(layout, 0.34, 0.53, 0.66, 0.53);
                addObstacle(layout, 0.28, 0.66, 152, 20, 24);
                addObstacle(layout, 0.72, 0.63, 152, 20, -24);
            }
            case 3 -> {
                addGate(layout, 0.39, 0.47, 0.61, 0.47);
                addTarget(layout, level, 0.35, 0.36, 16, 1700);
                addTarget(layout, level, 0.65, 0.36, 16, 1700);
                addBumper(layout, level, 0.50, 0.60, 20, 470, 1450);
            }
            case 4 -> {
                addObstacle(layout, 0.50, 0.27, 170, 18, 0);
                addObstacle(layout, 0.28, 0.51, 142, 18, -30);
                addObstacle(layout, 0.72, 0.51, 142, 18, 30);
                addTarget(layout, level, 0.50, 0.41, 18, 1850);
            }
            case 5 -> {
                addGate(layout, 0.31, 0.41, 0.69, 0.41);
                addGate(layout, 0.35, 0.63, 0.65, 0.63);
                addObstacle(layout, 0.50, 0.54, 168, 18, 0);
                addTarget(layout, level, 0.25, 0.27, 16, 1900);
                addTarget(layout, level, 0.75, 0.27, 16, 1900);
            }
            case 6 -> {
                addBumper(layout, level, 0.38, 0.58, 18, 520, 1600);
                addBumper(layout, level, 0.62, 0.58, 18, 520, 1600);
                addObstacle(layout, 0.50, 0.34, 188, 18, 0);
                addObstacle(layout, 0.50, 0.69, 188, 18, 0);
                addTarget(layout, level, 0.50, 0.48, 20, 2200);
            }
            case 7 -> {
                addGate(layout, 0.28, 0.36, 0.72, 0.36);
                addGate(layout, 0.28, 0.56, 0.72, 0.56);
                addObstacle(layout, 0.24, 0.46, 134, 18, 32);
                addObstacle(layout, 0.76, 0.46, 134, 18, -32);
                addTarget(layout, level, 0.50, 0.24, 18, 2100);
                addTarget(layout, level, 0.50, 0.66, 18, 2100);
            }
            case 8 -> {
                addBumper(layout, level, 0.32, 0.36, 18, 540, 1700);
                addBumper(layout, level, 0.68, 0.36, 18, 540, 1700);
                addBumper(layout, level, 0.50, 0.56, 20, 560, 1850);
                addObstacle(layout, 0.50, 0.28, 210, 18, 0);
                addObstacle(layout, 0.50, 0.70, 210, 18, 0);
                addTarget(layout, level, 0.24, 0.50, 16, 2400);
                addTarget(layout, level, 0.76, 0.50, 16, 2400);
            }
            case 9 -> {
                addObstacle(layout, 0.34, 0.72, 176, 18, 24);
                addObstacle(layout, 0.66, 0.72, 176, 18, -24);
                addBumper(layout, level, 0.50, 0.38, 18, 600, 1900);
                addBumper(layout, level, 0.40, 0.54, 18, 580, 1850);
                addBumper(layout, level, 0.60, 0.54, 18, 580, 1850);
                addTarget(layout, level, 0.50, 0.21, 18, 2500);
                addTarget(layout, level, 0.28, 0.47, 16, 2200);
                addTarget(layout, level, 0.72, 0.47, 16, 2200);
            }
            default -> {
            }
        }
    }

    private void addGate(TableLayout layout, double leftX, double y, double rightX, double sameY) {
        double px = layout.playfieldX + layout.playfieldWidth * leftX;
        double py = layout.playfieldY + layout.playfieldHeight * y;
        double qx = layout.playfieldX + layout.playfieldWidth * rightX;
        double qy = layout.playfieldY + layout.playfieldHeight * sameY;
        layout.walls.add(new Wall(px, py, qx, qy, 1.02));
    }

    private void addObstacle(TableLayout layout, double xRatio, double yRatio, double width, double height, double rotation) {
        double x = layout.playfieldX + layout.playfieldWidth * xRatio;
        double y = layout.playfieldY + layout.playfieldHeight * yRatio;
        layout.obstacles.add(new Obstacle(x, y, width, height, rotation, Color.color(1, 1, 1, 0.66)));
    }

    private void addMovingObstacle(
        TableLayout layout,
        double xRatio,
        double yRatio,
        double width,
        double height,
        double rotation,
        double moveX,
        double moveY,
        double speed,
        double spin,
        double alpha
    ) {
        double x = layout.playfieldX + layout.playfieldWidth * xRatio;
        double y = layout.playfieldY + layout.playfieldHeight * yRatio;
        layout.obstacles.add(new Obstacle(x, y, width, height, rotation, moveX, moveY, speed, spin, Color.color(1, 1, 1, Math.max(0.58, alpha))));
    }

    private void addTarget(TableLayout layout, Level level, double xRatio, double yRatio, double radius, int score) {
        double x = layout.playfieldX + layout.playfieldWidth * xRatio;
        double y = layout.playfieldY + layout.playfieldHeight * yRatio;
        layout.targets.add(new Target(x, y, radius, score, level.palette().danger()));
    }

    private void addBumper(TableLayout layout, Level level, double xRatio, double yRatio, double radius, double impulse, int score) {
        double x = layout.playfieldX + layout.playfieldWidth * xRatio;
        double y = layout.playfieldY + layout.playfieldHeight * yRatio;
        layout.bumpers.add(new Bumper(x, y, radius, impulse * level.ballSpeedMultiplier(), score, level.palette().danger()));
    }

    private void clearLaunchEntry(TableLayout layout) {
        double laneCenterX = layout.shooterLaneX + layout.shooterLaneWidth / 2.0;
        double corridorHalfWidth = 74;
        double corridorTop = layout.shooterLaneY + layout.shooterLaneHeight - 10;
        double corridorBottom = layout.playfieldY + layout.playfieldHeight * 0.36;

        layout.obstacles.removeIf(obstacle ->
            obstacle.y < corridorBottom &&
            Math.abs(obstacle.x - laneCenterX) < corridorHalfWidth + obstacle.width / 2.0
        );

        layout.targets.removeIf(target ->
            target.y > corridorTop &&
            target.y < corridorBottom &&
            Math.abs(target.x - laneCenterX) < corridorHalfWidth + target.radius
        );

        layout.bumpers.removeIf(bumper ->
            bumper.y > corridorTop &&
            bumper.y < corridorBottom &&
            Math.abs(bumper.x - laneCenterX) < corridorHalfWidth + bumper.radius
        );
    }

    private void rebalanceFlowObstacles(TableLayout layout, Level level) {
        double centerX = layout.playfieldX + layout.playfieldWidth * 0.50;
        double lowerFlowTop = layout.playfieldY + layout.playfieldHeight * 0.46;
        double lowerFlowBottom = layout.playfieldY + layout.playfieldHeight * 0.80;
        double centerClearHalfWidth = 96;

        layout.obstacles.removeIf(obstacle ->
            obstacle.y > lowerFlowTop &&
            obstacle.y < lowerFlowBottom &&
            Math.abs(obstacle.x - centerX) < centerClearHalfWidth
        );

        layout.targets.removeIf(target ->
            target.y > lowerFlowTop &&
            target.y < lowerFlowBottom &&
            Math.abs(target.x - centerX) < 54
        );

        double x = layout.playfieldX;
        double y = layout.playfieldY;
        double w = layout.playfieldWidth;
        double h = layout.playfieldHeight;
        double intensity = Math.min(1.0, 0.55 + level.orderIndex() * 0.05);
        double alpha = 0.32 + intensity * 0.08;
    }

    private void addDistrictIdentity(TableLayout layout, Level level) {
        double centerX = layout.playfieldX + layout.playfieldWidth * 0.50;
        double centerTop = layout.playfieldY + layout.playfieldHeight * 0.32;
        double centerBottom = layout.playfieldY + layout.playfieldHeight * 0.74;
        double centerBand = 130;

        layout.obstacles.removeIf(obstacle ->
            obstacle.y > centerTop &&
            obstacle.y < centerBottom &&
            Math.abs(obstacle.x - centerX) < centerBand
        );

        layout.bumpers.removeIf(bumper ->
            bumper.y > centerTop &&
            bumper.y < centerBottom &&
            Math.abs(bumper.x - centerX) < 120
        );

        layout.targets.removeIf(target ->
            target.y > centerTop &&
            target.y < centerBottom &&
            Math.abs(target.x - centerX) < 110
        );

        switch (level.orderIndex()) {
            case 0 -> addBereaSignature(layout, level);
            case 1 -> addLeribeSignature(layout, level);
            case 2 -> addBothaBotheSignature(layout, level);
            case 3 -> addMokhotlongSignature(layout, level);
            case 4 -> addThabaTsekaSignature(layout, level);
            case 5 -> addQachasNekSignature(layout, level);
            case 6 -> addQuthingSignature(layout, level);
            case 7 -> addMohalesHoekSignature(layout, level);
            case 8 -> addMafetengSignature(layout, level);
            case 9 -> addMaseruSignature(layout, level);
            default -> {
            }
        }
    }

    private void addBereaSignature(TableLayout layout, Level level) {
        addObstacle(layout, 0.50, 0.37, 92, 16, -6);
        addTarget(layout, level, 0.44, 0.46, 15, 1550);
        addTarget(layout, level, 0.58, 0.60, 15, 1550);
    }

    private void addLeribeSignature(TableLayout layout, Level level) {
        addMovingObstacle(layout, 0.40, 0.63, 68, 16, 24, 18, 0, 1.2, 12, 0.24);
        addMovingObstacle(layout, 0.60, 0.40, 68, 16, -24, -18, 0, 1.2, -12, 0.24);
        addTarget(layout, level, 0.50, 0.58, 16, 1700);
    }

    private void addBothaBotheSignature(TableLayout layout, Level level) {
        addTarget(layout, level, 0.50, 0.44, 16, 1800);
    }

    private void addMokhotlongSignature(TableLayout layout, Level level) {
        addBumper(layout, level, 0.42, 0.44, 18, 500, 1500);
        addBumper(layout, level, 0.58, 0.60, 18, 500, 1500);
        addMovingObstacle(layout, 0.50, 0.52, 96, 14, 0, 22, 0, 1.3, 14, 0.22);
        addTarget(layout, level, 0.50, 0.36, 15, 1750);
    }

    private void addThabaTsekaSignature(TableLayout layout, Level level) {
        addMovingObstacle(layout, 0.34, 0.40, 104, 16, 32, 12, 14, 1.45, 18, 0.24);
        addMovingObstacle(layout, 0.66, 0.64, 104, 16, -32, -12, -14, 1.45, -18, 0.24);
        addGate(layout, 0.28, 0.56, 0.44, 0.48);
        addGate(layout, 0.72, 0.56, 0.56, 0.48);
        addTarget(layout, level, 0.50, 0.52, 17, 1900);
    }

    private void addQachasNekSignature(TableLayout layout, Level level) {
        addGate(layout, 0.30, 0.41, 0.70, 0.41);
        addGate(layout, 0.34, 0.66, 0.66, 0.66);
        addMovingObstacle(layout, 0.50, 0.54, 84, 14, 0, 0, 16, 1.45, 18, 0.22);
        addTarget(layout, level, 0.38, 0.54, 15, 1800);
        addTarget(layout, level, 0.62, 0.54, 15, 1800);
    }

    private void addQuthingSignature(TableLayout layout, Level level) {
        addMovingObstacle(layout, 0.50, 0.42, 132, 16, 0, 28, 0, 1.55, 22, 0.24);
        addMovingObstacle(layout, 0.50, 0.66, 132, 16, 0, -28, 0, 1.55, -22, 0.24);
        addBumper(layout, level, 0.40, 0.54, 18, 540, 1650);
        addBumper(layout, level, 0.60, 0.54, 18, 540, 1650);
    }

    private void addMohalesHoekSignature(TableLayout layout, Level level) {
        addGate(layout, 0.28, 0.36, 0.72, 0.36);
        addMovingObstacle(layout, 0.32, 0.56, 82, 16, 30, 0, 18, 1.6, 20, 0.24);
        addMovingObstacle(layout, 0.68, 0.56, 82, 16, -30, 0, -18, 1.6, -20, 0.24);
        addTarget(layout, level, 0.50, 0.66, 18, 2050);
    }

    private void addMafetengSignature(TableLayout layout, Level level) {
        addBumper(layout, level, 0.35, 0.42, 18, 560, 1700);
        addBumper(layout, level, 0.65, 0.42, 18, 560, 1700);
        addBumper(layout, level, 0.50, 0.60, 20, 590, 1850);
        addTarget(layout, level, 0.50, 0.48, 17, 2200);
    }

    private void addMaseruSignature(TableLayout layout, Level level) {
        addMovingObstacle(layout, 0.34, 0.66, 124, 16, 24, 16, 18, 1.75, 24, 0.24);
        addMovingObstacle(layout, 0.66, 0.66, 124, 16, -24, -16, -18, 1.75, -24, 0.24);
        addBumper(layout, level, 0.50, 0.42, 18, 620, 2000);
        addTarget(layout, level, 0.50, 0.58, 18, 2400);
    }
}
