package com.chickeninvaders.entity;

import com.chickeninvaders.assets.AssetManager;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class Explosion extends Entity {
    private static final BufferedImage IMAGE = AssetManager.getImage("assets/airplan/Explosion2.png");
    private static final int LIFETIME = 18;
    private int age;

    public Explosion(double x, double y, int size) {
        super(x - size / 2.0, y - size / 2.0, size, size);
    }

    public void update() {
        age++;
        if (age >= LIFETIME) {
            active = false;
        }
    }

    public void draw(Graphics2D g2d) {
        float alpha = Math.max(0f, 1f - age / (float) LIFETIME);
        Composite old = g2d.getComposite();
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        if (IMAGE != null) {
            g2d.drawImage(IMAGE, (int) x, (int) y, width, height, null);
        } else {
            g2d.setColor(new Color(255, 170, 0));
            g2d.fillOval((int) x, (int) y, width, height);
        }
        g2d.setComposite(old);
    }
}