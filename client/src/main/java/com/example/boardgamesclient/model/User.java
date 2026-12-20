package com.example.boardgamesclient.model;

/**
 * Пользователь системы (для окна администратора).
 */
public record User(Long id, String email, String fullName, String role) {
}
