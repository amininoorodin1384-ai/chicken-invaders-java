package com.chickeninvaders.model;

public class ScoreEntry {
    private final String username;
    private final int score;
    private final int levelReached;
    private final String playedAt;

    public ScoreEntry(String username, int score, int levelReached, String playedAt) {
        this.username = username;
        this.score = score;
        this.levelReached = levelReached;
        this.playedAt = playedAt;
    }

    public String getUsername() {
        return username;
    }

    public int getScore() {
        return score;
    }

    public int getLevelReached() {
        return levelReached;
    }

    public String getPlayedAt() {
        return playedAt;
    }
}