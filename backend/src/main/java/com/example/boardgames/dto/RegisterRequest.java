package com.example.boardgames.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Данные для регистрации нового посетителя.
 *
 * @param email    email (логин)
 * @param password пароль, не короче 6 символов
 * @param fullName имя и фамилия
 */
public record RegisterRequest(
        @NotBlank(message = "Введите email")
        @Email(message = "Некорректный email")
        String email,

        @NotBlank(message = "Введите пароль")
        @Size(min = 6, max = 50, message = "Пароль должен содержать от 6 до 50 символов")
        String password,

        @NotBlank(message = "Введите имя")
        @Size(max = 100, message = "Имя не длиннее 100 символов")
        String fullName) {
}
