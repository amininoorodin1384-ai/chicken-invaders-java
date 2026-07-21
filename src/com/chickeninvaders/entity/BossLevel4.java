package com.chickeninvaders.entity;

import com.chickeninvaders.assets.AssetManager;

import java.util.List;

public class BossLevel4 extends Boss {
    private int direction = 1;
    private final double baseY;

    public BossLevel4(double x, double y) {
        super(x, y, 220, 150, 250, 2.0, AssetManager.getImage("assets/chicken/boss1.png"));
        this.baseY = y;
    }

    @Override
    public void update(int panelWidth, int panelHeight, boolean frozen, long now) {
        if (frozen) {
            return;
        }
        x += horizontalSpeed * direction;
        if (x <= 20 || x + width >= panelWidth - 20) {
            direction *= -1;
        }
        y = baseY + Math.sin(now / 350.0) * 18.0;
    }

    @Override
    public void attack(List<Egg> projectiles, long now) {
        if (now - lastAttackTime < 1500) {
            return;
        }
        lastAttackTime = now;
        double cx = getCenterX();
        double cy = getCenterY();
        projectiles.add(new Egg(cx - 8, cy - 8, 0, -6, false));
        projectiles.add(new Egg(cx - 8, cy - 8, 0, 6, false));
        projectiles.add(new Egg(cx - 8, cy - 8, -6, 0, false));
        projectiles.add(new Egg(cx - 8, cy - 8, 6, 0, false));
    }
}