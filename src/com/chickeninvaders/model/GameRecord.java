package com.chickeninvaders.model;

import java.time.LocalDateTime;

public class GameRecord {
    private final String username;
    private final int finalScore;
    private final int lastLevelReached;
    private final LocalDateTime playedAt;
    private final SoundSettings soundSettings;

    public GameRecord(String username, int finalScore, int lastLevelReached,
                      LocalDateTime playedAt, SoundSettings soundSettings) {
        this.username = username;
        this.finalScore = finalScore;
        this.lastLevelReached = lastLevelReached;
        this.playedAt = playedAt;
        this.soundSettings = soundSettings;
    }

    public String getUsername() {
        return username;
    }

    public int getFinalScore() {
        return finalScore;
    }

    public int getLastLevelReached() {
        return lastLevelReached;
    }

    public LocalDateTime getPlayedAt() {
        return playedAt;
    }

    public SoundSettings getSoundSettings() {
        return soundSettings;
    }
}