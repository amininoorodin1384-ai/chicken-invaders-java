package com.chickeninvaders.model;

public enum PlaneType {
    DEFAULT("Default", 0, 5.0, 300, 3, false, "Balanced starter plane", "assets/airplan/1.png"),
    HEAVY("Heavy", 5000, 4.0, 250, 5, false, "More lives, slower movement, faster shot CD", "assets/airplan/3.png"),
    FAST("Fast", 8000, 7.5, 300, 4, false, "More lives, higher speed", "assets/airplan/2.png"),
    SNIPER("Sniper", 10000, 9, 150, 3, true, "Higher speed, faster shot CD", "assets/airplan/4.png");

    private final String displayName;
    private final int cost;
    private final double speed;
    private final long shotCooldownMs;
    private final int initialLives;
    private final boolean doubleBossDamage;
    private final String description;
    private final String imagePath;

    PlaneType(String displayName, int cost, double speed, long shotCooldownMs,
              int initialLives, boolean doubleBossDamage, String description, String imagePath) {
        this.displayName = displayName;
        this.cost = cost;
        this.speed = speed;
        this.shotCooldownMs = shotCooldownMs;
        this.initialLives = initialLives;
        this.doubleBossDamage = doubleBossDamage;
        this.description = description;
        this.imagePath = imagePath;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getCost() {
        return cost;
    }

    public double getSpeed() {
        return speed;
    }

    public long getShotCooldownMs() {
        return shotCooldownMs;
    }

    public int getInitialLives() {
        return initialLives;
    }

    public boolean isDoubleBossDamage() {
        return doubleBossDamage;
    }

    public String getDescription() {
        return description;
    }

    public String getImagePath() { return imagePath; }

    public boolean isAffordable(int highScore) {
        return highScore >= cost;
    }
}