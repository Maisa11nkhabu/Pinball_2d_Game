package com.lesotho.pinball.engine;

import com.lesotho.pinball.audio.AudioManager;
import com.lesotho.pinball.entity.Ball;
import com.lesotho.pinball.entity.BonusZone;
import com.lesotho.pinball.entity.Bumper;
import com.lesotho.pinball.entity.Flipper;
import com.lesotho.pinball.entity.Plunger;
import com.lesotho.pinball.entity.Target;
import com.lesotho.pinball.fx.ParticleSystem;
import com.lesotho.pinball.level.Level;
import com.lesotho.pinball.physics.CollisionEvent;
import com.lesotho.pinball.physics.PhysicsEngine;
import com.lesotho.pinball.physics.TableFactory;
import com.lesotho.pinball.physics.TableLayout;
import com.lesotho.pinball.ui.UIManager;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;

public final class GameEngine {
    private final PhysicsEngine physicsEngine = new PhysicsEngine();
    private final TableFactory tableFactory = new TableFactory();
    private final ParticleSystem particleSystem = new ParticleSystem();
    private final UIManager uiManager = new UIManager();
    private final AudioManager audioManager;

    private TableLayout tableLayout;
    private Level currentLevel;
    private Ball ball;
    private Ball bonusBall;
    private Flipper leftFlipper;
    private Flipper rightFlipper;
    private final Plunger plunger = new Plunger();
    private final Set<String> sessionAchievements = new HashSet<>();

    private int score;
    private int ballsRemaining;
    private int comboMultiplier;
    private double comboTimer;
    private boolean paused;
    private boolean gameOver;
    private boolean levelComplete;
    private boolean launchReady;
    private boolean multiballUsed;
    private long lastNano;
    private double dangerPulse;
    private double elapsedTime;
    private Consumer<GameResult> gameResultHandler;
    private AnimationTimer timer;

    public GameEngine(AudioManager audioManager) {
        this.audioManager = audioManager;
    }

    public void setOnGameResult(Consumer<GameResult> gameResultHandler) {
        this.gameResultHandler = gameResultHandler;
    }

    public void loadLevel(Level level, double width, double height) {
        currentLevel = level;
        tableLayout = tableFactory.create(level, width, height);
        leftFlipper = new Flipper(new Point2D(tableLayout.playfieldX + tableLayout.playfieldWidth * 0.35, tableLayout.playfieldY + tableLayout.playfieldHeight - 92), 118, 25, -25, true, level.palette().accent());
        rightFlipper = new Flipper(new Point2D(tableLayout.playfieldX + tableLayout.playfieldWidth * 0.65, tableLayout.playfieldY + tableLayout.playfieldHeight - 92), 118, 155, 205, false, level.palette().accent());
        restartLevel();
    }

