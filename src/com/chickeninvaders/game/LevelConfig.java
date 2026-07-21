package com.chickeninvaders.game;

import com.chickeninvaders.model.EnemyType;

public class LevelConfig {
    private final int levelNumber;
    private final boolean bossLevel;
    private final int initialCellCount;
    private final double gridSpeed;
    private final int dropStep;
    private final long attackIntervalMs;
    private final EnemyType[] enemyPattern;

    public LevelConfig(int levelNumber, boolean bossLevel, int initialCellCount,
                       double gridSpeed, int dropStep, long attackIntervalMs, EnemyType[] enemyPattern) {
        this.levelNumber = levelNumber;
        this.bossLevel = bossLevel;
        this.initialCellCount = initialCellCount;
        this.gridSpeed = gridSpeed;
        this.dropStep = dropStep;
        this.attackIntervalMs = attackIntervalMs;
        this.enemyPattern = enemyPattern;
    }

    public static LevelConfig forLevel(int level) {
        switch (level) {
            case 1:
                return new LevelConfig(1, false, 2, 1.0, 20, 3000,
                        new EnemyType[]{EnemyType.NORMAL});
            case 2:
                return new LevelConfig(2, false, 2, 1.5, 20, 2000,
                        new EnemyType[]{EnemyType.NORMAL, EnemyType.FAST});
            case 3:
                return new LevelConfig(3, false, 3, 2.0, 25, 1500,
                        new EnemyType[]{EnemyType.NORMAL, EnemyType.ZIGZAG});
            case 4:
                return new LevelConfig(4, true, 0, 2.5, 0, 450, new EnemyType[0]);
            case 5:
                return new LevelConfig(5, false, 3, 2.5, 25, 1000,
                        new EnemyType[]{EnemyType.SHOOTER, EnemyType.FAST});
            case 6:
                return new LevelConfig(6, false, 4, 3.0, 30, 800,
                        new EnemyType[]{EnemyType.ZIGZAG, EnemyType.SHOOTER});
            case 7:
                return new LevelConfig(7, false, 4, 3.5, 30, 700,
                        new EnemyType[]{EnemyType.NORMAL, EnemyType.FAST, EnemyType.ZIGZAG, EnemyType.SHOOTER});
            case 8:
                return new LevelConfig(8, true, 0, 3.5, 0, 200, new EnemyType[0]);
            case 9:
                return new LevelConfig(9, false, 1, 0, 0, 600,
                        new EnemyType[]{EnemyType.NORMAL, EnemyType.FAST, EnemyType.ZIGZAG, EnemyType.SHOOTER});
            default:
                throw new IllegalArgumentException("Unsupported level: " + level);
        }
    }

    public int getLevelNumber() {
        return levelNumber;
    }

    public boolean isBossLevel() {
        return bossLevel;
    }

    public int getInitialCellCount() {
        return initialCellCount;
    }

    public double getGridSpeed() {
        return gridSpeed;
    }

    public int getDropStep() {
        return dropStep;
    }

    public long getAttackIntervalMs() {
        return attackIntervalMs;
    }

    public EnemyType[] getEnemyPattern() {
        return enemyPattern;
    }
}