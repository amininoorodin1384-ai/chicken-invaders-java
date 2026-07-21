package com.chickeninvaders.audio;

import com.chickeninvaders.assets.AssetManager;
import com.chickeninvaders.model.SoundSettings;
import javazoom.jl.player.advanced.AdvancedPlayer;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import java.io.InputStream;

public class SoundManager {
    private static final String MAIN_THEME = "assets/sound-effects/Chicken Invaders 2 Remastered OST - Main Theme.mp3";
    private static final String END_THEME = "assets/sound-effects/Chicken Invaders 2 Remastered OST - Ending Theme.mp3";
    private static final String SHOT_WAV = "assets/sound-effects/mixkit-short-laser-gun-shot-1670.wav";
    private static final String EXPLOSION_WAV = "assets/sound-effects/mixkit-epic-impact-afar-explosion-2782.wav";
    private static final String GAME_OVER_WAV = "assets/sound-effects/mixkit-retro-arcade-game-over-470.wav";

    private SoundSettings settings = SoundSettings.defaults();
    private MusicLooper currentLooper;
    private String currentLoopPath;

    public void setSoundSettings(SoundSettings settings) {
        this.settings = settings.copy();
    }

    public SoundSettings getSettings() {
        return settings.copy();
    }

    public void playMenuMusic() {
        playLoop(MAIN_THEME);
    }

    public void playGameMusic() {
        playLoop(MAIN_THEME);
    }

    public void playShot() {
        if (!settings.isShotSoundEnabled()) {
            return;
        }
        playWavAsync(SHOT_WAV);
    }

    public void playExplosion() {
        if (!settings.isCrashSoundEnabled()) {
            return;
        }
        playWavAsync(EXPLOSION_WAV);
    }

    public void playGameOver() {
        if (!settings.isEndSoundEnabled()) {
            return;
        }
        playWavAsync(GAME_OVER_WAV);
    }

    public void playWin() {
        if (!settings.isEndSoundEnabled()) {
            return;
        }
        playMp3Once(END_THEME);
    }

    public void stopMusic() {
        if (currentLooper != null) {
            currentLooper.stopLoop();
            currentLooper = null;
            currentLoopPath = null;
        }
    }

    public void refreshMusic(boolean inGame) {
        if (settings.isBackgroundMusicEnabled()) {
            if (inGame) {
                playGameMusic();
            } else {
                playMenuMusic();
            }
        } else {
            stopMusic();
        }
    }

    private void playLoop(String path) {
        if (!settings.isBackgroundMusicEnabled()) {
            stopMusic();
            return;
        }
        if (path.equals(currentLoopPath) && currentLooper != null && currentLooper.isRunning()) {
            return;
        }
        stopMusic();
        currentLoopPath = path;
        currentLooper = new MusicLooper(path);
        currentLooper.start();
    }

    private void playWavAsync(String path) {
        new Thread(() -> {
            try (InputStream rawStream = AssetManager.openStream(path);
                 AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(rawStream)) {
                Clip clip = AudioSystem.getClip();
                clip.open(audioInputStream);
                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
                clip.start();
            } catch (Exception ignored) {
            }
        }, "sound-wav").start();
    }

    private void playMp3Once(String path) {
        new Thread(() -> {
            try (InputStream stream = AssetManager.openStream(path)) {
                if (stream == null) {
                    return;
                }
                AdvancedPlayer player = new AdvancedPlayer(stream);
                player.play();
            } catch (Exception ignored) {
            }
        }, "sound-mp3-once").start();
    }

    private static class MusicLooper extends Thread {
        private final String path;
        private volatile boolean running = true;
        private volatile AdvancedPlayer player;

        private MusicLooper(String path) {
            super("music-loop");
            setDaemon(true);
            this.path = path;
        }

        @Override
        public void run() {
            while (running) {
                try (InputStream stream = AssetManager.openStream(path)) {
                    if (stream == null) {
                        break;
                    }
                    player = new AdvancedPlayer(stream);
                    player.play();
                } catch (Exception ignored) {
                    break;
                } finally {
                    player = null;
                }
            }
        }

        private void stopLoop() {
            running = false;
            AdvancedPlayer currentPlayer = player;
            if (currentPlayer != null) {
                currentPlayer.close();
            }
            interrupt();
        }

        private boolean isRunning() {
            return running;
        }
    }
}