package com.chickeninvaders.entity;

import com.chickeninvaders.assets.AssetManager;
import com.chickeninvaders.model.PlaneType;
import com.chickeninvaders.model.PowerUpType;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class Plane extends Entity {
    private static final int MAX_LIVES = 5;
    private static final int MAX_FIRE_LEVEL = 5;
    private final PlaneType planeType;
    private final BufferedImage image;
    private double speed;
    private int lives;
    private int fireLevel = 1;
    private long baseShotCooldownMs;
    private long rapidFireEndTime;
    private long shieldEndTime;
    private long lastShotTime;
    private long bombShotEndTime;

    public Plane(double x, double y, PlaneType planeType) {
        super(x, y, 60, 52);
        this.planeType = planeType;
        this.speed = planeType.getSpeed();
        this.lives = Math.min(planeType.getInitialLives(), MAX_LIVES);
        this.baseShotCooldownMs = planeType.getShotCooldownMs();
        this.image = AssetManager.getImage(planeType.getImagePath());
    }

    public void move(boolean left, boolean right, boolean up, boolean down, int panelWidth, int panelHeight) {
        if (left) {
            x -= speed;
        }
        if (right) {
            x += speed;
        }
        if (up) {
            y -= speed;
        }
        if (down) {
            y += speed;
        }

        if (x < 0) {
            x = 0;
        }
        if (x + width > panelWidth) {
            x = panelWidth - width;
        }

        if (y < 0) {
            y = 0;
        }
        if (y + height > panelHeight - 6) {
            y = panelHeight - height - 6;
        }
    }

    public boolean canShoot(long now) {
        return now - lastShotTime >= getCurrentShotCooldownMs(now);
    }

    public List<Bullet> shoot(long now) {
        lastShotTime = now;
        boolean bombShot = isBombShotActive(now);
        List<Bullet> bullets = new ArrayList<>();
        double centerX = x + width / 2.0;
        double topY = y - 10;
        if (fireLevel == 1) {
            bullets.add(new Bullet(centerX - 6, topY, bombShot));
            return bullets;
        }

        double spacing = 16.0;
        double startX = centerX - ((fireLevel - 1) * spacing) / 2.0 - 6;
        for (int i = 0; i < fireLevel; i++) {
            bullets.add(new Bullet(startX + i * spacing, topY, bombShot));
        }
        return bullets;
    }

    public void applyPowerUp(PowerUpType type, long now) {
        switch (type) {
            case ADD_FIRE:
                fireLevel = Math.min(MAX_FIRE_LEVEL, fireLevel + 1);
                break;
            case RAPID_FIRE:
                rapidFireEndTime = now + 8000;
                break;
            case EXTRA_LIFE:
                if (lives < MAX_LIVES) {
                    lives++;
                }
                break;
            case SHIELD:
                shieldEndTime = now + 10000;
                break;
            case FREEZE_BOMB:
                break;
            case BOMB_SHOT:
                bombShotEndTime = now + 1000;
                break;
            default:
                break;
        }
    }

    public boolean isRapidFireActive(long now) {
        return now < rapidFireEndTime;
    }

    public boolean isShieldActive(long now) {
        return now < shieldEndTime;
    }

    public long getRapidFireRemainingMs(long now) {
        return Math.max(0, rapidFireEndTime - now);
    }

    public long getShieldRemainingMs(long now) {
        return Math.max(0, shieldEndTime - now);
    }

    public long getCurrentShotCooldownMs(long now) {
        return isRapidFireActive(now) ? 120 : baseShotCooldownMs;
    }
    public boolean isBombShotActive(long now) {
        return now < bombShotEndTime;
    }

    public long getBombShotRemainingMs(long now) {
        return Math.max(0, bombShotEndTime - now);
    }

    public long getCurrentShotCooldownMs() {
        return getCurrentShotCooldownMs(System.currentTimeMillis());
    }

    public void shiftTimedEffects(long deltaMs) {
        if (rapidFireEndTime > 0) {
            rapidFireEndTime += deltaMs;
        }
        if (shieldEndTime > 0) {
            shieldEndTime += deltaMs;
        }
        if (lastShotTime > 0) {
            lastShotTime += deltaMs;
        }
        if (bombShotEndTime > 0) {
            bombShotEndTime += deltaMs;
        }
    }

    public int takeHit(long now) {
        if (isShieldActive(now)) {
            return lives;
        }
        lives = Math.max(0, lives - 1);
        return lives;
    }

    public int getLives() {
        return lives;
    }

    public int getFireLevel() {
        return fireLevel;
    }

    public PlaneType getPlaneType() {
        return planeType;
    }

    public int getBossDamage() {
        return planeType.isDoubleBossDamage() ? 2 : 1;
    }

    public void draw(Graphics2D g2d, long now) {
        if (isShieldActive(now)) {
            Object oldHint = g2d.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(new Color(100, 200, 255, 90));
            g2d.fillOval((int) x - 10, (int) y - 8, width + 20, height + 16);
            g2d.setColor(new Color(180, 240, 255, 150));
            g2d.drawOval((int) x - 10, (int) y - 8, width + 20, height + 16);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldHint);
        }

        if (image != null) {
            g2d.drawImage(image, (int) x, (int) y, width, height, null);
        } else {
            g2d.setColor(Color.CYAN);
            g2d.fillRoundRect((int) x, (int) y, width, height, 10, 10);
        }
    }
}