package com.campus.waste.servlet;

import com.campus.waste.config.DBConnection;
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

@WebServlet("/api/bins/delete")
public class BinDeleteServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!AuthUtil.isAdmin(request)) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_FORBIDDEN, false, "Admin access required.");
            return;
        }

        int binId = ValidationUtil.parsePositiveInt(request.getParameter("binId"), -1);
        if (binId <= 0) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_BAD_REQUEST, false, "Invalid bin id.");
            return;
        }

        String deleteSql = "DELETE FROM WasteBins WHERE bin_id=?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(deleteSql)) {
            ps.setInt(1, binId);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                JsonUtil.writeMessage(response, HttpServletResponse.SC_NOT_FOUND, false, "Bin not found.");
                return;
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            JsonUtil.writeMessage(
                    response,
                    HttpServletResponse.SC_CONFLICT,
                    false,
                    "Cannot delete bin with existing records or alerts."
            );
            return;
        } catch (Exception ex) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, false, "Failed to delete bin.");
            return;
        }

        JsonUtil.writeMessage(response, HttpServletResponse.SC_OK, true, "Bin deleted successfully.");
    }
}
