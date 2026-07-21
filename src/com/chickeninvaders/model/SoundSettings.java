package com.chickeninvaders.model;

public class SoundSettings {
    private boolean backgroundMusicEnabled;
    private boolean shotSoundEnabled;
    private boolean crashSoundEnabled;
    private boolean endSoundEnabled;

    public SoundSettings(boolean backgroundMusicEnabled, boolean shotSoundEnabled,
                         boolean crashSoundEnabled, boolean endSoundEnabled) {
        this.backgroundMusicEnabled = backgroundMusicEnabled;
        this.shotSoundEnabled = shotSoundEnabled;
        this.crashSoundEnabled = crashSoundEnabled;
        this.endSoundEnabled = endSoundEnabled;
    }

    public static SoundSettings defaults() {
        return new SoundSettings(true, true, true, true);
    }

    public SoundSettings copy() {
        return new SoundSettings(backgroundMusicEnabled, shotSoundEnabled, crashSoundEnabled, endSoundEnabled);
    }

    public boolean isBackgroundMusicEnabled() {
        return backgroundMusicEnabled;
    }

    public void setBackgroundMusicEnabled(boolean backgroundMusicEnabled) {
        this.backgroundMusicEnabled = backgroundMusicEnabled;
    }

    public boolean isShotSoundEnabled() {
        return shotSoundEnabled;
    }

    public void setShotSoundEnabled(boolean shotSoundEnabled) {
        this.shotSoundEnabled = shotSoundEnabled;
    }

    public boolean isCrashSoundEnabled() {
        return crashSoundEnabled;
    }

    public void setCrashSoundEnabled(boolean crashSoundEnabled) {
        this.crashSoundEnabled = crashSoundEnabled;
    }

    public boolean isEndSoundEnabled() {
        return endSoundEnabled;
    }

    public void setEndSoundEnabled(boolean endSoundEnabled) {
        this.endSoundEnabled = endSoundEnabled;
    }
}