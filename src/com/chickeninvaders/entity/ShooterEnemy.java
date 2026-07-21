package com.chickeninvaders.entity;

public class ShooterEnemy extends Enemy {
    public ShooterEnemy(Cell cell, double x, double y, int health, boolean entering) {
        super(cell, x, y, 54, 40, health, entering, 3.0, "assets/chicken/shooter_chicken.png");
    }
}