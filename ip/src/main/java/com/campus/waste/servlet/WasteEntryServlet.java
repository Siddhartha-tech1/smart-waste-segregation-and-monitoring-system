package com.campus.waste.servlet;

import com.campus.waste.config.DBConnection;
import com.campus.waste.model.WasteCategory;
import com.campus.waste.util.AlertService;
import com.campus.waste.util.AuthUtil;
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

@WebServlet("/api/waste-entry")
public class WasteEntryServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer staffId = AuthUtil.getUserId(request);
        if (staffId == null) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_UNAUTHORIZED, false, "Unauthorized");
            return;
        }

        String binIdRaw = request.getParameter("binId");
        String categoryRaw = request.getParameter("category");
        String weightRaw = request.getParameter("weightKg");
        String fillRaw = request.getParameter("fillPercent");
        String notes = request.getParameter("notes");

        int binId = ValidationUtil.parsePositiveInt(binIdRaw, -1);
        WasteCategory category = WasteCategory.fromString(categoryRaw);
        if (binId <= 0 || category == null) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_BAD_REQUEST, false, "Invalid bin/category.");
            return;
        }

        double weightKg;
        double fillPercent;
        try {
            weightKg = ValidationUtil.parseDouble(weightRaw);
            fillPercent = ValidationUtil.parseDouble(fillRaw);
        } catch (Exception ex) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_BAD_REQUEST, false, "Invalid numeric values.");
            return;
        }
        if (weightKg <= 0 || fillPercent < 0 || fillPercent > 100) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_BAD_REQUEST, false, "Invalid weight/fill values.");
            return;
        }

        String binCategory;
        String binCode;
        double limitPercent;
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String lockBinSql = "SELECT category, capacity_limit_percent, bin_code FROM WasteBins WHERE bin_id=? FOR UPDATE";
                try (PreparedStatement ps = connection.prepareStatement(lockBinSql)) {
                    ps.setInt(1, binId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            JsonUtil.writeMessage(response, HttpServletResponse.SC_NOT_FOUND, false, "Bin not found.");
                            connection.rollback();
                            return;
                        }
                        binCategory = rs.getString("category");
                        limitPercent = rs.getDouble("capacity_limit_percent");
                        binCode = rs.getString("bin_code");
                    }
                }

                if (!category.name().equalsIgnoreCase(binCategory)) {
                    JsonUtil.writeMessage(
                            response,
                            HttpServletResponse.SC_BAD_REQUEST,
                            false,
                            "Category mismatch for selected bin."
                    );
                    connection.rollback();
                    return;
                }

                String status = fillPercent >= 100.0 ? "FULL" : fillPercent >= limitPercent ? "WARNING" : "NORMAL";

                String updateBinSql = "UPDATE WasteBins SET current_fill_percent=?, status=? WHERE bin_id=?";
                try (PreparedStatement ps = connection.prepareStatement(updateBinSql)) {
                    ps.setDouble(1, fillPercent);
                    ps.setString(2, status);
                    ps.setInt(3, binId);
                    ps.executeUpdate();
                }

                String insertRecordSql = "INSERT INTO WasteRecords " +
                        "(bin_id, staff_id, category, weight_kg, fill_percent_after_entry, notes) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = connection.prepareStatement(insertRecordSql)) {
                    ps.setInt(1, binId);
                    ps.setInt(2, staffId);
                    ps.setString(3, category.name());
                    ps.setDouble(4, weightKg);
                    ps.setDouble(5, fillPercent);
                    if (ValidationUtil.isBlank(notes)) {
                        ps.setNull(6, java.sql.Types.VARCHAR);
                    } else {
                        ps.setString(6, notes.trim());
                    }
                    ps.executeUpdate();
                }

                AlertService.createBinCapacityAlertIfNeeded(connection, binId, binCode, fillPercent, limitPercent);
                AlertService.createDailyThresholdAlertIfNeeded(connection, category);
                connection.commit();
                JsonUtil.writeMessage(response, HttpServletResponse.SC_OK, true, "Waste entry saved.");
            } catch (Exception ex) {
                connection.rollback();
                JsonUtil.writeMessage(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, false, "Failed to save entry.");
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (Exception ex) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, false, "Database error.");
        }
    }
}
