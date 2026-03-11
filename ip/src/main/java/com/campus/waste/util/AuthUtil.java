package com.campus.waste.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public final class AuthUtil {
    private AuthUtil() {
    }

    public static Integer getUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute("userId");
        return value instanceof Integer ? (Integer) value : null;
    }

    public static String getRole(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute("role");
        return value == null ? null : value.toString();
    }

    public static boolean isAdmin(HttpServletRequest request) {
        String role = getRole(request);
        return "ADMIN".equalsIgnoreCase(role);
    }
}
