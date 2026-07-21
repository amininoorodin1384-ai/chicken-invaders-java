package com.chickeninvaders.entity;

import com.chickeninvaders.assets.AssetManager;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class Egg extends Entity {
    private static final BufferedImage EGG_IMAGE = AssetManager.getImage("assets/chicken/egg.png");
    private static final BufferedImage SHOOTER_BULLET_IMAGE = AssetManager.getImage("assets/chicken/shooter_bullet_same_style_clean.png");
    private final double dx;
    private final double dy;
    private final boolean shooterProjectile;

    public Egg(double x, double y, double dx, double dy, boolean shooterProjectile) {
        super(x, y, shooterProjectile ? 42 : 30, shooterProjectile ? 12 : 18);
        this.dx = dx;
        this.dy = dy;
        this.shooterProjectile = shooterProjectile;
    }

    public void update() {
        x += dx;
        y += dy;
    }

    public boolean isOffScreen(int panelWidth, int panelHeight) {
        return x + width < 0 || x > panelWidth || y + height < 0 || y > panelHeight;
    }

    public void draw(Graphics2D g2d) {
        if (shooterProjectile) {
            if (SHOOTER_BULLET_IMAGE != null) {
                if (dx >= 0) {
                    g2d.drawImage(SHOOTER_BULLET_IMAGE, (int) x, (int) y, width, height, null);
                } else {
                    g2d.drawImage(SHOOTER_BULLET_IMAGE, (int) x + width, (int) y, -width, height, null);
                }
                return;
            }

            g2d.setColor(new Color(255, 120, 120));
            g2d.fillOval((int) x, (int) y, width, height);
            return;
        }

        if (EGG_IMAGE != null) {
            g2d.drawImage(EGG_IMAGE, (int) x, (int) y, width, height, null);
            return;
        }

        g2d.setColor(new Color(255, 220, 180));
        g2d.fillOval((int) x, (int) y, width, height);
    }
}