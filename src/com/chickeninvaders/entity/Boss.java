package com.chickeninvaders.entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

public abstract class Boss extends Entity {
    protected int health;
    protected final int maxHealth;
    protected double horizontalSpeed;
    protected long lastAttackTime;
    protected final BufferedImage image;

    protected Boss(double x, double y, int width, int height, int health, double horizontalSpeed, BufferedImage image) {
        super(x, y, width, height);
        this.health = health;
        this.maxHealth = health;
        this.horizontalSpeed = horizontalSpeed;
        this.image = image;
    }

    public void shiftTimers(long deltaMs) {
        if (lastAttackTime > 0) {
            lastAttackTime += deltaMs;
        }
    }

    public void takeDamage(int damage) {
        health -= damage;
        if (health <= 0) {
            active = false;
        }
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public abstract void update(int panelWidth, int panelHeight, boolean frozen, long now);

    public abstract void attack(List<Egg> projectiles, long now);

    public void draw(Graphics2D g2d) {
        if (image != null) {
            g2d.drawImage(image, (int) x, (int) y, width, height, null);
        } else {
            g2d.setColor(Color.RED);
            g2d.fillOval((int) x, (int) y, width, height);
        }
    }

    public void drawHealthBar(Graphics2D g2d, int panelWidth) {
        int barX = 190;
        int barY = 16;
        int barWidth = panelWidth - 220;
        int barHeight = 18;
        g2d.setColor(new Color(0, 0, 0, 170));
        g2d.fillRoundRect(barX, barY, barWidth, barHeight, 10, 10);
        double ratio = Math.max(0, health / (double) maxHealth);
        Color barColor = ratio > 0.6 ? new Color(70, 220, 70) : ratio > 0.3 ? new Color(240, 200, 50) : new Color(240, 70, 70);
        g2d.setColor(barColor);
        g2d.fillRoundRect(barX + 2, barY + 2, (int) ((barWidth - 4) * ratio), barHeight - 4, 10, 10);
        g2d.setColor(Color.WHITE);
        g2d.drawString("Boss HP: " + health + " / " + maxHealth, barX + 8, barY + 14);
    }
}