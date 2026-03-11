package com.campus.waste.servlet;

import com.campus.waste.config.DBConnection;
import com.campus.waste.util.JsonUtil;
import com.campus.waste.util.ValidationUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/alerts")
public class AlertsServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int limit = ValidationUtil.parsePositiveInt(request.getParameter("limit"), 10);
        if (limit > 100) {
            limit = 100;
        }
        boolean unresolvedOnly = "true".equalsIgnoreCase(request.getParameter("unresolvedOnly"));

        String sql = "SELECT a.alert_id, a.alert_type, a.message, a.severity, a.is_resolved, a.created_at, wb.bin_code " +
                "FROM Alerts a LEFT JOIN WasteBins wb ON wb.bin_id = a.bin_id " +
                (unresolvedOnly ? "WHERE a.is_resolved = 0 " : "") +
                "ORDER BY a.created_at DESC LIMIT ?";
        List<Map<String, Object>> alerts = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("alertId", rs.getLong("alert_id"));
                    row.put("alertType", rs.getString("alert_type"));
                    row.put("message", rs.getString("message"));
                    row.put("severity", rs.getString("severity"));
                    row.put("isResolved", rs.getBoolean("is_resolved"));
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    row.put("createdAt", createdAt == null ? null : createdAt.getTime());
                    row.put("binCode", rs.getString("bin_code"));
                    alerts.add(row);
                }
            }
        } catch (Exception ex) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, false, "Failed to load alerts.");
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("alerts", alerts);
        JsonUtil.writeJson(response, HttpServletResponse.SC_OK, payload);
    }
}
