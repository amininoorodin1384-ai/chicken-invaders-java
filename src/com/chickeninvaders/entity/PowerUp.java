package com.chickeninvaders.entity;

import com.chickeninvaders.assets.AssetManager;
import com.chickeninvaders.model.PowerUpType;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class PowerUp extends Entity {
    private static final double FALL_SPEED = 2.0;
    private static final BufferedImage ADD_FIRE_IMAGE =
            AssetManager.getImage("assets/powerup1/add_shot.png");
    private static final BufferedImage RAPID_FIRE_IMAGE =
            AssetManager.getImage("assets/powerup1/fast_shot.png");
    private static final BufferedImage EXTRA_LIFE_IMAGE =
            AssetManager.getImage("assets/powerup1/heal.png");
    private static final BufferedImage SHIELD_IMAGE =
            AssetManager.getImage("assets/powerup1/sheild.png");
    private static final BufferedImage FREEZE_IMAGE =
            AssetManager.getImage("assets/powerup1/freeze.png");
    private static final BufferedImage BOMB_SHOT_IMAGE =
            AssetManager.getImage("assets/powerup1/bomb_shot.png");
    private final PowerUpType type;
    private final BufferedImage image;

    public PowerUp(double x, double y, PowerUpType type) {
        super(x, y, 30, 30);
        this.type = type;
        this.image = resolveImage(type);
    }

    public PowerUpType getType() {
        return type;
    }

    public void update() {
        y += FALL_SPEED;
    }

    public boolean isOffScreen(int panelHeight) {
        return y > panelHeight;
    }

    public void draw(Graphics2D g2d) {
        if (image != null) {
            g2d.drawImage(image, (int) x, (int) y, width, height, null);
            return;
        }

        g2d.setColor(new Color(70, 40, 130, 220));
        g2d.fillRoundRect((int) x, (int) y, width, height, 10, 10);
        g2d.setColor(Color.WHITE);
        g2d.setFont(g2d.getFont().deriveFont(Font.BOLD, 11f));
        g2d.drawString(shortLabel(type), (int) x + 5, (int) y + 19);
    }

    private BufferedImage resolveImage(PowerUpType type) {
        switch (type) {
            case ADD_FIRE:
                return ADD_FIRE_IMAGE;
            case RAPID_FIRE:
                return RAPID_FIRE_IMAGE;
            case EXTRA_LIFE:
                return EXTRA_LIFE_IMAGE;
            case SHIELD:
                return SHIELD_IMAGE;
            case FREEZE_BOMB:
                return FREEZE_IMAGE;
            case BOMB_SHOT:
                return BOMB_SHOT_IMAGE;
            default:
                return null;
        }
    }

    private String shortLabel(PowerUpType type) {
        switch (type) {
            case ADD_FIRE:
                return "+F";
            case RAPID_FIRE:
                return "RF";
            case EXTRA_LIFE:
                return "+1";
            case SHIELD:
                return "SH";
            case FREEZE_BOMB:
                return "FR";
            case BOMB_SHOT:
                return "BM";
            default:
                return "?";
        }
    }
}