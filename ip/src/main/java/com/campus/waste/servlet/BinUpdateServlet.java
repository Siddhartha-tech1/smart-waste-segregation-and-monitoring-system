package com.campus.waste.servlet;

import com.campus.waste.config.DBConnection;
import com.campus.waste.model.WasteCategory;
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

@WebServlet("/api/bins/update")
public class BinUpdateServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!AuthUtil.isAdmin(request)) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_FORBIDDEN, false, "Admin access required.");
            return;
        }

        int binId = ValidationUtil.parsePositiveInt(request.getParameter("binId"), -1);
        String locationRaw = request.getParameter("location");
        String categoryRaw = request.getParameter("category");
        String capacityKgRaw = request.getParameter("capacityKg");
        String limitPercentRaw = request.getParameter("capacityLimitPercent");

        String location = locationRaw == null ? "" : locationRaw.trim();
        WasteCategory category = WasteCategory.fromString(categoryRaw);
        if (binId <= 0 || ValidationUtil.isBlank(location) || category == null || location.length() > 150) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_BAD_REQUEST, false, "Invalid bin details.");
            return;
        }

        double capacityKg;
        double capacityLimitPercent;
        try {
            capacityKg = ValidationUtil.parseDouble(capacityKgRaw);
            capacityLimitPercent = ValidationUtil.parseDouble(limitPercentRaw);
        } catch (Exception ex) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_BAD_REQUEST, false, "Invalid numeric values.");
            return;
        }

        if (capacityKg <= 0 || capacityLimitPercent <= 0 || capacityLimitPercent > 100) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_BAD_REQUEST, false, "Capacity/limit values out of range.");
            return;
        }

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                double currentFillPercent;
                String lockSql = "SELECT current_fill_percent FROM WasteBins WHERE bin_id=? FOR UPDATE";
                try (PreparedStatement ps = connection.prepareStatement(lockSql)) {
                    ps.setInt(1, binId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            connection.rollback();
                            JsonUtil.writeMessage(response, HttpServletResponse.SC_NOT_FOUND, false, "Bin not found.");
                            return;
                        }
                        currentFillPercent = rs.getDouble("current_fill_percent");
                    }
                }

                String status = currentFillPercent >= 100.0
                        ? "FULL"
                        : currentFillPercent >= capacityLimitPercent ? "WARNING" : "NORMAL";

                String updateSql = "UPDATE WasteBins SET location=?, category=?, capacity_kg=?, capacity_limit_percent=?, status=? " +
                        "WHERE bin_id=?";
                try (PreparedStatement ps = connection.prepareStatement(updateSql)) {
                    ps.setString(1, location);
                    ps.setString(2, category.name());
                    ps.setDouble(3, capacityKg);
                    ps.setDouble(4, capacityLimitPercent);
                    ps.setString(5, status);
                    ps.setInt(6, binId);
                    ps.executeUpdate();
                }

                connection.commit();
            } catch (Exception ex) {
                connection.rollback();
                JsonUtil.writeMessage(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, false, "Failed to update bin.");
                return;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (Exception ex) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, false, "Database error.");
            return;
        }

        JsonUtil.writeMessage(response, HttpServletResponse.SC_OK, true, "Bin updated successfully.");
    }
}
