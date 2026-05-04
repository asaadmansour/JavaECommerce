package com.ecommerce.servlet;
import com.ecommerce.DAO.UserDAO;
import com.ecommerce.model.User;
import com.ecommerce.service.AuthService;
import com.ecommerce.util.DBConnection;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.google.gson.JsonObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/auth/*")
public class AuthServlet extends HttpServlet {
    private AuthService authService;
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class,
                (com.google.gson.JsonSerializer<LocalDateTime>) (src, type, ctx) ->
                    new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
            .create();
    @Override
    public void init() throws ServletException {
        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        UserDAO userDAO = new UserDAO(connection);
        authService = new AuthService(userDAO);
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        String path = req.getPathInfo();
        if (path == null) {
            res.setStatus(404);
            return;
        }
        switch (path) {
                case "/register" -> handleRegister(req, res);
                case "/login"    -> handleLogin(req, res);
                case "/logout"   -> handleLogout(req, res);
                case "/refresh"   -> handleRefresh(req, res);
                default          -> res.setStatus(404);
        }
    }
    private void handleRegister(HttpServletRequest req, HttpServletResponse res) throws IOException {
        JsonObject body = gson.fromJson(req.getReader(),JsonObject.class);
        String name = body.has("name") ? body.get("name").getAsString() : null;
        String email = body.has("email") ? body.get("email").getAsString() : null;
        String password = body.has("password") ? body.get("password").getAsString() : null;
        try {
            User user = authService.registerUser(name,email,password);
            res.setStatus(201);
            res.getWriter().write(gson.toJson(user));
        } catch (IllegalArgumentException e) {
            res.setStatus(400);
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
    private void handleLogin(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        JsonObject body = gson.fromJson(req.getReader(), JsonObject.class);
        String email = body.has("email") ? body.get("email").getAsString() : null;
        String password = body.has("password") ? body.get("password").getAsString() : null;
        try {
            Map<String, String> tokens = authService.login(email, password);
            String refreshToken = tokens.remove("refreshToken");
            res.setStatus(200);
            res.setHeader("Set-Cookie",
                "refreshToken=" + refreshToken + "; HttpOnly; Secure; SameSite=Strict; Path=/api/auth; Max-Age=604800");
            res.getWriter().write(gson.toJson(Map.of("accessToken", tokens.get("accessToken"))));
        } catch (IllegalArgumentException e) {
            res.setStatus(400);
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
    private void handleLogout(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        String accessToken = req.getHeader("Authorization").replace("Bearer ", "");
        String refreshToken = null;
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("refreshToken".equals(c.getName())) {
                    refreshToken = c.getValue();
                    break;
                }
            }
        }
        try {
            authService.logout(accessToken, refreshToken);
            res.setHeader("Set-Cookie",
                "refreshToken=; HttpOnly; Secure; SameSite=Strict; Path=/api/auth; Max-Age=0");
            res.setStatus(200);
            res.getWriter().write("{\"message\": \"Logged out successfully\"}");
        } catch (IllegalArgumentException e) {
            res.setStatus(400);
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
    private void handleRefresh(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        String refreshToken = null;
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("refreshToken".equals(c.getName())) {
                    refreshToken = c.getValue();
                    break;
                }
            }
        }
        try {
            Map<String, String> tokens = authService.refresh(refreshToken);
            String newRefreshToken = tokens.get("refreshToken");
            res.setHeader("Set-Cookie",
                "refreshToken=" + newRefreshToken + "; HttpOnly; Secure; SameSite=Strict; Path=/api/auth; Max-Age=604800");
            res.setStatus(200);
            res.getWriter().write(gson.toJson(Map.of("accessToken", tokens.get("accessToken"))));
        } catch (IllegalArgumentException e) {
            res.setStatus(401);
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}
