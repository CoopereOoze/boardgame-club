package com.example.boardgamesclient.model;

/**
 * Ответ сервера на вход/регистрацию.
 */
public record AuthResponse(String token, String email, String fullName, String role) {
}
