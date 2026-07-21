package com.chickeninvaders.entity;

import com.chickeninvaders.assets.AssetManager;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public class Bullet extends Entity {
    private static final double SPEED = 9.0;

    private static final BufferedImage RAW_IMAGE =
            AssetManager.getImage("assets/airplan/shot.png");

    private static final BufferedImage NORMAL_BULLET_IMAGE = createNormalBulletImage();

    private static final BufferedImage BOMB_BULLET_IMAGE =
            AssetManager.getImage("assets/airplan/bomb_shot_bullet.png");

    private final boolean bombShot;

    public Bullet(double x, double y, boolean bombShot) {
        super(x, y, bombShot ? 16 : 8, bombShot ? 28 : 26);
        this.bombShot = bombShot;
    }

    public boolean isBombShot() {
        return bombShot;
    }

    public void update() {
        y -= SPEED;
    }

    public boolean isOffScreen() {
        return y + height < 0;
    }

    public void draw(Graphics2D g2d) {
        if (bombShot) {
            if (BOMB_BULLET_IMAGE != null) {
                g2d.drawImage(BOMB_BULLET_IMAGE, (int) x, (int) y, width, height, null);
                return;
            }

            g2d.setColor(new Color(180, 90, 255));
            g2d.fillOval((int) x - 2, (int) y, width + 4, height);

            g2d.setColor(new Color(240, 210, 255));
            g2d.fillOval((int) x + 2, (int) y + 4, width - 4, height - 8);
            return;
        }

        if (NORMAL_BULLET_IMAGE != null) {
            g2d.drawImage(NORMAL_BULLET_IMAGE, (int) x, (int) y, width, height, null);
        } else {
            g2d.setColor(Color.YELLOW);
            g2d.fillRoundRect((int) x, (int) y, width, height, 4, 4);
        }
    }

    private static BufferedImage createNormalBulletImage() {
        if (RAW_IMAGE == null) {
            return null;
        }

        int cropX = 872;
        int cropY = 344;
        int cropW = 176;
        int cropH = 1194;

        BufferedImage cropped = RAW_IMAGE.getSubimage(cropX, cropY, cropW, cropH);

        int targetW = 8;
        int targetH = 30;

        BufferedImage scaled = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = scaled.createGraphics();

        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2d.drawImage(cropped, 0, 0, targetW, targetH, null);
        g2d.dispose();

        return scaled;
    }
}