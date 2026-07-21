package com.chickeninvaders.entity;

public class ZigzagEnemy extends Enemy {
    public ZigzagEnemy(Cell cell, double x, double y, int health, boolean entering) {
        super(cell, x, y, 54, 40, health, entering, 3.2, "assets/chicken/zigzag_chicken.png");
    }
}