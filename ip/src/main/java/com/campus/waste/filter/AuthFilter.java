package com.campus.waste.filter;

import com.campus.waste.util.AuthUtil;
import com.campus.waste.util.JsonUtil;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/*")
public class AuthFilter implements Filter {
    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        Integer userId = AuthUtil.getUserId(req);
        if (userId == null) {
            if (path.startsWith("/api/")) {
                JsonUtil.writeMessage(res, HttpServletResponse.SC_UNAUTHORIZED, false, "Unauthorized");
            } else {
                res.sendRedirect(req.getContextPath() + "/login.jsp");
            }
            return;
        }

        if ("/admin-dashboard.jsp".equals(path) && !AuthUtil.isAdmin(req)) {
            res.sendRedirect(req.getContextPath() + "/staff-dashboard.jsp");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }

    private boolean isPublicPath(String path) {
        return "/".equals(path)
                || "/index.jsp".equals(path)
                || "/login.jsp".equals(path)
                || "/api/login".equals(path)
                || path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/favicon");
    }
}
