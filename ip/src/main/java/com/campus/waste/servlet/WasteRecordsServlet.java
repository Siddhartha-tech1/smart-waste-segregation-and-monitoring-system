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

@WebServlet("/api/waste-records")
public class WasteRecordsServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int limit = ValidationUtil.parsePositiveInt(request.getParameter("limit"), 10);
        if (limit > 100) {
            limit = 100;
        }

        String sql = "SELECT wr.category, wr.weight_kg, wr.fill_percent_after_entry, wr.recorded_at, " +
                "wb.bin_code, u.full_name " +
                "FROM WasteRecords wr " +
                "JOIN WasteBins wb ON wb.bin_id = wr.bin_id " +
                "JOIN Users u ON u.user_id = wr.staff_id " +
                "ORDER BY wr.recorded_at DESC LIMIT ?";
        List<Map<String, Object>> records = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("category", rs.getString("category"));
                    row.put("weightKg", rs.getDouble("weight_kg"));
                    row.put("fillPercent", rs.getDouble("fill_percent_after_entry"));
                    Timestamp recordedAt = rs.getTimestamp("recorded_at");
                    row.put("recordedAt", recordedAt == null ? null : recordedAt.getTime());
                    row.put("binCode", rs.getString("bin_code"));
                    row.put("staffName", rs.getString("full_name"));
                    records.add(row);
                }
            }
        } catch (Exception ex) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, false, "Failed to load records.");
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("records", records);
        JsonUtil.writeJson(response, HttpServletResponse.SC_OK, payload);
    }
}
