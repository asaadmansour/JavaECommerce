package com.ecommerce.service;

import com.ecommerce.DAO.UserDAO;
import com.ecommerce.model.User;
import com.ecommerce.util.Jwt;
import com.ecommerce.util.PasswordHashing;

import io.jsonwebtoken.Claims;

import java.util.HashMap;
import java.util.Map;

public class AuthService {
    private final UserDAO userDAO;

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User registerUser(String name, String email, String password) {

        // --- Name validation ---
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Name is required");

        if (name.trim().length() < 2)
            throw new IllegalArgumentException("Name must be at least 2 characters");

        if (name.trim().length() > 100)
            throw new IllegalArgumentException("Name must not exceed 100 characters");

        // --- Email validation ---
        if (email == null || email.trim().isEmpty())
            throw new IllegalArgumentException("Email is required");

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$"))
            throw new IllegalArgumentException("Invalid email format");

        if (email.length() > 255)
            throw new IllegalArgumentException("Email must not exceed 255 characters");

        // --- Password validation ---
        if (password == null || password.isEmpty())
            throw new IllegalArgumentException("Password is required");

        if (password.length() < 8)
            throw new IllegalArgumentException("Password must be at least 8 characters");

        if (password.length() > 72)
            throw new IllegalArgumentException("Password must not exceed 72 characters");

        if (!password.matches(".*[A-Z].*"))
            throw new IllegalArgumentException("Password must contain at least one uppercase letter");

        if (!password.matches(".*[0-9].*"))
            throw new IllegalArgumentException("Password must contain at least one number");

        if (userDAO.findByEmail(email.trim().toLowerCase()) != null)
            throw new IllegalArgumentException("Email already in use");

        String hashed = PasswordHashing.hash(password);

        User user = new User(name.trim(), email.trim().toLowerCase(), hashed);
        user.setRole(User.Role.CUSTOMER);
        user.setStatus(User.Status.ACTIVE);
        userDAO.save(user);
        return user;
    }

    public Map<String, String> login(String email, String password) {
        if (email == null || email.trim().isEmpty())
            throw new IllegalArgumentException("Email is required");

        if (password == null || password.isEmpty())
            throw new IllegalArgumentException("Password is required");

        User user = userDAO.findByEmail(email.trim().toLowerCase());

        if (user == null)
            throw new IllegalArgumentException("Invalid email or password");

        if (!PasswordHashing.verify(password, user.getPasswordHash()))
            throw new IllegalArgumentException("Invalid email or password");

        String refreshToken = Jwt.generateRefreshToken(user);
        String accessToken = Jwt.generateAccessToken(user);

        userDAO.saveRefreshToken(user.getId(),refreshToken,Jwt.getRefreshTokenExpiryDate());

        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", accessToken);
        tokens.put("refreshToken", refreshToken);
        return tokens;
    }
    public void logout(String accessToken,String refreshToken) {
        userDAO.blacklistToken(accessToken);
        userDAO.removeRefreshToken(refreshToken);
    }
    public Map<String, String> refresh(String refreshToken) {
        if (refreshToken == null)
            throw new IllegalArgumentException("Refresh token is required");

        Claims claims;
        try {
            claims = Jwt.parseRefreshToken(refreshToken);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid or expired refresh token");
        }

        if (!userDAO.findRefreshToken(refreshToken))
            throw new IllegalArgumentException("Refresh token not found or revoked");

        Long userId = Long.valueOf(claims.getSubject());
        User user = userDAO.findById(userId);

        if (user == null)
            throw new IllegalArgumentException("User not found");

        userDAO.removeRefreshToken(refreshToken);
        String newRefreshToken = Jwt.generateRefreshToken(user);
        userDAO.saveRefreshToken(userId, newRefreshToken, Jwt.getRefreshTokenExpiryDate());

        String accessToken = Jwt.generateAccessToken(user);

        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", accessToken);
        tokens.put("refreshToken", newRefreshToken);
        return tokens;
    }
}