package com.chickeninvaders.entity;

public class NormalEnemy extends Enemy {
    public NormalEnemy(Cell cell, double x, double y, int health, boolean entering) {
        super(cell, x, y, 52, 40, health, entering, 2.7, "assets/chicken/normal_chicken.png");
    }
}