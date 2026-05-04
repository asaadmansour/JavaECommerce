package com.ecommerce.servlet;

import com.ecommerce.DAO.UserDAO;
import com.ecommerce.util.DBConnection;
import com.ecommerce.util.Jwt;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebFilter("/api/*")
public class AuthFilter implements Filter {
    private UserDAO userDAO;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        try {
            userDAO = new UserDAO(DBConnection.getConnection());
        } catch (SQLException e) {
            throw new ServletException("Failed to initialize AuthFilter", e);
        }
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String path = request.getRequestURI();
        if (path.startsWith("/api/auth/")) {
            chain.doFilter(req, res);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(401);
            response.getWriter().write("{\"error\": \"Missing or invalid Authorization header\"}");
            return;
        }

        String token = authHeader.replace("Bearer ", "");

        if (userDAO.isBlacklisted(token)) {
            response.setStatus(401);
            response.getWriter().write("{\"error\": \"Token has been revoked\"}");
            return;
        }

        try {
            Claims claims = Jwt.parseAccessToken(token);
            Long userId = Long.valueOf(claims.getSubject());
            String role = claims.get("role", String.class);
            request.setAttribute("userId", userId);
            request.setAttribute("role", role);
        } catch (Exception e) {
            response.setStatus(401);
            response.getWriter().write("{\"error\": \"Invalid or expired token\"}");
            return;
        }

        chain.doFilter(req, res);
    }
}
