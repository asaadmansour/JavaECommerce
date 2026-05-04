package com.ecommerce.DAO;

import com.ecommerce.model.User;

import java.sql.*;

public class UserDAO {
    private final Connection connection;

    public UserDAO(Connection connection) {
        this.connection = connection;
    }

    public User save(User user) {
        String sql = "INSERT INTO users (name, email, password_hash, phone, role, status) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPasswordHash());
            stmt.setString(4, user.getPhone());
            stmt.setString(5, user.getRole().name());
            stmt.setString(6, user.getStatus().name());

            stmt.executeUpdate(); // saves to DB

            ResultSet keys = stmt.getGeneratedKeys(); // get the auto id
            if (keys.next()) {
                user.setId(keys.getLong(1)); // stamp id onto our object
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to register user", e);
        }

        return user;
    }
    public User findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try(PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1,email);
            ResultSet rs = stmt.executeQuery();
            if(rs.next()) {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setName(rs.getString("name"));
                user.setEmail(rs.getString("email"));
                user.setPasswordHash(rs.getString("password_hash"));
                user.setPhone(rs.getString("phone"));
                user.setRole(User.Role.valueOf(rs.getString("role")));
                user.setStatus(User.Status.valueOf(rs.getString("status")));
                user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                user.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                return user;
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB error finding user", e);
        }
        return null;
    }
    public User findById(Long id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try(PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1,id);
            ResultSet rs = stmt.executeQuery();
            if(rs.next()) {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setName(rs.getString("name"));
                user.setEmail(rs.getString("email"));
                user.setPasswordHash(rs.getString("password_hash"));
                user.setPhone(rs.getString("phone"));
                user.setRole(User.Role.valueOf(rs.getString("role")));
                user.setStatus(User.Status.valueOf(rs.getString("status")));
                user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                user.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                return user;
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB error finding user", e);
        }
        return null;
    }
    public boolean saveRefreshToken(Long userId, String token, Timestamp expiresAt) {
        String sql = "INSERT INTO refresh_tokens (user_id, token, expires_at) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            stmt.setString(2, token);
            stmt.setTimestamp(3, expiresAt);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save refresh token", e);
        }
    }
    public boolean removeRefreshToken(String token) {
        String sql = "DELETE FROM refresh_tokens WHERE token = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, token);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to remove refresh token", e);
        }
    }
    public boolean blacklistToken(String token) {
        String sql = "INSERT INTO token_blacklist (token) VALUES (?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1,token);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to blacklist token", e);
        }
    }
    public boolean isBlacklisted(String token) {
        String sql = "SELECT 1 FROM token_blacklist WHERE token = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, token);
            return stmt.executeQuery().next();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check token blacklist", e);
        }
    }
    public boolean findRefreshToken(String refreshToken) {
        String sql = "SELECT 1 FROM refresh_tokens WHERE token = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, refreshToken);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch(SQLException e) {
            throw new RuntimeException("Failed to get refresh token", e);
        }
    }
}
