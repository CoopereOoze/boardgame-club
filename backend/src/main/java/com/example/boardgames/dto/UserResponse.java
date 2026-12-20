package com.example.boardgames.dto;

import com.example.boardgames.model.User;

/**
 * Пользователь для списка в окне администратора (без пароля!).
 */
public record UserResponse(Long id, String email, String fullName, String role) {

    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getEmail(), u.getFullName(), u.getRole().name());
    }
}
