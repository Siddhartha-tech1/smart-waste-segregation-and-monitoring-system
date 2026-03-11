package com.campus.waste.servlet;

import com.campus.waste.config.DBConnection;
import com.campus.waste.util.JsonUtil;
import com.campus.waste.util.ValidationUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(password)) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_BAD_REQUEST, false, "Username and password required.");
            return;
        }

        String sql = "SELECT user_id, role, full_name FROM Users WHERE username=? AND password_hash=?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, password.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    JsonUtil.writeMessage(response, HttpServletResponse.SC_UNAUTHORIZED, false, "Invalid credentials.");
                    return;
                }

                HttpSession session = request.getSession(true);
                session.setAttribute("userId", rs.getInt("user_id"));
                session.setAttribute("role", rs.getString("role"));
                session.setAttribute("fullName", rs.getString("full_name"));
                session.setAttribute("username", username.trim());

                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("success", true);
                payload.put("message", "Login successful.");
                payload.put("role", rs.getString("role"));
                JsonUtil.writeJson(response, HttpServletResponse.SC_OK, payload);
            }
        } catch (Exception ex) {
            JsonUtil.writeMessage(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, false, "Login failed.");
        }
    }
}
