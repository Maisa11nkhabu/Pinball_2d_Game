package com.lesotho.pinball.save;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public record PlayerProgress(
    int unlockedLevelIndex,
    Map<String, Integer> highScores,
    Map<String, Integer> starRatings,
    Set<String> achievements,
    GameSettings settings
) {
    public static PlayerProgress defaults() {
        return new PlayerProgress(0, new HashMap<>(), new HashMap<>(), new HashSet<>(), GameSettings.defaults());
    }
}
