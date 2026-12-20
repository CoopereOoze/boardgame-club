package com.example.boardgames.dto;

/**
 * Ответ на успешный вход: JWT-токен и сведения о пользователе.
 *
 * @param token    JWT-токен, передаётся в заголовке Authorization: Bearer ...
 * @param email    email пользователя
 * @param fullName имя пользователя
 * @param role     роль (USER, MANAGER, ADMIN)
 */
public record AuthResponse(String token, String email, String fullName, String role) {
}
