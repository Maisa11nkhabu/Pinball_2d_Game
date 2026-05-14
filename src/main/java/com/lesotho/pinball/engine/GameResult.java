package com.lesotho.pinball.engine;

import java.util.Set;

public record GameResult(int score, boolean completed, int stars, Set<String> achievements) {
}
