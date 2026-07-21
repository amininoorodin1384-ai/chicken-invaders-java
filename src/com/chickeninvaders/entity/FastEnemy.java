package com.chickeninvaders.entity;

public class FastEnemy extends Enemy {
    public FastEnemy(Cell cell, double x, double y, int health, boolean entering) {
        super(cell, x, y, 50, 38, health, entering, 4.2, "assets/chicken/fast_chicken.png");
    }
}