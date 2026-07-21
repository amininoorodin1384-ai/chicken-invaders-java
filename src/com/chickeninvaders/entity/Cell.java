package com.chickeninvaders.entity;

import com.chickeninvaders.model.EnemyType;

public class Cell {
    private final int row;
    private final int col;
    private final EnemyType type;
    private final double homeX;
    private final double homeY;
    private final int initialCount;
    private int remainingCount;
    private Enemy currentEnemy;

    public Cell(int row, int col, EnemyType type, double homeX, double homeY, int remainingCount) {
        this.row = row;
        this.col = col;
        this.type = type;
        this.homeX = homeX;
        this.homeY = homeY;
        this.initialCount = remainingCount;
        this.remainingCount = remainingCount;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public EnemyType getType() {
        return type;
    }

    public double getHomeX() {
        return homeX;
    }

    public double getHomeY() {
        return homeY;
    }

    public int getInitialCount() { return initialCount; }

    public int getRemainingCount() {
        return remainingCount;
    }

    public void decrementRemaining() {
        remainingCount--;
    }

    public Enemy getCurrentEnemy() {
        return currentEnemy;
    }

    public void setCurrentEnemy(Enemy currentEnemy) {
        this.currentEnemy = currentEnemy;
    }

    public boolean isCleared() {
        return remainingCount <= 0 && currentEnemy == null;
    }
}