    public void attachLoop(Consumer<Double> redraw) {
        stop();
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNano == 0) {
                    lastNano = now;
                    return;
                }
                double delta = Math.min(0.033, (now - lastNano) / 1_000_000_000.0);
                lastNano = now;
                update(delta);
                redraw.accept(delta);
            }
        };
        timer.start();
    }

    public void stop() {
        if (timer != null) {
            timer.stop();
        }
        lastNano = 0;
    }

    public void restartLevel() {
        ballsRemaining = startingBalls();
        score = 0;
        comboMultiplier = 1;
        comboTimer = 0;
        paused = false;
        gameOver = false;
        levelComplete = false;
        multiballUsed = false;
        elapsedTime = 0;
        sessionAchievements.clear();
        uiManager.showToast(currentLevel.displayName() + " awakens");
        updateObstacles();
        spawnBall();
        bonusBall = null;
    }

    private void spawnBall() {
        int usedBalls = Math.max(0, 3 - ballsRemaining);
        ball = new Ball(tableLayout.shooterSpawnX, tableLayout.shooterSpawnY, 12, ballColorForTurn(usedBalls));
        ball.vx = 0;
        ball.vy = 0;
        launchReady = true;
    }

    public void update(double deltaSeconds) {
        leftFlipper.update(deltaSeconds);
        rightFlipper.update(deltaSeconds);
        plunger.update(deltaSeconds);
        particleSystem.update(deltaSeconds);
        uiManager.update(deltaSeconds);
        dangerPulse = Math.max(0, dangerPulse - deltaSeconds * 0.75);
        elapsedTime += deltaSeconds;
        updateObstacles();

        decayVisuals(deltaSeconds);

        if (paused || gameOver || levelComplete) {
            return;
        }

        comboTimer = Math.max(0, comboTimer - deltaSeconds);
        if (comboTimer == 0) {
            comboMultiplier = 1;
        }

        if (!launchReady) {
            applyBallUpdate(ball, deltaSeconds);
            if (bonusBall != null) {
                applyBallUpdate(bonusBall, deltaSeconds);
            }
        }

        if (ball != null && ball.y > tableLayout.playfieldY + tableLayout.playfieldHeight + 40) {
            loseBall();
        }
        if (bonusBall != null && bonusBall.y > tableLayout.playfieldY + tableLayout.playfieldHeight + 40) {
            bonusBall = null;
        }

        if (score >= completionThreshold()) {
            levelComplete = true;
            sessionAchievements.add("clear-" + currentLevel.id());
            if (stars() == 3) {
                sessionAchievements.add("triple-star-" + currentLevel.id());
            }
            audioManager.playVictory();
            uiManager.showToast(currentLevel.displayName() + " conquered");
            if (gameResultHandler != null) {
                gameResultHandler.accept(new GameResult(score, true, stars(), Set.copyOf(sessionAchievements)));
            }
        }
    }

    private void applyBallUpdate(Ball activeBall, double deltaSeconds) {
        List<CollisionEvent> events = physicsEngine.update(activeBall, tableLayout, leftFlipper, rightFlipper, deltaSeconds, currentLevel.ballSpeedMultiplier());
        for (CollisionEvent event : events) {
            if (event.score() > 0) {
                int scaled = event.score() * comboMultiplier;
                score += scaled;
                comboMultiplier = Math.min(8, comboMultiplier + 1);
                comboTimer = 1.45;
                uiManager.addFloatingText(event.label(), event.x(), event.y(), event.color());
                boolean minorCollision = !event.strongHit() && !event.targetHit() && !event.secret();
                int particleCount = event.strongHit() ? 14 : minorCollision ? 5 : 8;
                double particleSpeed = event.strongHit() ? 150 : minorCollision ? 56 : 90;
                particleSystem.burst(event.x(), event.y(), event.color(), particleCount, particleSpeed);
                if (event.strongHit()) {
                    audioManager.playBumper();
                    dangerPulse = 0.4;
                } else if (event.targetHit()) {
                    audioManager.playTarget();
                }
                if (event.secret()) {
                    sessionAchievements.add("secret-" + currentLevel.id());
                }
            }
        }

        if (currentLevel.supportsMultiball() && !multiballUsed && score >= currentLevel.twoStarScore()) {
            bonusBall = new Ball(activeBall.x - 20, activeBall.y, 11, currentLevel.palette().accent());
            bonusBall.vx = -activeBall.vx * 0.9;
            bonusBall.vy = activeBall.vy * 0.9;
            multiballUsed = true;
            sessionAchievements.add("multiball-" + currentLevel.id());
            uiManager.showToast("Multiball surge");
        }
    }

    private void loseBall() {
        ballsRemaining--;
        comboMultiplier = 1;
        comboTimer = 0;
        if (ballsRemaining <= 0) {
            gameOver = true;
            audioManager.playGameOver();
            if (gameResultHandler != null) {
                gameResultHandler.accept(new GameResult(score, false, stars(), Set.copyOf(sessionAchievements)));
            }
        } else {
            uiManager.showToast("Ball lost");
            spawnBall();
        }
    }

    private void decayVisuals(double deltaSeconds) {
        for (Bumper bumper : tableLayout.bumpers) {
            bumper.glow = Math.max(0, bumper.glow - deltaSeconds * 2.2);
        }
        for (Target target : tableLayout.targets) {
            target.flash = Math.max(0, target.flash - deltaSeconds * 1.8);
            if (!target.lit && target.flash <= 0.05) {
                target.lit = true;
            }
        }
        for (BonusZone zone : tableLayout.bonusZones) {
            zone.flash = Math.max(0, zone.flash - deltaSeconds * 1.6);
        }
    }

    public void startPlungerCharge() {
        if (launchReady) {
            plunger.startCharge();
        }
    }

    public void releasePlunger() {
        if (launchReady) {
            double power = plunger.consumeLaunchPower();
            double launchBoost = 420 + currentLevel.orderIndex() * 24;
            ball.vy = launchBoost + 520 * power;
            ball.vx = (power - 0.5) * 36;
            launchReady = false;
            audioManager.playLaunch();
            particleSystem.burst(ball.x, ball.y + 20, currentLevel.palette().glow(), 18, 220);
        }
    }

    public void setLeftFlipper(boolean engaged) {
        leftFlipper.setEngaged(engaged);
        if (engaged) {
            audioManager.playFlipper();
        }
    }

    public void setRightFlipper(boolean engaged) {
        rightFlipper.setEngaged(engaged);
        if (engaged) {
            audioManager.playFlipper();
        }
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        paused = false;
    }

    public void returnToMap() {
        stop();
    }

    public GameState snapshot() {
        return new GameState(currentLevel, score, ballsRemaining, comboMultiplier, paused, gameOver, levelComplete, ball != null && ball.y > tableLayout.playfieldY + tableLayout.playfieldHeight * 0.70 || dangerPulse > 0.1);
    }

    public int stars() {
        if (score >= currentLevel.threeStarScore()) {
            return 3;
        }
        if (score >= currentLevel.twoStarScore()) {
            return 2;
        }
        if (score >= currentLevel.oneStarScore()) {
            return 1;
        }
        return 0;
    }

    private int startingBalls() {
        return 3;
    }

    private int completionThreshold() {
        return currentLevel.threeStarScore();
    }

    private void updateObstacles() {
        for (var obstacle : tableLayout.obstacles) {
            obstacle.update(elapsedTime);
        }
    }

    private Color ballColorForTurn(int usedBalls) {
        return switch (usedBalls) {
            case 0 -> Color.web("#f8f6ff");
            case 1 -> Color.web("#7ef7ff");
            default -> Color.web("#ffd166");
        };
    }

    public Ball primaryBall() {
        return ball;
    }

    public Ball bonusBall() {
        return bonusBall;
    }

    public Flipper leftFlipper() {
        return leftFlipper;
    }

    public Flipper rightFlipper() {
        return rightFlipper;
    }

    public Plunger plunger() {
        return plunger;
    }

    public TableLayout tableLayout() {
        return tableLayout;
    }

    public ParticleSystem particleSystem() {
        return particleSystem;
    }

    public UIManager uiManager() {
        return uiManager;
    }

    public Set<String> sessionAchievements() {
        return sessionAchievements;
    }
}
