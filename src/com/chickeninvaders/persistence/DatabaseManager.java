package com.chickeninvaders.persistence;

import com.chickeninvaders.model.GameRecord;
import com.chickeninvaders.model.PlaneType;
import com.chickeninvaders.model.ScoreEntry;
import com.chickeninvaders.model.SoundSettings;
import com.chickeninvaders.model.User;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final String url;

    public DatabaseManager(File dbFile) {
        dbFile.getParentFile().mkdirs();
        this.url = "jdbc:sqlite:" + dbFile.getAbsolutePath();
    }

    public void initializeDatabase() {
        String createUsers =
                "CREATE TABLE IF NOT EXISTS users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "username TEXT NOT NULL UNIQUE," +
                        "password TEXT NOT NULL," +
                        "high_score INTEGER NOT NULL DEFAULT 0," +
                        "last_level INTEGER NOT NULL DEFAULT 1," +
                        "music_enabled INTEGER NOT NULL DEFAULT 1," +
                        "shot_sound_enabled INTEGER NOT NULL DEFAULT 1," +
                        "crash_sound_enabled INTEGER NOT NULL DEFAULT 1," +
                        "end_sound_enabled INTEGER NOT NULL DEFAULT 1," +
                        "selected_plane TEXT NOT NULL DEFAULT 'DEFAULT'" +
                        ")";

        String createSessions =
                "CREATE TABLE IF NOT EXISTS game_sessions (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "username TEXT NOT NULL," +
                        "final_score INTEGER NOT NULL," +
                        "last_level_reached INTEGER NOT NULL," +
                        "played_at TEXT NOT NULL," +
                        "music_enabled INTEGER NOT NULL," +
                        "shot_sound_enabled INTEGER NOT NULL," +
                        "crash_sound_enabled INTEGER NOT NULL," +
                        "end_sound_enabled INTEGER NOT NULL" +
                        ")";

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(createUsers);
            statement.executeUpdate(createSessions);
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to initialize database", ex);
        }
    }

    public boolean registerUser(String username, String password, SoundSettings settings) {
        if (usernameExists(username)) {
            return false;
        }

        String sql =
                "INSERT INTO users (username, password, high_score, last_level, music_enabled, " +
                        "shot_sound_enabled, crash_sound_enabled, end_sound_enabled, selected_plane) " +
                        "VALUES (?, ?, 0, 1, ?, ?, ?, ?, 'DEFAULT')";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);
            statement.setInt(3, settings.isBackgroundMusicEnabled() ? 1 : 0);
            statement.setInt(4, settings.isShotSoundEnabled() ? 1 : 0);
            statement.setInt(5, settings.isCrashSoundEnabled() ? 1 : 0);
            statement.setInt(6, settings.isEndSoundEnabled() ? 1 : 0);
            statement.executeUpdate();
            return true;
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to register user", ex);
        }
    }

    public boolean usernameExists(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ? LIMIT 1";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to check username existence", ex);
        }
    }

    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                SoundSettings settings = new SoundSettings(
                        resultSet.getInt("music_enabled") == 1,
                        resultSet.getInt("shot_sound_enabled") == 1,
                        resultSet.getInt("crash_sound_enabled") == 1,
                        resultSet.getInt("end_sound_enabled") == 1
                );
                PlaneType planeType = PlaneType.valueOf(resultSet.getString("selected_plane"));
                return new User(
                        resultSet.getString("username"),
                        resultSet.getString("password"),
                        resultSet.getInt("high_score"),
                        resultSet.getInt("last_level"),
                        settings,
                        planeType
                );
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to login", ex);
        }
    }

    public void updateUserSoundSettings(String username, SoundSettings settings) {
        String sql = "UPDATE users SET music_enabled = ?, shot_sound_enabled = ?, crash_sound_enabled = ?, " +
                "end_sound_enabled = ? WHERE username = ?";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, settings.isBackgroundMusicEnabled() ? 1 : 0);
            statement.setInt(2, settings.isShotSoundEnabled() ? 1 : 0);
            statement.setInt(3, settings.isCrashSoundEnabled() ? 1 : 0);
            statement.setInt(4, settings.isEndSoundEnabled() ? 1 : 0);
            statement.setString(5, username);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to update sound settings", ex);
        }
    }

    public void updateUserProgress(User user) {
        String sql = "UPDATE users SET high_score = ?, last_level = ?, music_enabled = ?, shot_sound_enabled = ?, " +
                "crash_sound_enabled = ?, end_sound_enabled = ?, selected_plane = ? WHERE username = ?";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, user.getHighScore());
            statement.setInt(2, user.getLastLevel());
            statement.setInt(3, user.getSoundSettings().isBackgroundMusicEnabled() ? 1 : 0);
            statement.setInt(4, user.getSoundSettings().isShotSoundEnabled() ? 1 : 0);
            statement.setInt(5, user.getSoundSettings().isCrashSoundEnabled() ? 1 : 0);
            statement.setInt(6, user.getSoundSettings().isEndSoundEnabled() ? 1 : 0);
            statement.setString(7, user.getSelectedPlane().name());
            statement.setString(8, user.getUsername());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to update user progress", ex);
        }
    }

    public void saveGameSession(GameRecord record) {
        String sql = "INSERT INTO game_sessions (username, final_score, last_level_reached, played_at, " +
                "music_enabled, shot_sound_enabled, crash_sound_enabled, end_sound_enabled) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, record.getUsername());
            statement.setInt(2, record.getFinalScore());
            statement.setInt(3, record.getLastLevelReached());
            statement.setString(4, record.getPlayedAt().format(FORMATTER));
            statement.setInt(5, record.getSoundSettings().isBackgroundMusicEnabled() ? 1 : 0);
            statement.setInt(6, record.getSoundSettings().isShotSoundEnabled() ? 1 : 0);
            statement.setInt(7, record.getSoundSettings().isCrashSoundEnabled() ? 1 : 0);
            statement.setInt(8, record.getSoundSettings().isEndSoundEnabled() ? 1 : 0);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to save game session", ex);
        }
    }

    public List<ScoreEntry> getHighScores(int limit) {
        List<ScoreEntry> entries = new ArrayList<ScoreEntry>();
        String sql =
                "SELECT gs.username, gs.final_score, gs.last_level_reached, gs.played_at " +
                        "FROM game_sessions gs " +
                        "INNER JOIN (SELECT username, MAX(final_score) AS best_score FROM game_sessions GROUP BY username) best " +
                        "ON best.username = gs.username AND best.best_score = gs.final_score " +
                        "WHERE gs.id = (SELECT MIN(gs2.id) FROM game_sessions gs2 WHERE gs2.username = gs.username AND gs2.final_score = gs.final_score) " +
                        "ORDER BY gs.final_score DESC, gs.played_at ASC LIMIT ?";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    entries.add(new ScoreEntry(
                            resultSet.getString("username"),
                            resultSet.getInt("final_score"),
                            resultSet.getInt("last_level_reached"),
                            resultSet.getString("played_at")
                    ));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to fetch high scores", ex);
        }
        return entries;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    public void updateSelectedPlane(String username, PlaneType planeType) {
        String sql = "UPDATE users SET selected_plane = ? WHERE username = ?";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, planeType.name());
            statement.setString(2, username);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to update selected plane", ex);
        }
    }
}