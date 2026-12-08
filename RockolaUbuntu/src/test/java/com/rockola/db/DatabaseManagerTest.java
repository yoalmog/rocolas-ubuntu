package com.rockola.db;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Failure-injection tests for {@link DatabaseManager#recordCoinInsertion}.
 * Verifies that the credit balance and daily coin/credit report commit together
 * in a single SQLite transaction, and that a failure rolls both back.
 */
class DatabaseManagerTest {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    @TempDir
    Path tempDir;

    private DatabaseManager db;
    private String jdbcUrl;

    @BeforeEach
    void setUp() {
        Path dbFile = tempDir.resolve("rockola-test.db");
        jdbcUrl = "jdbc:sqlite:" + dbFile.toAbsolutePath();
        db = new DatabaseManager(dbFile);
    }

    private int getCreditBalance() throws SQLException {
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT coin FROM rescue_coin WHERE id = 1")) {
            var rs = ps.executeQuery();
            return rs.next() ? rs.getInt("coin") : -1;
        }
    }

    private int[] getReport(String dia) throws SQLException {
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT cantidad, creditos FROM reporte WHERE dia = ?")) {
            ps.setString(1, dia);
            var rs = ps.executeQuery();
            if (rs.next()) {
                return new int[] { rs.getInt("cantidad"), rs.getInt("creditos") };
            }
            return null;
        }
    }

    @Test
    void recordCoinInsertion_commitsBalanceAndReportAtomically() throws SQLException {
        String today = LocalDate.now().format(DATE_FMT);

        db.recordCoinInsertion(5, 1, 5);

        assertEquals(5, getCreditBalance());
        assertArrayEquals(new int[] { 1, 5 }, getReport(today));

        // A second call accumulates within the same day's report row.
        db.recordCoinInsertion(10, 1, 5);

        assertEquals(10, getCreditBalance());
        assertArrayEquals(new int[] { 2, 10 }, getReport(today));
    }

    @Test
    void recordCoinInsertion_rollsBackWhenCreditRowMissing() throws SQLException {
        String today = LocalDate.now().format(DATE_FMT);

        // First, a successful insertion establishes a baseline.
        db.recordCoinInsertion(5, 1, 5);
        assertEquals(5, getCreditBalance());
        assertArrayEquals(new int[] { 1, 5 }, getReport(today));

        // Remove the credit row so the next call fails mid-transaction.
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM rescue_coin WHERE id = 1")) {
            ps.executeUpdate();
        }

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> db.recordCoinInsertion(99, 1, 99));
        assertInstanceOf(SQLException.class, ex.getCause());

        // Verify rollback: the failed call must not have partially updated the report.
        // (The balance row was deleted by this test's own committed DELETE, so it
        // cannot be restored by recordCoinInsertion's rollback — that is expected.)
        assertArrayEquals(new int[] { 1, 5 }, getReport(today));
    }
}