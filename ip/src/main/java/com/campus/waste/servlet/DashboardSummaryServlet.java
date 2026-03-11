package com.campus.waste.servlet;

import com.campus.waste.config.DBConnection;
import com.campus.waste.model.WasteCategory;
import com.campus.waste.util.JsonUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/api/dashboard-summary")
public class DashboardSummaryServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Map<String, Object> categorySummary = new LinkedHashMap<>();
        for (WasteCategory category : WasteCategory.values()) {
            categorySummary.put(category.name(), 0.0);
        }

        int totalEntriesToday = 0;
        int binsOverLimit = 0;
        int unresolvedAlerts = 0;

        try (Connection connection = DBConnection.getConnection()) {
            String categorySql = "SELECT category, COALESCE(SUM(weight_kg), 0) AS total_kg " +
                    "FROM WasteRecords WHERE DATE(recorded_at)=CURDATE() GROUP BY category";
            try (PreparedStatement ps = connection.prepareStatement(categorySql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    categorySummary.put(rs.getString("category"), rs.getDouble("total_kg"));
                }
            }

            String entriesSql = "SELECT COUNT(*) FROM WasteRecords WHERE DATE(recorded_at)=CURDATE()";
            try (PreparedStatement ps = connection.prepareStatement(entriesSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalEntriesToday = rs.getInt(1);
                }
            }

            String binsSql = "SELECT COUNT(*) FROM WasteBins WHERE current_fill_percent >= capacity_limit_percent";
            try (PreparedStatement ps = connection.prepareStatement(binsSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    binsOverLimit = rs.getInt(1);
                }
            }

            String alertsSql = "SELECT COUNT(*) FROM Alerts WHERE is_resolved = 0";
            try (PreparedStatement ps = connection.prepareStatement(alertsSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    unresolvedAlerts = rs.getInt(1);
                }
            }
        } catch (Exception ex) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, false, "Failed to load summary.");
            return;
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("categorySummary", categorySummary);
        summary.put("totalEntriesToday", totalEntriesToday);
        summary.put("binsOverLimit", binsOverLimit);
        summary.put("unresolvedAlerts", unresolvedAlerts);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("summary", summary);
        JsonUtil.writeJson(response, HttpServletResponse.SC_OK, payload);
    }
}
