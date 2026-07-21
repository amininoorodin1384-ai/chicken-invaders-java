package com.chickeninvaders.entity;

import com.chickeninvaders.assets.AssetManager;
import com.chickeninvaders.model.EnemyType;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.Font;
import java.awt.FontMetrics;

public abstract class Enemy extends Entity {
    protected final EnemyType type;
    protected int health;
    protected final int maxHealth;
    protected final Cell cell;
    protected boolean entering;
    protected final double entrySpeed;
    protected final long spawnTime;
    protected final BufferedImage image;

    protected Enemy(Cell cell, double x, double y, int width, int height, int health,
                    boolean entering, double entrySpeed, String imagePath) {
        super(x, y, width, height);
        this.cell = cell;
        this.type = cell.getType();
        this.health = health;
        this.maxHealth = health;
        this.entering = entering;
        this.entrySpeed = entrySpeed;
        this.spawnTime = System.currentTimeMillis();
        this.image = AssetManager.getImage(imagePath);
    }

    public EnemyType getType() {
        return type;
    }

    public Cell getCell() {
        return cell;
    }

    public boolean isEntering() {
        return entering;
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

    public void update(double targetX, double targetY, long now) {
        if (entering) {
            double dx = targetX - x;
            double dy = targetY - y;
            double distance = Math.hypot(dx, dy);
            if (distance < entrySpeed + 1) {
                x = targetX;
                y = targetY;
                entering = false;
            } else {
                x += dx / distance * entrySpeed;
                y += dy / distance * entrySpeed;
                applyEntryStyle(now);
            }
        } else {
            x = targetX + getHorizontalOffset(now);
            y = targetY + getVerticalOffset(now);
        }
    }

    protected void applyEntryStyle(long now) {
        if (type == EnemyType.ZIGZAG) {
            x += Math.sin((now - spawnTime) / 100.0) * 2.5;
        }
    }

    protected double getHorizontalOffset(long now) {
        switch (type) {
            case FAST:
                return Math.sin((now - spawnTime) / 90.0) * 8.0;
            case ZIGZAG:
                return Math.sin((now - spawnTime) / 110.0) * 10.0;
            default:
                return 0.0;
        }
    }

    protected double getVerticalOffset(long now) {
        if (type == EnemyType.ZIGZAG) {
            return Math.cos((now - spawnTime) / 120.0) * 6.0;
        }
        return 0.0;
    }

    public void draw(Graphics2D g2d) {
        if (image != null) {
            g2d.drawImage(image, (int) x, (int) y, width, height, null);
        } else {
            g2d.setColor(getFallbackColor());
            g2d.fillOval((int) x, (int) y, width, height);
        }

        drawSpawnCounter(g2d);

        if (health < maxHealth) {
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.fillRect((int) x, (int) y - 6, width, 4);
            g2d.setColor(new Color(70, 230, 70));
            int barWidth = (int) (width * (health / (double) maxHealth));
            g2d.fillRect((int) x, (int) y - 6, barWidth, 4);
        }
    }

    private Color getFallbackColor() {
        switch (type) {
            case FAST:
                return new Color(255, 180, 30);
            case ZIGZAG:
                return new Color(160, 120, 255);
            case SHOOTER:
                return new Color(255, 90, 90);
            default:
                return new Color(240, 240, 240);
        }
    }

    private void drawSpawnCounter(Graphics2D g2d) {
        if (cell == null) {
            return;
        }

        String counterText = cell.getRemainingCount() + "/" + cell.getInitialCount();

        Font oldFont = g2d.getFont();
        g2d.setFont(oldFont.deriveFont(Font.BOLD, 12f));

        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(counterText);
        int textHeight = fm.getHeight();

        int boxWidth = textWidth + 12;
        int boxHeight = textHeight - 1;

        int boxX = (int) (x + (width - boxWidth) / 2.0);
        int boxY = (int) y - 24;

        Color counterColor = getSpawnCounterColor();

        g2d.setColor(new Color(0, 0, 0, 35));
        g2d.fillRoundRect(boxX + 1, boxY + 1, boxWidth, boxHeight, 10, 10);

        g2d.setColor(new Color(15, 18, 30, 110));
        g2d.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 10, 10);

        g2d.setColor(counterColor);
        g2d.drawRoundRect(boxX, boxY, boxWidth, boxHeight, 10, 10);

        g2d.setColor(counterColor);
        int textX = boxX + 6;
        int textY = boxY + fm.getAscent();
        g2d.drawString(counterText, textX, textY);

        g2d.setFont(oldFont);
    }

    private Color getSpawnCounterColor() {
        if (cell == null || cell.getInitialCount() <= 0) {
            return Color.WHITE;
        }

        double ratio = cell.getRemainingCount() / (double) cell.getInitialCount();

        if (ratio == 1.00) {
            return new Color(17, 124, 33);
        } else if (ratio >= 0.65) {
            return new Color(80, 255, 120);
        } else if (ratio >= 0.35) {
            return new Color(255, 160, 60);
        } else {
            return new Color(255, 90, 90);
        }
    }
}