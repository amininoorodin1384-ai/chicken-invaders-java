package com.chickeninvaders.game;

import com.chickeninvaders.GameMain;
import com.chickeninvaders.assets.AssetManager;
import com.chickeninvaders.entity.Boss;
import com.chickeninvaders.entity.BossLevel4;
import com.chickeninvaders.entity.BossLevel8;
import com.chickeninvaders.entity.Bullet;
import com.chickeninvaders.entity.Cell;
import com.chickeninvaders.entity.Egg;
import com.chickeninvaders.entity.Enemy;
import com.chickeninvaders.entity.Explosion;
import com.chickeninvaders.entity.FastEnemy;
import com.chickeninvaders.entity.NormalEnemy;
import com.chickeninvaders.entity.Plane;
import com.chickeninvaders.entity.PowerUp;
import com.chickeninvaders.entity.ShooterEnemy;
import com.chickeninvaders.entity.ZigzagEnemy;
import com.chickeninvaders.model.EnemyType;
import com.chickeninvaders.model.GameStatus;
import com.chickeninvaders.model.PlaneType;
import com.chickeninvaders.model.PowerUpType;
import com.chickeninvaders.model.User;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Collections;

public class GamePanel extends JPanel implements KeyListener, ActionListener {
    public static final int PANEL_WIDTH = 800;
    public static final int PANEL_HEIGHT = 600;
    private static final int BONUS_STAGE_TOTAL_WAVES = 4;
    private static final int BONUS_STAGE_WAVE_BONUS = 300;
    private static final int BONUS_STAGE_COMPLETE_BONUS = 1500;
    private static final long BONUS_STAGE_SPAWN_INTERVAL_MS = 450;
    private static final double[][] PORTAL_POINTS = {
            {35, 55},
            {695, 55},
            {35, 185},
            {695, 185}
    };
    private static final double[] BONUS_SLOT_X = {140, 235, 330, 425, 520, 615};
    private static final double[] BONUS_SLOT_Y = {80, 145, 210, 275};

    private static final int ROWS = 5;
    private static final int COLS = 8;
    private static final double CELL_SPACING_X = 75;
    private static final double CELL_SPACING_Y = 65;
    private static final double GRID_START_X = 90;
    private static final double GRID_START_Y = 70;
    private static final double BOMB_SHOT_RADIUS = 85.0;

    private final GameMain main;
    private final User user;
    private final Timer timer;
    private final Random random = new Random();
    private final BufferedImage background1 = AssetManager.getImage("assets/background/background.jpg");
    private final BufferedImage background2 = AssetManager.getImage("assets/background/background2.jpg");
    private final BufferedImage rapidFireIcon = AssetManager.getImage("assets/powerup2/fast_shot (1).png");
    private final BufferedImage shieldIcon = AssetManager.getImage("assets/powerup2/sheild (1).png");
    private final BufferedImage freezeIcon = AssetManager.getImage("assets/powerup2/freeze (1).png");
    private final BufferedImage bombShotIcon = AssetManager.getImage("assets/powerup2/bomb (1).png");

    private final List<Cell> cells = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Bullet> bullets = new ArrayList<>();
    private final List<Egg> enemyProjectiles = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();
    private final List<Explosion> explosions = new ArrayList<>();

    private Plane plane;
    private Boss boss;
    private LevelConfig currentLevelConfig;
    private GameStatus status = GameStatus.RUNNING;

    private int score;
    private int currentLevel = 1;
    private int nextLevel = 1;
    private double gridOffsetX;
    private double gridOffsetY;
    private int gridDirection = 1;
    private long pauseStartTime;
    private long lastEnemyAttackTime;
    private long freezeEndTime;
    private long transitionEndTime;
    private long bonusStageNextSpawnTime;
    private int bonusStageWave;
    private int bonusStageEnemiesRemainingToSpawn;
    private final List<Integer> bonusStageAvailableSlots = new ArrayList<>();
    private String transitionMessage = "";
    private boolean sessionSaved;

    private boolean leftPressed;
    private boolean rightPressed;
    private boolean upPressed;
    private boolean downPressed;
    private boolean shootPressed;

