package com.lesotho.pinball.save;

public record GameSettings(double musicVolume, double sfxVolume, boolean fullscreen) {
    public static GameSettings defaults() {
        return new GameSettings(0.65, 0.8, false);
    }
}
