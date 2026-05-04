package com.ecommerce.util;
import com.ecommerce.model.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.sql.Timestamp;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class Jwt {
    private static final SecretKey ACCESS_SECRET  = Keys.hmacShaKeyFor(
            EnvConfig.get("JWT_ACCESS_SECRET").getBytes());
    private static final SecretKey REFRESH_SECRET = Keys.hmacShaKeyFor(
            EnvConfig.get("JWT_REFRESH_SECRET").getBytes());
    private static final long ACCESS_EXPIRY  = 15 * 60 * 1000L;        // 15 minutes
    private static final long REFRESH_EXPIRY = 7  * 24 * 60 * 60 * 1000L;
    public static String generateAccessToken(User user) {
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("role",user.getRole())
                .claim("email",user.getEmail())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + ACCESS_EXPIRY))
                .signWith(ACCESS_SECRET)
                .compact();
    }
    public static String generateRefreshToken(User user) {
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("role",user.getRole())
                .claim("email",user.getEmail())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + REFRESH_EXPIRY))
                .signWith(REFRESH_SECRET)
                .compact();
    }
    public static Timestamp getRefreshTokenExpiryDate() {
        return new Timestamp(System.currentTimeMillis() + REFRESH_EXPIRY);
    }
    public static Claims parseAccessToken(String token) {
        return Jwts.parser()
                .verifyWith(ACCESS_SECRET)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    public static Claims parseRefreshToken(String token) {
        return Jwts.parser()
                .verifyWith(REFRESH_SECRET)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
