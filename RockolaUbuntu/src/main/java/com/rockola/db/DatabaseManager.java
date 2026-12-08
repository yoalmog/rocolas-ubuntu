package com.rockola.db;

import com.rockola.model.AppConfig;
import com.rockola.model.ReportEntry;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages the embedded SQLite database ({@code rockola.db}), creating all tables
 * and default configuration automatically on first launch.
 */
public class DatabaseManager {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String jdbcUrl;

    public DatabaseManager(Path dbFile) {
        this.jdbcUrl = "jdbc:sqlite:" + dbFile.toAbsolutePath();
        initializeSchema();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    private void initializeSchema() {
        try (Connection conn = connect(); Statement st = conn.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS config (
                    id INTEGER PRIMARY KEY CHECK (id = 1),
                    media_path TEXT NOT NULL,
                    credit_per_coin INTEGER NOT NULL DEFAULT 1,
                    free_play INTEGER NOT NULL DEFAULT 0,
                    demo_enabled INTEGER NOT NULL DEFAULT 0,
                    demo_interval_sec INTEGER NOT NULL DEFAULT 180,
                    volume INTEGER NOT NULL DEFAULT 85,
                    fullscreen INTEGER NOT NULL DEFAULT 1,
                    pwd_config TEXT NOT NULL DEFAULT '1234',
                    pwd_report TEXT NOT NULL DEFAULT '1234'
                )
                """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS teclado (
                    id INTEGER PRIMARY KEY CHECK (id = 1),
                    key_left TEXT NOT NULL DEFAULT 'LEFT',
                    key_right TEXT NOT NULL DEFAULT 'RIGHT',
                    key_up TEXT NOT NULL DEFAULT 'UP',
                    key_down TEXT NOT NULL DEFAULT 'DOWN',
                    key_play TEXT NOT NULL DEFAULT 'ENTER',
                    key_coin TEXT NOT NULL DEFAULT 'C',
                    key_delete TEXT NOT NULL DEFAULT 'DELETE',
                    key_reporte TEXT NOT NULL DEFAULT 'F2',
                    key_config TEXT NOT NULL DEFAULT 'F1',
                    key_credgratis TEXT NOT NULL DEFAULT 'F4'
                )
                """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS formatos (
                    ext TEXT PRIMARY KEY,
                    tipo TEXT NOT NULL,
                    enabled INTEGER NOT NULL DEFAULT 1
                )
                """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS rescue_coin (
                    id INTEGER PRIMARY KEY CHECK (id = 1),
                    coin INTEGER NOT NULL DEFAULT 0
                )
                """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS reporte (
                    dia TEXT PRIMARY KEY,
                    cantidad INTEGER NOT NULL DEFAULT 0,
                    creditos INTEGER NOT NULL DEFAULT 0
                )
                """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS historial (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    fecha_limpieza TEXT NOT NULL,
                    total_monedas INTEGER NOT NULL,
                    total_creditos INTEGER NOT NULL
                )
                """);

            String defaultMedia = System.getenv().getOrDefault("ROCKOLA_MEDIA_DIR", "/media/VIDEOS/VIDEOX");
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT OR IGNORE INTO config (id, media_path) VALUES (1, ?)")) {
                ps.setString(1, defaultMedia);
                ps.executeUpdate();
            }

            st.execute("INSERT OR IGNORE INTO teclado (id) VALUES (1)");
            st.execute("INSERT OR IGNORE INTO rescue_coin (id, coin) VALUES (1, 0)");

            String[][] defaultFormats = {
                {".mp3", "AUDIO"}, {".wav", "AUDIO"}, {".flac", "AUDIO"},
                {".m4a", "AUDIO"}, {".ogg", "AUDIO"}, {".aac", "AUDIO"},
                {".mp4", "VIDEO"}, {".mkv", "VIDEO"}, {".avi", "VIDEO"},
                {".mpg", "VIDEO"}, {".mpeg", "VIDEO"}, {".wmv", "VIDEO"},
                {".flv", "VIDEO"}, {".webm", "VIDEO"}, {".mov", "VIDEO"}
            };
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT OR IGNORE INTO formatos (ext, tipo, enabled) VALUES (?, ?, 1)")) {
                for (String[] fmt : defaultFormats) {
                    ps.setString(1, fmt[0]);
                    ps.setString(2, fmt[1]);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize SQLite database", e);
        }
    }

