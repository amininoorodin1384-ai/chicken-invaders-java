package com.chickeninvaders.model;

public class User {
    private final String username;
    private String password;
    private int highScore;
    private int lastLevel;
    private SoundSettings soundSettings;
    private PlaneType selectedPlane;

    public User(String username, String password, int highScore, int lastLevel,
                SoundSettings soundSettings, PlaneType selectedPlane) {
        this.username = username;
        this.password = password;
        this.highScore = highScore;
        this.lastLevel = lastLevel;
        this.soundSettings = soundSettings;
        this.selectedPlane = selectedPlane;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getHighScore() {
        return highScore;
    }

    public void setHighScore(int highScore) {
        this.highScore = highScore;
    }

    public int getLastLevel() {
        return lastLevel;
    }

    public void setLastLevel(int lastLevel) {
        this.lastLevel = lastLevel;
    }

    public SoundSettings getSoundSettings() {
        return soundSettings;
    }

    public void setSoundSettings(SoundSettings soundSettings) {
        this.soundSettings = soundSettings;
    }

    public PlaneType getSelectedPlane() {
        return selectedPlane;
    }

    public void setSelectedPlane(PlaneType selectedPlane) {
        this.selectedPlane = selectedPlane;
    }
}