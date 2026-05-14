package com.lesotho.pinball.engine;

import com.lesotho.pinball.level.Level;

public record GameState(
    Level level,
    int score,
    int ballsRemaining,
    int comboMultiplier,
    boolean paused,
    boolean gameOver,
    boolean levelComplete,
    boolean dangerActive
) {
}
