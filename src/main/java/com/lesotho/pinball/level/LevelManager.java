package com.lesotho.pinball.level;

import com.lesotho.pinball.save.GameSettings;
import com.lesotho.pinball.save.PlayerProgress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.scene.paint.Color;

public final class LevelManager {
    private final List<Level> levels;
    private final List<MapNode> mapNodes;
    private PlayerProgress progress;

    public LevelManager(PlayerProgress progress) {
        this.progress = progress;
        this.levels = buildLevels();
        this.mapNodes = List.of(
            new MapNode(0.28, 0.86),
            new MapNode(0.40, 0.77),
            new MapNode(0.57, 0.69),
            new MapNode(0.69, 0.59),
            new MapNode(0.60, 0.49),
            new MapNode(0.74, 0.40),
            new MapNode(0.57, 0.31),
            new MapNode(0.39, 0.23),
            new MapNode(0.56, 0.15),
            new MapNode(0.37, 0.08)
        );
    }

    public List<Level> getLevels() {
        return levels;
    }

    public List<MapNode> getMapNodes() {
        return mapNodes;
    }

    public PlayerProgress getProgress() {
        return progress;
    }

    public boolean isUnlocked(int index) {
        return index <= progress.unlockedLevelIndex();
    }

    public int starsFor(Level level) {
        return progress.starRatings().getOrDefault(level.id(), 0);
    }

    public int highScoreFor(Level level) {
        return progress.highScores().getOrDefault(level.id(), 0);
    }

    public Level nextLevel(Level current) {
        int nextIndex = current.orderIndex() + 1;
        if (nextIndex >= levels.size()) {
            return null;
        }
        return levels.get(nextIndex);
    }

    public void updateSettings(GameSettings settings) {
        progress = new PlayerProgress(
            progress.unlockedLevelIndex(),
            progress.highScores(),
            progress.starRatings(),
            progress.achievements(),
            settings
        );
    }

    public void recordResult(Level level, int score, Set<String> earnedAchievements) {
        Map<String, Integer> highScores = progress.highScores();
        Map<String, Integer> stars = progress.starRatings();
        int existingScore = highScores.getOrDefault(level.id(), 0);
        if (score > existingScore) {
            highScores.put(level.id(), score);
        }

        int earnedStars = score >= level.threeStarScore() ? 3 : score >= level.twoStarScore() ? 2 : score >= level.oneStarScore() ? 1 : 0;
        stars.put(level.id(), Math.max(stars.getOrDefault(level.id(), 0), earnedStars));
        progress.achievements().addAll(earnedAchievements);
        int unlocked = Math.max(progress.unlockedLevelIndex(), Math.min(level.orderIndex(), levels.size() - 1));
        progress = new PlayerProgress(unlocked, highScores, stars, progress.achievements(), progress.settings());
    }

    private List<Level> buildLevels() {
        List<Level> list = new ArrayList<>();
        list.add(new Level("berea", "Berea", 0, "/images/Berea level.png", "savanna-dawn", palette("#f6c453", "#ff9561", "#ff3f5e", "#ffe08a"), 0.95, 1.00, 100000, 150000, 200000, false, false, List.of("farm-lanes", "pasture-bumpers")));
        list.add(new Level("leribe", "Leribe", 1, "/images/Leribe level.png", "forest-river", palette("#7fe7ff", "#80ffbe", "#ffce73", "#d6f3ff"), 1.05, 1.05, 120000, 180000, 240000, false, false, List.of("bridge-targets", "river-split")));
        list.add(new Level("botha-bothe", "Botha-Bothe", 2, "/images/Botha Buthe level.png", "stone-pass", palette("#c5d0ff", "#b0ff6f", "#ff8b5c", "#eff2ff"), 1.12, 1.09, 140000, 210000, 280000, false, true, List.of("rock-gates", "tight-caroms")));
        list.add(new Level("mokhotlong", "Mokhotlong", 3, "/images/Mokhotlong level.png", "ice-frontier", palette("#9be7ff", "#f4fcff", "#7bc4ff", "#e3fdff"), 1.18, 1.14, 160000, 240000, 320000, false, true, List.of("slick-lanes", "ice-bumpers")));
        list.add(new Level("thaba-tseka", "Thaba-Tseka", 4, "/images/Thaba Tseka level.png", "campfire-cliffs", palette("#9fffbe", "#5affb8", "#ff7d4c", "#dffff4"), 1.26, 1.18, 180000, 270000, 360000, false, true, List.of("cliff-shots", "precision-spinners")));
        list.add(new Level("qachas-nek", "Qacha's Nek", 5, "/images/Qacha's Nek level.png", "mist-echo", palette("#9bc7ff", "#89ffea", "#ff5f7d", "#dbe7ff"), 1.33, 1.22, 200000, 300000, 400000, false, true, List.of("mist-portals", "combo-forest")));
        list.add(new Level("quthing", "Quthing", 6, "/images/Quthing level.png", "sunset-canyon", palette("#ffbf69", "#ff7d6b", "#ff4564", "#ffe3a3"), 1.42, 1.27, 225000, 340000, 450000, true, true, List.of("canyon-boosts", "power-rings")));
        list.add(new Level("mohales-hoek", "Mohale's Hoek", 7, "/images/Mohale's hoek level.png", "village-currents", palette("#ffd67a", "#61e294", "#ff5c5c", "#fff0af"), 1.50, 1.31, 250000, 380000, 500000, true, true, List.of("branch-lanes", "river-returns")));
        list.add(new Level("mafeteng", "Mafeteng", 8, "/images/Mafeteng level.png", "harvest-loop", palette("#d4ff7a", "#f7b733", "#ff5e62", "#fbffd1"), 1.58, 1.35, 280000, 420000, 560000, true, true, List.of("loop-farms", "multiball-silos")));
        list.add(new Level("maseru", "Maseru", 9, "/images/Maseru level.png", "capital-neon", palette("#7efcff", "#ffd86f", "#ff4f87", "#edf9ff"), 1.70, 1.40, 320000, 480000, 640000, true, true, List.of("capital-core", "finale-combos")));
        return list;
    }

    private DistrictPalette palette(String glow, String accent, String danger, String lane) {
        return new DistrictPalette(Color.web(glow), Color.web(accent), Color.web(danger), Color.web(lane));
    }
}
