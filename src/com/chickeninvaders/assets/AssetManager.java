package com.chickeninvaders.assets;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class AssetManager {
    private static final Map<String, BufferedImage> IMAGE_CACHE = new ConcurrentHashMap<>();

    private AssetManager() {
    }

    public static BufferedImage getImage(String path) {
        return IMAGE_CACHE.computeIfAbsent(path, AssetManager::loadImage);
    }

    public static InputStream openStream(String path) {
        InputStream stream = AssetManager.class.getClassLoader().getResourceAsStream(path);
        if (stream == null) {
            return null;
        }
        return new BufferedInputStream(stream);
    }

    private static BufferedImage loadImage(String path) {
        try (InputStream stream = openStream(path)) {
            if (stream == null) {
                return null;
            }
            return ImageIO.read(stream);
        } catch (IOException ex) {
            return null;
        }
    }
}