package com.campus.waste.util;

import com.campus.waste.model.WasteCategory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

public final class AlertService {
    private static final Map<WasteCategory, Double> DAILY_THRESHOLDS_KG = new EnumMap<>(WasteCategory.class);

    static {
        DAILY_THRESHOLDS_KG.put(WasteCategory.BIO_DEGRADABLE, 150.0);
        DAILY_THRESHOLDS_KG.put(WasteCategory.PLASTIC, 100.0);
        DAILY_THRESHOLDS_KG.put(WasteCategory.PAPER, 120.0);
        DAILY_THRESHOLDS_KG.put(WasteCategory.METAL, 120.0);
    }

    private AlertService() {
    }

    public static void createBinCapacityAlertIfNeeded(
            Connection connection,
            int binId,
            String binCode,
            double fillPercent,
            double limitPercent
    ) throws SQLException {
        if (fillPercent < limitPercent) {
            return;
        }

        String existsSql = "SELECT 1 FROM Alerts " +
                "WHERE alert_type='BIN_CAPACITY' AND bin_id=? AND is_resolved=0 LIMIT 1";
        try (PreparedStatement ps = connection.prepareStatement(existsSql)) {
            ps.setInt(1, binId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }

        String severity = fillPercent >= 95.0 ? "CRITICAL" : fillPercent >= 85.0 ? "HIGH" : "MEDIUM";
        String message = String.format(
                Locale.ROOT,
                "Bin %s crossed safe capacity (%.2f%% / limit %.2f%%).",
                binCode,
                fillPercent,
                limitPercent
        );

        String insertSql = "INSERT INTO Alerts (bin_id, alert_type, message, severity, is_resolved) " +
                "VALUES (?, 'BIN_CAPACITY', ?, ?, 0)";
        try (PreparedStatement ps = connection.prepareStatement(insertSql)) {
            ps.setInt(1, binId);
            ps.setString(2, message);
            ps.setString(3, severity);
            ps.executeUpdate();
        }
    }

    public static void createDailyThresholdAlertIfNeeded(Connection connection, WasteCategory category) throws SQLException {
        if (category == null) {
            return;
        }
        Double threshold = DAILY_THRESHOLDS_KG.get(category);
        if (threshold == null) {
            return;
        }

        String sumSql = "SELECT COALESCE(SUM(weight_kg), 0) FROM WasteRecords WHERE category=? AND DATE(recorded_at)=CURDATE()";
        double totalToday;
        try (PreparedStatement ps = connection.prepareStatement(sumSql)) {
            ps.setString(1, category.name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                totalToday = rs.getDouble(1);
            }
        }
        if (totalToday <= threshold) {
            return;
        }

        String existsSql = "SELECT 1 FROM Alerts " +
                "WHERE alert_type='DAILY_THRESHOLD' AND DATE(created_at)=CURDATE() " +
                "AND LOWER(message) LIKE ? AND is_resolved=0 LIMIT 1";
        String label = category.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        try (PreparedStatement ps = connection.prepareStatement(existsSql)) {
            ps.setString(1, "%" + label + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }

        String first = label.substring(0, 1).toUpperCase(Locale.ROOT);
        String message = "Daily " + first + label.substring(1) + " waste threshold exceeded for today.";

        String insertSql = "INSERT INTO Alerts (bin_id, alert_type, message, severity, is_resolved) " +
                "VALUES (NULL, 'DAILY_THRESHOLD', ?, 'HIGH', 0)";
        try (PreparedStatement ps = connection.prepareStatement(insertSql)) {
            ps.setString(1, message);
            ps.executeUpdate();
        }
    }
}
