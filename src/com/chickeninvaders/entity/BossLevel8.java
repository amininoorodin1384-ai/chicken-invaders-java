package com.chickeninvaders.entity;

import com.chickeninvaders.assets.AssetManager;

import java.util.List;

public class BossLevel8 extends Boss {
    private double velocityX = 2.5;
    private double accelerationX = 0.06;
    private int ticksToDirectionChange = 90;
    private final double baseY;

    public BossLevel8(double x, double y) {
        super(x, y, 280, 190, 500, 2.5, AssetManager.getImage("assets/chicken/boss2.png"));
        this.baseY = y;
    }

    @Override
    public void update(int panelWidth, int panelHeight, boolean frozen, long now) {
        if (frozen) {
            return;
        }
        velocityX += accelerationX;
        if (velocityX > 4.5) {
            velocityX = 4.5;
        }
        if (velocityX < -4.5) {
            velocityX = -4.5;
        }
        x += velocityX;
        ticksToDirectionChange--;
        if (x <= 10 || x + width >= panelWidth - 10) {
            velocityX *= -1;
            accelerationX *= -1;
            ticksToDirectionChange = 100;
        } else if (ticksToDirectionChange <= 0) {
            accelerationX *= -1;
            velocityX *= -1;
            ticksToDirectionChange = 80 + (int) (Math.random() * 70);
        }
        y = baseY + Math.sin(now / 280.0) * 50.0;
    }

    @Override
    public void attack(List<Egg> projectiles, long now) {
        if (now - lastAttackTime < 1000) {
            return;
        }
        lastAttackTime = now;
        double cx = getCenterX();
        double cy = getCenterY();
        double speed = 6.0;
        for (int angle = 0; angle < 360; angle += 45) {
            double radians = Math.toRadians(angle);
            double dx = Math.cos(radians) * speed;
            double dy = Math.sin(radians) * speed;
            projectiles.add(new Egg(cx - 8, cy - 8, dx, dy, false));
        }
    }
}