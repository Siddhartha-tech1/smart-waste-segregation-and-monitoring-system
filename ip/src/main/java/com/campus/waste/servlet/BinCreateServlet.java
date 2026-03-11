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
import java.sql.SQLIntegrityConstraintViolationException;

@WebServlet("/api/bins")
public class BinCreateServlet extends HttpServlet {
    private static final String BIN_CODE_REGEX = "^[A-Z]{3}-[A-Z0-9]{2,6}$";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!AuthUtil.isAdmin(request)) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_FORBIDDEN, false, "Admin access required.");
            return;
        }

        String binCodeRaw = request.getParameter("binCode");
        String locationRaw = request.getParameter("location");
        String categoryRaw = request.getParameter("category");
        String capacityKgRaw = request.getParameter("capacityKg");
        String limitPercentRaw = request.getParameter("capacityLimitPercent");

        String binCode = binCodeRaw == null ? "" : binCodeRaw.trim().toUpperCase();
        String location = locationRaw == null ? "" : locationRaw.trim();
        WasteCategory category = WasteCategory.fromString(categoryRaw);

        if (ValidationUtil.isBlank(binCode) || ValidationUtil.isBlank(location) || category == null) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_BAD_REQUEST, false, "Invalid bin details.");
            return;
        }
        if (binCode.length() > 30 || location.length() > 150) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_BAD_REQUEST, false, "Bin code/location too long.");
            return;
        }
        if (!binCode.matches(BIN_CODE_REGEX)) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_BAD_REQUEST, false, "Invalid bin code format. Use format like BIO-A1.");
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

        String sql = "INSERT INTO WasteBins " +
                "(bin_code, location, category, capacity_kg, current_fill_percent, capacity_limit_percent, status) " +
                "VALUES (?, ?, ?, ?, 0.00, ?, 'NORMAL')";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, binCode);
            ps.setString(2, location);
            ps.setString(3, category.name());
            ps.setDouble(4, capacityKg);
            ps.setDouble(5, capacityLimitPercent);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException ex) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_CONFLICT, false, "Bin code already exists.");
            return;
        } catch (Exception ex) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, false, "Failed to add bin.");
            return;
        }

        JsonUtil.writeMessage(response, HttpServletResponse.SC_OK, true, "Bin added successfully.");
    }
}
