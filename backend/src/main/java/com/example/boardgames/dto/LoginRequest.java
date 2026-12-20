package com.example.boardgames.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Данные для входа в систему.
 *
 * @param email    email пользователя
 * @param password пароль
 */
public record LoginRequest(
        @NotBlank(message = "Введите email")
        @Email(message = "Некорректный email")
        String email,

        @NotBlank(message = "Введите пароль")
        String password) {
}
