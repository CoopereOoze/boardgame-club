package com.example.boardgames.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Запрос администратора на смену роли пользователя.
 *
 * @param role новая роль: USER, MANAGER или ADMIN
 */
public record RoleRequest(@NotBlank(message = "Укажите роль") String role) {
}
