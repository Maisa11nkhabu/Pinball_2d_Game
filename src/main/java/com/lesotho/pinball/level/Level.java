package com.lesotho.pinball.level;

import java.util.List;

public record Level(
    String id,
    String displayName,
    int orderIndex,
    String backgroundPath,
    String musicKey,
    DistrictPalette palette,
    double difficulty,
    double ballSpeedMultiplier,
    int oneStarScore,
    int twoStarScore,
    int threeStarScore,
    boolean supportsMultiball,
    boolean hasSecretZone,
    List<String> obstacleTags
) {
}
