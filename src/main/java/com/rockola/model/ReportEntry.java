package com.rockola.model;

/**
 * Daily coin and credit summary row from the {@code reporte} table.
 */
public record ReportEntry(String day, int coins, int credits) {
}
