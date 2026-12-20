package com.example.boardgames.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Создание и проверка JWT-токенов.
 * В токен записывается только email пользователя и срок действия;
 * роль каждый раз берётся из базы данных.
 */
@Service
public class JwtService {

    private final SecretKey key;
    private final long lifetimeMillis;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.lifetime-minutes}") long lifetimeMinutes) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.lifetimeMillis = lifetimeMinutes * 60 * 1000;
    }

    /**
     * Создаёт подписанный токен для пользователя.
     *
     * @param email email пользователя
     * @return строка токена
     */
    public String generateToken(String email) {
        Date now = new Date();
        return Jwts.builder()
                .subject(email)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + lifetimeMillis))
                .signWith(key)
                .compact();
    }

    /**
     * Проверяет подпись и срок действия токена и достаёт из него email.
     *
     * @param token строка токена
     * @return email пользователя
     * @throws io.jsonwebtoken.JwtException если токен подделан или истёк
     */
    public String extractEmail(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
}
