package com.lesotho.pinball.save;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class SaveSystem {
    private final Path savePath;

    public SaveSystem() {
        savePath = Path.of(System.getProperty("user.home"), ".kingdom-pinball-lesotho-legends", "progress.json");
    }

    public PlayerProgress loadProgress() {
        if (!Files.exists(savePath)) {
            return PlayerProgress.defaults();
        }

        try {
            String json = Files.readString(savePath, StandardCharsets.UTF_8);
            return parse(json);
        } catch (Exception ex) {
            return PlayerProgress.defaults();
        }
    }

    public void saveProgress(PlayerProgress progress) {
        try {
            Files.createDirectories(savePath.getParent());
            Files.writeString(savePath, serialize(progress), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    private String serialize(PlayerProgress progress) {
        StringBuilder builder = new StringBuilder();
        builder.append("{\n");
        builder.append("  \"unlockedLevelIndex\": ").append(progress.unlockedLevelIndex()).append(",\n");
        builder.append("  \"musicVolume\": ").append(progress.settings().musicVolume()).append(",\n");
        builder.append("  \"sfxVolume\": ").append(progress.settings().sfxVolume()).append(",\n");
        builder.append("  \"fullscreen\": ").append(progress.settings().fullscreen()).append(",\n");
        builder.append("  \"highScores\": ").append(mapToJson(progress.highScores())).append(",\n");
        builder.append("  \"starRatings\": ").append(mapToJson(progress.starRatings())).append(",\n");
        builder.append("  \"achievements\": ").append(setToJson(progress.achievements())).append("\n");
        builder.append("}\n");
        return builder.toString();
    }

    private String mapToJson(Map<String, Integer> map) {
        StringBuilder builder = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            if (!first) {
                builder.append(',');
            }
            first = false;
            builder.append('"').append(entry.getKey()).append('"').append(':').append(entry.getValue());
        }
        builder.append('}');
        return builder.toString();
    }

    private String setToJson(Set<String> values) {
        StringBuilder builder = new StringBuilder("[");
        boolean first = true;
        for (String value : values) {
            if (!first) {
                builder.append(',');
            }
            first = false;
            builder.append('"').append(value).append('"');
        }
        builder.append(']');
        return builder.toString();
    }

    private PlayerProgress parse(String json) {
        int unlocked = parseInt(json, "unlockedLevelIndex", 0);
        double music = parseDouble(json, "musicVolume", GameSettings.defaults().musicVolume());
        double sfx = parseDouble(json, "sfxVolume", GameSettings.defaults().sfxVolume());
        boolean fullscreen = json.contains("\"fullscreen\": true");
        Map<String, Integer> highScores = parseMap(json, "highScores");
        Map<String, Integer> stars = parseMap(json, "starRatings");
        Set<String> achievements = parseSet(json, "achievements");
        return new PlayerProgress(unlocked, highScores, stars, achievements, new GameSettings(music, sfx, fullscreen));
    }

    private int parseInt(String json, String key, int fallback) {
        try {
            String marker = "\"" + key + "\":";
            int start = json.indexOf(marker);
            if (start < 0) {
                return fallback;
            }
            start += marker.length();
            int end = json.indexOf(',', start);
            if (end < 0) {
                end = json.indexOf('\n', start);
            }
            return Integer.parseInt(json.substring(start, end).trim());
        } catch (Exception ex) {
            return fallback;
        }
    }

    private double parseDouble(String json, String key, double fallback) {
        try {
            String marker = "\"" + key + "\":";
            int start = json.indexOf(marker);
            if (start < 0) {
                return fallback;
            }
            start += marker.length();
            int end = json.indexOf(',', start);
            if (end < 0) {
                end = json.indexOf('\n', start);
            }
            return Double.parseDouble(json.substring(start, end).trim());
        } catch (Exception ex) {
            return fallback;
        }
    }

    private Map<String, Integer> parseMap(String json, String key) {
        Map<String, Integer> values = new HashMap<>();
        String block = parseBlock(json, key, '{', '}');
        if (block.isBlank()) {
            return values;
        }
        String[] entries = block.split(",");
        for (String entry : entries) {
            String[] parts = entry.split(":");
            if (parts.length == 2) {
                String name = parts[0].replace("\"", "").trim();
                try {
                    values.put(name, Integer.parseInt(parts[1].trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return values;
    }

    private Set<String> parseSet(String json, String key) {
        Set<String> values = new HashSet<>();
        String block = parseBlock(json, key, '[', ']');
        if (block.isBlank()) {
            return values;
        }
        String[] entries = block.split(",");
        for (String entry : entries) {
            String name = entry.replace("\"", "").trim();
            if (!name.isBlank()) {
                values.add(name);
            }
        }
        return values;
    }

    private String parseBlock(String json, String key, char open, char close) {
        String marker = "\"" + key + "\":";
        int start = json.indexOf(marker);
        if (start < 0) {
            return "";
        }
        start = json.indexOf(open, start);
        int end = json.indexOf(close, start);
        if (start < 0 || end < 0) {
            return "";
        }
        return json.substring(start + 1, end).trim();
    }
}