    public GamePanel(GameMain main, User user) {
        this.main = main;
        this.user = user;
        setFocusable(true);
        addKeyListener(this);
        setBackground(Color.BLACK);
        setPreferredSize(new java.awt.Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        this.timer = new Timer(16, this);
        initializeGame();
    }

    public void startGame() {
        requestFocusInWindow();
        timer.start();
    }

    public void stopGame() {
        timer.stop();
    }

    private void initializeGame() {
        PlaneType planeType = user.getSelectedPlane() == null ? PlaneType.DEFAULT : user.getSelectedPlane();
        plane = new Plane(PANEL_WIDTH / 2.0 - 30, PANEL_HEIGHT - 90, planeType);
        score = 0;
        currentLevel = 1;
        sessionSaved = false;
        initializeLevel(currentLevel);
    }

    private void initializeLevel(int level) {
        currentLevel = level;
        currentLevelConfig = LevelConfig.forLevel(level);
        cells.clear();
        enemies.clear();
        bullets.clear();
        enemyProjectiles.clear();
        powerUps.clear();
        explosions.clear();
        boss = null;
        gridOffsetX = 0;
        gridOffsetY = 0;
        gridDirection = 1;
        lastEnemyAttackTime = System.currentTimeMillis();
        freezeEndTime = 0;
        transitionMessage = "";
        bonusStageNextSpawnTime = 0;
        bonusStageWave = 0;
        bonusStageEnemiesRemainingToSpawn = 0;
        bonusStageAvailableSlots.clear();
        plane.setX(PANEL_WIDTH / 2.0 - plane.getWidth() / 2.0);
        plane.setY(PANEL_HEIGHT - 90);

        if (currentLevelConfig.isBossLevel()) {
            if (level == 4) {
                boss = new BossLevel4(PANEL_WIDTH / 2.0 - 110, 50);
            } else {
                boss = new BossLevel8(PANEL_WIDTH / 2.0 - 140, 30);
            }
        } else if (level == 9) {
            initializePortalStage();
        } else {
            createGridLevel();
        }

        status = GameStatus.RUNNING;
    }

    private void createGridLevel() {
        EnemyType[] pattern = currentLevelConfig.getEnemyPattern();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                EnemyType type = pattern[(row + col) % pattern.length];
                double homeX = GRID_START_X + col * CELL_SPACING_X;
                double homeY = GRID_START_Y + row * CELL_SPACING_Y;
                Cell cell = new Cell(row, col, type, homeX, homeY, currentLevelConfig.getInitialCellCount());
                Enemy enemy = createEnemyForCell(cell, false);
                cell.setCurrentEnemy(enemy);
                cells.add(cell);
                enemies.add(enemy);
            }
        }
    }

    private Enemy createEnemyForCell(Cell cell, boolean entering) {
        int health = getEnemyHealth(cell.getType(), currentLevel);
        double spawnX = cell.getHomeX() + gridOffsetX;
        double spawnY = cell.getHomeY() + gridOffsetY;
        if (entering) {
            spawnX = random.nextBoolean() ? -50 : PANEL_WIDTH + 10;
            spawnY = 0;
        }
        switch (cell.getType()) {
            case FAST:
                return new FastEnemy(cell, spawnX, spawnY, health, entering);
            case ZIGZAG:
                return new ZigzagEnemy(cell, spawnX, spawnY, health, entering);
            case SHOOTER:
                return new ShooterEnemy(cell, spawnX, spawnY, health, entering);
            case NORMAL:
            default:
                return new NormalEnemy(cell, spawnX, spawnY, health, entering);
        }
    }

    private int getEnemyHealth(EnemyType type, int level) {
        boolean earlyLevels = level <= 3;
        switch (type) {
            case FAST:
                return earlyLevels ? 1 : 2;
            case NORMAL:
            case ZIGZAG:
            case SHOOTER:
            default:
                return earlyLevels ? 2 : 3;
        }
    }

    private int getEnemyScore(EnemyType type) {
        switch (type) {
            case FAST:
                return 15;
            case ZIGZAG:
                return 20;
            case SHOOTER:
                return 25;
            case NORMAL:
            default:
                return 10;
        }
    }

    private boolean isFrozen(long now) {
        return now < freezeEndTime;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        long now = System.currentTimeMillis();

        if (status == GameStatus.RUNNING) {
            updateGame(now);
        } else if (status == GameStatus.LEVEL_TRANSITION) {
            updateExplosions();
            if (now >= transitionEndTime) {
                initializeLevel(nextLevel);
            }
        }

        repaint();
    }

    private void updateGame(long now) {
        plane.move(leftPressed, rightPressed, upPressed, downPressed, PANEL_WIDTH, PANEL_HEIGHT);

        if (shootPressed && plane.canShoot(now)) {
            bullets.addAll(plane.shoot(now));
            main.getSoundManager().playShot();
        }

        for (Bullet bullet : bullets) {
            bullet.update();
        }

        boolean frozen = isFrozen(now);

        if (boss != null) {
            boss.update(PANEL_WIDTH, PANEL_HEIGHT, frozen, now);
            if (!frozen) {
                boss.attack(enemyProjectiles, now);
            }
        } else if (currentLevel == 9) {
            if (!frozen) {
                updatePortalStage(now);
            }

            for (Enemy enemy : enemies) {
                if (!enemy.isActive()) {
                    continue;
                }

                double targetX = enemy.getCell().getHomeX();
                double targetY = enemy.getCell().getHomeY();

                if (!frozen) {
                    enemy.update(targetX, targetY, now);
                }
            }

            if (!frozen) {
                spawnEnemyAttacks(now);
            }
        } else {
            updateGridMovement(frozen);
            for (Enemy enemy : enemies) {
                if (!enemy.isActive()) {
                    continue;
                }

                double targetX = enemy.getCell().getHomeX() + gridOffsetX;
                double targetY = enemy.getCell().getHomeY() + gridOffsetY;

                if (!frozen) {
                    enemy.update(targetX, targetY, now);
                }
            }

            if (!frozen) {
                spawnEnemyAttacks(now);
            }
        }

        if (hasPlaneCollisionWithEnemy()) {
            explosions.add(new Explosion(plane.getCenterX(), plane.getCenterY(), 80));
            main.getSoundManager().playExplosion();
            setGameOver();
            return;
        }

        if (boss == null && hasEnemyPassedLowestPlanePosition()) {
            setGameOver();
            return;
        }

        if (!frozen) {
            for (Egg projectile : enemyProjectiles) {
                projectile.update();
            }
        }

        for (PowerUp powerUp : powerUps) {
            powerUp.update();
        }
        updateExplosions();

        handleCollisions(now);
        cleanupEntities();
        checkLevelProgress(now);
    }

    private void updateGridMovement(boolean frozen) {
        if (frozen) {
            return;
        }
        double maxHomeX = GRID_START_X + (COLS - 1) * CELL_SPACING_X + 60;
        double nextOffset = gridOffsetX + gridDirection * currentLevelConfig.getGridSpeed();
        if (GRID_START_X + nextOffset <= 10 || maxHomeX + nextOffset >= PANEL_WIDTH - 10) {
            gridDirection *= -1;
            gridOffsetY += currentLevelConfig.getDropStep();
        } else {
            gridOffsetX = nextOffset;
        }
    }

    private void spawnEnemyAttacks(long now) {
        if (now - lastEnemyAttackTime < currentLevelConfig.getAttackIntervalMs()) {
            return;
        }
        lastEnemyAttackTime = now;

        List<Enemy> readyEnemies = new ArrayList<>();
        for (Enemy enemy : enemies) {
            if (enemy.isActive()) {
                readyEnemies.add(enemy);
            }
        }
        if (readyEnemies.isEmpty()) {
            return;
        }

        Enemy attacker = readyEnemies.get(random.nextInt(readyEnemies.size()));
        enemyProjectiles.add(new Egg(attacker.getCenterX() - 8, attacker.getCenterY(), 0, 4, false));
        if (attacker.getType() == EnemyType.SHOOTER) {
            double dx = plane.getCenterX() < attacker.getCenterX() ? -5 : 5;
            enemyProjectiles.add(new Egg(attacker.getCenterX(), attacker.getCenterY() - 4, dx, 0, true));
        }
    }

    private boolean hasEnemyPassedLowestPlanePosition() {
        double lowestPlaneY = PANEL_HEIGHT - plane.getHeight() - 6;

        for (Enemy enemy : enemies) {
            if (!enemy.isActive()) {
                continue;
            }

            if (enemy.getY() >= lowestPlaneY) {
                return true;
            }
        }

        return false;
    }

    private void shiftPausedTimers(long deltaMs) {
        if (deltaMs <= 0) {
            return;
        }

        plane.shiftTimedEffects(deltaMs);

        if (freezeEndTime > 0) {
            freezeEndTime += deltaMs;
        }

        if (lastEnemyAttackTime > 0) {
            lastEnemyAttackTime += deltaMs;
        }

        if (boss != null) {
            boss.shiftTimers(deltaMs);
        }
    }

    private long getEffectiveNow() {
        if (status == GameStatus.PAUSED) {
            return pauseStartTime;
        }
        return System.currentTimeMillis();
    }

    private void handleCollisions(long now) {
        Iterator<Bullet> bulletIterator = bullets.iterator();
        while (bulletIterator.hasNext()) {
            Bullet bullet = bulletIterator.next();
            boolean bulletConsumed = false;

            if (boss != null && boss.isActive() && bullet.getBounds().intersects(boss.getBounds())) {
                boss.takeDamage(plane.getBossDamage());
                bulletIterator.remove();
                bulletConsumed = true;
                if (!boss.isActive()) {
                    explosions.add(new Explosion(boss.getCenterX(), boss.getCenterY(), 160));
                    main.getSoundManager().playExplosion();
                    if (currentLevel == 4) {
                        score += 500;
                        beginLevelTransition(5, "Level 4 complete! Boss defeated.");
                    } else {
                        score += 1000;
                        beginLevelTransition(9, "Level 8 complete! Boss defeated.");
                    }
                }
            }

            if (bulletConsumed) {
                continue;
            }

            Iterator<Enemy> enemyIterator = enemies.iterator();
            while (enemyIterator.hasNext()) {
                Enemy enemy = enemyIterator.next();
                if (!enemy.isActive()) {
                    continue;
                }
                if (bullet.getBounds().intersects(enemy.getBounds())) {
                    bulletIterator.remove();
                    bulletConsumed = true;

                    if (bullet.isBombShot()) {
                        processBombShotExplosion(enemy);
                    } else {
                        enemy.takeDamage(1);
                        if (!enemy.isActive()) {
                            destroyEnemy(enemy, enemyIterator);
                        }
                    }
                    break;
                }
            }
        }

        Iterator<Egg> projectileIterator = enemyProjectiles.iterator();
        while (projectileIterator.hasNext()) {
            Egg projectile = projectileIterator.next();
            if (projectile.getBounds().intersects(plane.getBounds())) {
                projectileIterator.remove();
                boolean wasShielded = plane.isShieldActive(now);
                plane.takeHit(now);
                explosions.add(new Explosion(plane.getCenterX(), plane.getCenterY(), wasShielded ? 40 : 70));
                main.getSoundManager().playExplosion();
                if (plane.getLives() <= 0) {
                    setGameOver();
                    return;
                }
            }
        }

        Iterator<PowerUp> powerUpIterator = powerUps.iterator();
        while (powerUpIterator.hasNext()) {
            PowerUp powerUp = powerUpIterator.next();
            if (powerUp.getBounds().intersects(plane.getBounds())) {
                powerUpIterator.remove();
                applyPowerUp(powerUp, now);
            }
        }
    }

    private void destroyEnemy(Enemy enemy, Iterator<Enemy> enemyIterator) {
        score += getEnemyScore(enemy.getType());
        explosions.add(new Explosion(enemy.getCenterX(), enemy.getCenterY(), 70));
        main.getSoundManager().playExplosion();
        maybeSpawnPowerUp(enemy);

        Cell cell = enemy.getCell();
        cell.decrementRemaining();

        enemyIterator.remove();

        if (cell.getRemainingCount() > 0) {
            Enemy replacement = createEnemyForCell(cell, true);
            cell.setCurrentEnemy(replacement);
            enemies.add(replacement);
        } else {
            cell.setCurrentEnemy(null);
        }
    }

    private boolean hasPlaneCollisionWithEnemy() {
        for (Enemy enemy : enemies) {
            if (enemy.isActive() && enemy.getBounds().intersects(plane.getBounds())) {
                return true;
            }
        }

        if (boss != null && boss.isActive() && boss.getBounds().intersects(plane.getBounds())) {
            return true;
        }

        return false;
    }

    private void maybeSpawnPowerUp(Enemy enemy) {
        if (random.nextDouble() > 0.20) {
            return;
        }
        PowerUpType type;
        int roll = random.nextInt(6);
        switch (roll) {
            case 0:
                type = PowerUpType.ADD_FIRE;
                break;
            case 1:
                type = PowerUpType.RAPID_FIRE;
                break;
            case 2:
                type = PowerUpType.EXTRA_LIFE;
                break;
            case 3:
                type = PowerUpType.SHIELD;
                break;
            case 4:
                type = PowerUpType.BOMB_SHOT;
                break;
            default:
                type = PowerUpType.FREEZE_BOMB;
                break;
        }
        powerUps.add(new PowerUp(enemy.getCenterX() - 14, enemy.getCenterY() - 14, type));
    }

    private void applyPowerUp(PowerUp powerUp, long now) {
        plane.applyPowerUp(powerUp.getType(), now);
        if (powerUp.getType() == PowerUpType.FREEZE_BOMB) {
            freezeEndTime = now + 3000;
        }
    }

    private void cleanupEntities() {
        bullets.removeIf(bullet -> bullet.isOffScreen() || !bullet.isActive());
        enemyProjectiles.removeIf(projectile -> projectile.isOffScreen(PANEL_WIDTH, PANEL_HEIGHT) || !projectile.isActive());
        powerUps.removeIf(powerUp -> powerUp.isOffScreen(PANEL_HEIGHT) || !powerUp.isActive());
        explosions.removeIf(explosion -> !explosion.isActive());
    }

    private void updateExplosions() {
        for (Explosion explosion : explosions) {
            explosion.update();
        }
    }

    private void checkLevelProgress(long now) {
        if (status != GameStatus.RUNNING) {
            return;
        }

        if (boss == null) {
            if (currentLevel == 9) {
                if (bonusStageEnemiesRemainingToSpawn <= 0 && enemies.isEmpty()) {
                    if (bonusStageWave >= BONUS_STAGE_TOTAL_WAVES) {
                        score += BONUS_STAGE_COMPLETE_BONUS;
                        setVictory();
                    } else {
                        score += BONUS_STAGE_WAVE_BONUS;
                        startPortalWave(bonusStageWave + 1);
                    }
                }
                return;
            }

            boolean allCleared = true;
            for (Cell cell : cells) {
                if (!cell.isCleared()) {
                    allCleared = false;
                    break;
                }
            }

            if (allCleared) {
                score += 200;
                beginLevelTransition(currentLevel + 1, "Level " + currentLevel + " cleared!");
            }
        }
    }

    private void beginLevelTransition(int targetLevel, String message) {
        if (status != GameStatus.RUNNING) {
            return;
        }
        if (targetLevel > 9) {
            setVictory();
            return;
        }
        status = GameStatus.LEVEL_TRANSITION;
        nextLevel = targetLevel;
        transitionMessage = message;
        transitionEndTime = System.currentTimeMillis() + 1500;
    }

    private void setGameOver() {
        status = GameStatus.GAME_OVER;
        main.getSoundManager().stopMusic();
        main.getSoundManager().playGameOver();
        saveSessionIfNeeded();
    }

    private void setVictory() {
        status = GameStatus.VICTORY;
        main.getSoundManager().stopMusic();
        main.getSoundManager().playWin();
        saveSessionIfNeeded();
    }

    private void saveSessionIfNeeded() {
        if (sessionSaved) {
            return;
        }
        sessionSaved = true;
        main.saveGameResult(score, currentLevel);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBackground(g2d);
        drawEntities(g2d);
        drawHud(g2d);
        drawOverlays(g2d);

        g2d.dispose();
    }

    private void drawBackground(Graphics2D g2d) {
        Image background = (currentLevel % 2 == 0) ? background2 : background1;
        if (background != null) {
            g2d.drawImage(background, 0, 0, PANEL_WIDTH, PANEL_HEIGHT, null);
            return;
        }

        g2d.setPaint(new GradientPaint(0, 0, new Color(6, 10, 30), 0, PANEL_HEIGHT, new Color(20, 40, 80)));
        g2d.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
    }

    private void drawEntities(Graphics2D g2d) {
        if (currentLevel == 9) {
            drawPortalEffects(g2d);
        }
        for (Bullet bullet : bullets) {
            bullet.draw(g2d);
        }
        for (Enemy enemy : enemies) {
            enemy.draw(g2d);
        }
        for (Egg projectile : enemyProjectiles) {
            projectile.draw(g2d);
        }
        for (PowerUp powerUp : powerUps) {
            powerUp.draw(g2d);
        }
        for (Explosion explosion : explosions) {
            explosion.draw(g2d);
        }
        if (boss != null && boss.isActive()) {
            boss.draw(g2d);
            boss.drawHealthBar(g2d, PANEL_WIDTH);
        }
        plane.draw(g2d, getEffectiveNow());
        drawActivePowerUpIcons(g2d, System.currentTimeMillis());
    }

    private void drawHud(Graphics2D g2d) {
        long now = getEffectiveNow();
        g2d.setColor(new Color(0, 0, 0, 160));
        g2d.fillRoundRect(10, 10, 180, currentLevel == 9 ? 120 : 100, 16, 16);
        g2d.fillRoundRect(PANEL_WIDTH - 190, 10, 180, 100, 16, 16);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("User: " + user.getUsername(), 20, 32);
        g2d.drawString("Score: " + score, 20, 52);
        g2d.drawString("Level: " + currentLevel, 20, 72);

        if (currentLevel == 9) {
            g2d.drawString("Wave: " + bonusStageWave + "/" + BONUS_STAGE_TOTAL_WAVES, 20, 92);
            g2d.drawString("Lives: " + plane.getLives(), 20, 112);
        } else {
            g2d.drawString("Lives: " + plane.getLives(), 20, 92);
        }
        g2d.drawString("Fire: x" + plane.getFireLevel(), PANEL_WIDTH - 175, 32);
        g2d.drawString("Shot CD: " + plane.getCurrentShotCooldownMs(now) + "ms", PANEL_WIDTH - 175, 52);
        g2d.drawString("Plane: " + plane.getPlaneType().name(), PANEL_WIDTH - 175, 72);
        g2d.drawString("Freeze: " + formatSeconds(Math.max(0, freezeEndTime - now)), PANEL_WIDTH - 175, 92);

        int indicatorY = 128;
        if (plane.isRapidFireActive(now)) {
            drawPowerIndicator(g2d, "Rapid Fire: " + formatSeconds(plane.getRapidFireRemainingMs(now)), 18, indicatorY, new Color(255, 200, 80));
            indicatorY += 24;
        }
        if (plane.isShieldActive(now)) {
            drawPowerIndicator(g2d, "Shield: " + formatSeconds(plane.getShieldRemainingMs(now)), 18, indicatorY, new Color(130, 220, 255));
            indicatorY += 24;
        }
        if (plane.isBombShotActive(now)) {
            drawPowerIndicator(g2d, "Bomb Shot: " + formatSeconds(plane.getBombShotRemainingMs(now)),
                    18, indicatorY, new Color(107, 30, 195));
            indicatorY += 24;
        }
        if (isFrozen(now)) {
            drawPowerIndicator(g2d, "Freeze: " + formatSeconds(freezeEndTime - now), 18, indicatorY, new Color(140, 240, 255));
        }
    }

    private void drawPowerIndicator(Graphics2D g2d, String text, int x, int y, Color color) {
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRoundRect(x - 8, y - 15, 170, 20, 10, 10);
        g2d.setColor(color);
        g2d.drawString(text, x, y);
    }

    private String formatSeconds(long millis) {
        return String.format("%.1fs", millis / 1000.0);
    }

    private void drawOverlays(Graphics2D g2d) {
        if (status == GameStatus.PAUSED || status == GameStatus.GAME_OVER || status == GameStatus.VICTORY || status == GameStatus.LEVEL_TRANSITION) {
            g2d.setColor(new Color(0, 0, 0, 170));
            g2d.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        }

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 30));

        if (status == GameStatus.PAUSED) {
            g2d.drawString("Paused", 330, 280);
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 16));
            g2d.drawString("Press P to continue", 300, 315);
        } else if (status == GameStatus.GAME_OVER) {
            g2d.drawString("GAME OVER", 290, 270);
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 16));
            g2d.drawString("Press ESC to return to menu", 285, 305);
        } else if (status == GameStatus.VICTORY) {
            g2d.drawString("YOU WON!", 270, 270);
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 16));
            g2d.drawString("Press ESC to return to menu", 285, 305);
        } else if (status == GameStatus.LEVEL_TRANSITION) {
            g2d.drawString(transitionMessage, 180, 280);
        }

        if (isFrozen(getEffectiveNow()) && status == GameStatus.RUNNING) {
            g2d.setColor(new Color(130, 220, 255, 70));
            g2d.setStroke(new BasicStroke(3f));
            g2d.drawRect(3, 3, PANEL_WIDTH - 6, PANEL_HEIGHT - 6);
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_A:
            case KeyEvent.VK_LEFT:
                leftPressed = true;
                break;
            case KeyEvent.VK_D:
            case KeyEvent.VK_RIGHT:
                rightPressed = true;
                break;
            case KeyEvent.VK_W:
            case KeyEvent.VK_UP:
                upPressed = true;
                break;
            case KeyEvent.VK_S:
            case KeyEvent.VK_DOWN:
                downPressed = true;
                break;
            case KeyEvent.VK_SPACE:
                shootPressed = true;
                break;
            case KeyEvent.VK_P:
                togglePause();
                break;
            case KeyEvent.VK_ESCAPE:
                if (status == GameStatus.RUNNING || status == GameStatus.PAUSED || status == GameStatus.LEVEL_TRANSITION) {
                    saveSessionIfNeeded();
                }
                main.exitGameToMenu();
                break;
            case KeyEvent.VK_M:
                if (status == GameStatus.RUNNING) {
                    main.showSettingsFromGame();
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_A:
            case KeyEvent.VK_LEFT:
                leftPressed = false;
                break;
            case KeyEvent.VK_D:
            case KeyEvent.VK_RIGHT:
                rightPressed = false;
                break;
            case KeyEvent.VK_W:
            case KeyEvent.VK_UP:
                upPressed = false;
                break;
            case KeyEvent.VK_S:
            case KeyEvent.VK_DOWN:
                downPressed = false;
                break;
            case KeyEvent.VK_SPACE:
                shootPressed = false;
                break;
            default:
                break;
        }
    }

    private void togglePause() {
        if (status == GameStatus.RUNNING) {
            pauseStartTime = System.currentTimeMillis();
            status = GameStatus.PAUSED;
        } else if (status == GameStatus.PAUSED) {
            long pausedDuration = System.currentTimeMillis() - pauseStartTime;
            shiftPausedTimers(pausedDuration);
            status = GameStatus.RUNNING;
        }
    }

    public void pauseForSettingsMenu() {
        pauseStartTime = System.currentTimeMillis();
        timer.stop();
    }

    public void resumeFromSettingsMenu() {
        long pausedDuration = System.currentTimeMillis() - pauseStartTime;
        shiftPausedTimers(pausedDuration);
        requestFocusInWindow();
        timer.start();
    }

    private void drawActivePowerUpIcons(Graphics2D g2d, long now) {
        int iconSize = 22;

        if (plane.isShieldActive(now)) {
            drawPowerUpIcon(
                    g2d,
                    shieldIcon,
                    (int) plane.getX() - iconSize - 6,
                    (int) (plane.getY() + plane.getHeight() / 2.0 - iconSize - 6),
                    iconSize,
                    "SH",
                    new Color(130, 220, 255)
            );
        }

        if (plane.isBombShotActive(now)) {
            drawPowerUpIcon(
                    g2d,
                    bombShotIcon,
                    (int) plane.getX() - iconSize - 6,
                    (int) (plane.getY() + plane.getHeight() - iconSize + 2),
                    iconSize,
                    "BM",
                    new Color(255, 160, 70)
            );
        }

        if (isFrozen(now)) {
            drawPowerUpIcon(
                    g2d,
                    freezeIcon,
                    (int) (plane.getX() + plane.getWidth() + 4),
                    (int) plane.getY() - iconSize + 20,
                    iconSize,
                    "FR",
                    new Color(140, 240, 255)
            );
        }

        if (plane.isRapidFireActive(now)) {
            drawPowerUpIcon(
                    g2d,
                    rapidFireIcon,
                    (int) (plane.getX() + plane.getWidth() + 4),
                    (int) (plane.getY() + plane.getHeight() - iconSize + 2),
                    iconSize,
                    "RF",
                    new Color(255, 200, 80)
            );
        }
    }

    private void drawPowerUpIcon(Graphics2D g2d, BufferedImage icon, int x, int y, int size,
                                 String fallbackText, Color fallbackColor) {
        if (icon != null) {
            g2d.drawImage(icon, x, y, size, size, null);
            return;
        }

        g2d.setColor(new Color(20, 20, 35, 180));
        g2d.fillRoundRect(x, y, size, size, 8, 8);

        g2d.setColor(fallbackColor);
        g2d.drawRoundRect(x, y, size, size, 8, 8);

        g2d.setFont(g2d.getFont().deriveFont(Font.BOLD, 10f));
        g2d.drawString(fallbackText, x + 4, y + 14);
    }
    private List<Enemy> getBombShotVictims(Enemy centerEnemy) {
        List<Enemy> victims = new ArrayList<>();
        double cx = centerEnemy.getCenterX();
        double cy = centerEnemy.getCenterY();

        for (Enemy enemy : enemies) {
            if (!enemy.isActive()) {
                continue;
            }

            double dx = enemy.getCenterX() - cx;
            double dy = enemy.getCenterY() - cy;
            double distance = Math.hypot(dx, dy);

            if (distance <= BOMB_SHOT_RADIUS) {
                victims.add(enemy);
            }
        }

        return victims;
    }

    private void destroyEnemyDirect(Enemy enemy) {
        if (enemy == null || !enemy.isActive()) {
            return;
        }

        enemy.setActive(false);

        score += getEnemyScore(enemy.getType());
        explosions.add(new Explosion(enemy.getCenterX(), enemy.getCenterY(), 70));
        main.getSoundManager().playExplosion();
        maybeSpawnPowerUp(enemy);

        Cell cell = enemy.getCell();
        enemies.remove(enemy);

        if (cell != null) {
            cell.decrementRemaining();

            if (cell.getRemainingCount() > 0) {
                Enemy replacement = createEnemyForCell(cell, true);
                cell.setCurrentEnemy(replacement);
                enemies.add(replacement);
            } else {
                cell.setCurrentEnemy(null);
            }
        }
    }

    private void processBombShotExplosion(Enemy centerEnemy) {
        List<Enemy> victims = getBombShotVictims(centerEnemy);

        explosions.add(new Explosion(centerEnemy.getCenterX(), centerEnemy.getCenterY(), 110));
        main.getSoundManager().playExplosion();

        List<Enemy> uniqueVictims = new ArrayList<>();
        for (Enemy enemy : victims) {
            if (!uniqueVictims.contains(enemy)) {
                uniqueVictims.add(enemy);
            }
        }

        for (Enemy enemy : uniqueVictims) {
            destroyEnemyDirect(enemy);
        }
    }

    private void initializePortalStage() {
        startPortalWave(1);
    }

    private void startPortalWave(int waveNumber) {
        bonusStageWave = waveNumber;

        cells.clear();
        enemies.clear();
        enemyProjectiles.clear();
        powerUps.clear();

        bonusStageAvailableSlots.clear();
        for (int i = 0; i < BONUS_SLOT_X.length * BONUS_SLOT_Y.length; i++) {
            bonusStageAvailableSlots.add(i);
        }
        Collections.shuffle(bonusStageAvailableSlots, random);

        bonusStageEnemiesRemainingToSpawn = 6 + waveNumber * 3;
        bonusStageNextSpawnTime = System.currentTimeMillis() + 400;
        lastEnemyAttackTime = System.currentTimeMillis();

        transitionMessage = "Wave " + waveNumber + " / " + BONUS_STAGE_TOTAL_WAVES;
    }

    private void updatePortalStage(long now) {
        if (bonusStageEnemiesRemainingToSpawn <= 0 || now < bonusStageNextSpawnTime) {
            return;
        }

        spawnPortalEnemy();
        bonusStageEnemiesRemainingToSpawn--;
        bonusStageNextSpawnTime = now + BONUS_STAGE_SPAWN_INTERVAL_MS;
    }

    private void spawnPortalEnemy() {
        if (bonusStageAvailableSlots.isEmpty()) {
            return;
        }

        int portalIndex = random.nextInt(PORTAL_POINTS.length);
        int slotIndex = bonusStageAvailableSlots.remove(0);

        int xIndex = slotIndex % BONUS_SLOT_X.length;
        int yIndex = slotIndex / BONUS_SLOT_X.length;

        EnemyType type = getPortalEnemyTypeForWave();

        double homeX = BONUS_SLOT_X[xIndex];
        double homeY = BONUS_SLOT_Y[yIndex];

        Cell cell = new Cell(yIndex, xIndex, type, homeX, homeY, 1);
        Enemy enemy = createPortalEnemy(cell, PORTAL_POINTS[portalIndex][0], PORTAL_POINTS[portalIndex][1]);

        cell.setCurrentEnemy(enemy);
        cells.add(cell);
        enemies.add(enemy);
    }

    private EnemyType getPortalEnemyTypeForWave() {
        if (bonusStageWave <= 1) {
            return random.nextBoolean() ? EnemyType.NORMAL : EnemyType.FAST;
        } else if (bonusStageWave == 2) {
            EnemyType[] types = {EnemyType.NORMAL, EnemyType.FAST, EnemyType.ZIGZAG};
            return types[random.nextInt(types.length)];
        }

        EnemyType[] types = {EnemyType.NORMAL, EnemyType.FAST, EnemyType.ZIGZAG, EnemyType.SHOOTER};
        return types[random.nextInt(types.length)];
    }

    private Enemy createPortalEnemy(Cell cell, double spawnX, double spawnY) {
        int health = getEnemyHealth(cell.getType(), 7);

        switch (cell.getType()) {
            case FAST:
                return new FastEnemy(cell, spawnX, spawnY, health, true);
            case ZIGZAG:
                return new ZigzagEnemy(cell, spawnX, spawnY, health, true);
            case SHOOTER:
                return new ShooterEnemy(cell, spawnX, spawnY, health, true);
            case NORMAL:
            default:
                return new NormalEnemy(cell, spawnX, spawnY, health, true);
        }
    }

    private void drawPortalEffects(Graphics2D g2d) {
        long now = System.currentTimeMillis();

        for (int i = 0; i < PORTAL_POINTS.length; i++) {
            int x = (int) PORTAL_POINTS[i][0];
            int y = (int) PORTAL_POINTS[i][1];
            int w = 70;
            int h = 50;
            int pulse = (int) (4 * Math.sin((now + i * 300) / 180.0));

            g2d.setColor(new Color(120, 30, 180, 70));
            g2d.fillOval(x - 8 - pulse, y - 6 - pulse, w + 16 + pulse * 2, h + 12 + pulse * 2);

            g2d.setColor(new Color(70, 10, 120, 180));
            g2d.fillOval(x, y, w, h);

            g2d.setColor(new Color(180, 90, 255, 190));
            g2d.drawOval(x - 2, y - 2, w + 4, h + 4);

            g2d.setColor(new Color(230, 180, 255, 190));
            g2d.drawOval(x + 4, y + 4, w - 8, h - 8);
        }
    }
}