package com.example.identityservice.security;

import com.example.identityservice.entity.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtil {
    private final SecretKey key;
    private final long expiration;

    public JwtUtil(@Value("${jwt-secret}") String secret,
                   @Value("${jwt-expiration}") long expiration) {
        if (secret.isBlank()) {
            key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        } else {
            byte[] bytes = Base64.getDecoder().decode(secret);
            if (bytes.length != 32) {
                throw new IllegalArgumentException("JWT_SECRET must contain 32 bytes encoded in Base64");
            }
            key = Keys.hmacShaKeyFor(bytes);
        }
        this.expiration = expiration;
    }

    public String generateToken(User user) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setHeaderParam("typ", "JWT")
                .setSubject(user.getUsername())
                .claim("role", user.getRole())
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + expiration))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
}
