package com.campus.waste.servlet;

import com.campus.waste.config.DBConnection;
import com.campus.waste.util.JsonUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/bin-status")
public class BinStatusServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String sql = "SELECT bin_id, bin_code, location, category, capacity_kg, current_fill_percent, " +
                "capacity_limit_percent, status FROM WasteBins ORDER BY bin_id";
        List<Map<String, Object>> bins = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("binId", rs.getInt("bin_id"));
                row.put("binCode", rs.getString("bin_code"));
                row.put("location", rs.getString("location"));
                row.put("category", rs.getString("category"));
                row.put("capacityKg", rs.getDouble("capacity_kg"));
                row.put("currentFillPercent", rs.getDouble("current_fill_percent"));
                row.put("capacityLimitPercent", rs.getDouble("capacity_limit_percent"));
                row.put("status", rs.getString("status"));
                bins.add(row);
            }
        } catch (Exception ex) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, false, "Failed to load bins.");
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("bins", bins);
        JsonUtil.writeJson(response, HttpServletResponse.SC_OK, payload);
    }
}
