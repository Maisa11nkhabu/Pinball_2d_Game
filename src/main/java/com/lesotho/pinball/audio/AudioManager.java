package com.lesotho.pinball.audio;

import com.lesotho.pinball.save.GameSettings;
import java.awt.Toolkit;
import javafx.scene.media.AudioClip;

public final class AudioManager {
    private double musicVolume = 0.65;
    private double sfxVolume = 0.8;

    public void applySettings(GameSettings settings) {
        musicVolume = settings.musicVolume();
        sfxVolume = settings.sfxVolume();
    }

    public double getMusicVolume() {
        return musicVolume;
    }

    public double getSfxVolume() {
        return sfxVolume;
    }

    public void setMusicVolume(double musicVolume) {
        this.musicVolume = musicVolume;
    }

    public void setSfxVolume(double sfxVolume) {
        this.sfxVolume = sfxVolume;
    }

    public void playSceneMusic(String key) {
        // Bundled media is optional; the visual loop stays responsive even if audio is unavailable.
    }

    public void stopMusic() {
    }

    public void playCue(String path) {
        try {
            String external = AudioManager.class.getResource(path).toExternalForm();
            AudioClip clip = new AudioClip(external);
            clip.setVolume(sfxVolume);
            clip.play();
        } catch (Exception ex) {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    public void playFlipper() {
        playCue("/audio/flipper.wav");
    }

    public void playLaunch() {
        playCue("/audio/launch.wav");
    }

    public void playBumper() {
        playCue("/audio/bumper.wav");
    }

    public void playTarget() {
        playCue("/audio/target.wav");
    }

    public void playVictory() {
        playCue("/audio/victory.wav");
    }

    public void playGameOver() {
        playCue("/audio/gameover.wav");
    }
}