    public AppConfig loadConfig() {
        AppConfig cfg = new AppConfig();
        try (Connection conn = connect(); Statement st = conn.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT * FROM config WHERE id = 1")) {
                if (rs.next()) {
                    cfg.setMediaPath(rs.getString("media_path"));
                    cfg.setCreditPerCoin(rs.getInt("credit_per_coin"));
                    cfg.setFreePlay(rs.getInt("free_play") == 1);
                    cfg.setDemoEnabled(rs.getInt("demo_enabled") == 1);
                    cfg.setDemoIntervalSec(rs.getInt("demo_interval_sec"));
                    cfg.setVolume(rs.getInt("volume"));
                    cfg.setFullscreen(rs.getInt("fullscreen") == 1);
                    cfg.setPwdConfig(rs.getString("pwd_config"));
                    cfg.setPwdReport(rs.getString("pwd_report"));
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM teclado WHERE id = 1")) {
                if (rs.next()) {
                    cfg.setKeyLeft(rs.getString("key_left"));
                    cfg.setKeyRight(rs.getString("key_right"));
                    cfg.setKeyUp(rs.getString("key_up"));
                    cfg.setKeyDown(rs.getString("key_down"));
                    cfg.setKeyPlay(rs.getString("key_play"));
                    cfg.setKeyCoin(rs.getString("key_coin"));
                    cfg.setKeyDelete(rs.getString("key_delete"));
                    cfg.setKeyReport(rs.getString("key_reporte"));
                    cfg.setKeyConfig(rs.getString("key_config"));
                    cfg.setKeyFreeCredit(rs.getString("key_credgratis"));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load configuration", e);
        }
        return cfg;
    }

    public void saveConfig(AppConfig cfg) {
        try (Connection conn = connect()) {
            try (PreparedStatement ps = conn.prepareStatement("""
                UPDATE config SET
                    media_path = ?, credit_per_coin = ?, free_play = ?,
                    demo_enabled = ?, demo_interval_sec = ?, volume = ?,
                    fullscreen = ?, pwd_config = ?, pwd_report = ?
                WHERE id = 1
                """)) {
                ps.setString(1, cfg.getMediaPath());
                ps.setInt(2, Math.max(1, cfg.getCreditPerCoin()));
                ps.setInt(3, cfg.isFreePlay() ? 1 : 0);
                ps.setInt(4, cfg.isDemoEnabled() ? 1 : 0);
                ps.setInt(5, Math.max(15, cfg.getDemoIntervalSec()));
                ps.setInt(6, Math.max(0, Math.min(100, cfg.getVolume())));
                ps.setInt(7, cfg.isFullscreen() ? 1 : 0);
                ps.setString(8, cfg.getPwdConfig());
                ps.setString(9, cfg.getPwdReport());
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement("""
                UPDATE teclado SET
                    key_left = ?, key_right = ?, key_up = ?, key_down = ?,
                    key_play = ?, key_coin = ?, key_delete = ?, key_reporte = ?,
                    key_config = ?, key_credgratis = ?
                WHERE id = 1
                """)) {
                ps.setString(1, cfg.getKeyLeft());
                ps.setString(2, cfg.getKeyRight());
                ps.setString(3, cfg.getKeyUp());
                ps.setString(4, cfg.getKeyDown());
                ps.setString(5, cfg.getKeyPlay());
                ps.setString(6, cfg.getKeyCoin());
                ps.setString(7, cfg.getKeyDelete());
                ps.setString(8, cfg.getKeyReport());
                ps.setString(9, cfg.getKeyConfig());
                ps.setString(10, cfg.getKeyFreeCredit());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save configuration", e);
        }
    }

    public Map<String, String> getEnabledFormats() {
        Map<String, String> map = new LinkedHashMap<>();
        try (Connection conn = connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT ext, tipo FROM formatos WHERE enabled = 1 ORDER BY tipo, ext")) {
            while (rs.next()) {
                map.put(rs.getString("ext").toLowerCase(), rs.getString("tipo"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load formats", e);
        }
        return map;
    }

    public int getSavedCredits() {
        try (Connection conn = connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT coin FROM rescue_coin WHERE id = 1")) {
            return rs.next() ? rs.getInt("coin") : 0;
        } catch (SQLException e) {
            return 0;
        }
    }

    public void saveCredits(int credits) {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement("UPDATE rescue_coin SET coin = ? WHERE id = 1")) {
            ps.setInt(1, Math.max(0, credits));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to persist credits", e);
        }
    }

    /** Persist the credit balance and the corresponding coin report atomically. */
    public void recordCoinInsertion(int newCreditBalance, int coinsAdded, int creditsAdded) {
        String today = LocalDate.now().format(DATE_FMT);
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE rescue_coin SET coin = ? WHERE id = 1")) {
                    ps.setInt(1, Math.max(0, newCreditBalance));
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Credit balance row is missing");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement("""
                    INSERT INTO reporte (dia, cantidad, creditos) VALUES (?, ?, ?)
                    ON CONFLICT(dia) DO UPDATE SET
                        cantidad = cantidad + excluded.cantidad,
                        creditos = creditos + excluded.creditos
                    """)) {
                    ps.setString(1, today);
                    ps.setInt(2, Math.max(0, coinsAdded));
                    ps.setInt(3, Math.max(0, creditsAdded));
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to persist coin and report atomically", e);
        }
    }

    /** Persist a free-play/test credit pulse without counting a physical coin. */
    public void persistCreditBalance(int newCreditBalance) {
        saveCredits(newCreditBalance);
    }

    public void recordCoin(int coinsAdded, int creditsAdded) {
        String today = LocalDate.now().format(DATE_FMT);
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO reporte (dia, cantidad, creditos) VALUES (?, ?, ?)
                ON CONFLICT(dia) DO UPDATE SET
                    cantidad = cantidad + excluded.cantidad,
                    creditos = creditos + excluded.creditos
                """)) {
            ps.setString(1, today);
            ps.setInt(2, coinsAdded);
            ps.setInt(3, creditsAdded);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to record coin in report", e);
        }
    }

    public List<ReportEntry> getReports() {
        List<ReportEntry> list = new ArrayList<>();
        try (Connection conn = connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT dia, cantidad, creditos FROM reporte ORDER BY dia DESC")) {
            while (rs.next()) {
                list.add(new ReportEntry(rs.getString("dia"), rs.getInt("cantidad"), rs.getInt("creditos")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to read reports", e);
        }
        return list;
    }

    public void clearAndArchiveReports() {
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            int totalCoins = 0;
            int totalCredits = 0;
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(cantidad),0), COALESCE(SUM(creditos),0) FROM reporte")) {
                if (rs.next()) {
                    totalCoins = rs.getInt(1);
                    totalCredits = rs.getInt(2);
                }
            }
            if (totalCoins > 0 || totalCredits > 0) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO historial (fecha_limpieza, total_monedas, total_creditos) VALUES (?, ?, ?)")) {
                    ps.setString(1, LocalDateTime.now().format(TS_FMT));
                    ps.setInt(2, totalCoins);
                    ps.setInt(3, totalCredits);
                    ps.executeUpdate();
                }
            }
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("DELETE FROM reporte");
            }
            conn.commit();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to clear reports", e);
        }
    }
}
