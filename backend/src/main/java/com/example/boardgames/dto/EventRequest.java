package com.example.boardgames.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/**
 * Данные игровой встречи для создания и изменения.
 */
public record EventRequest(
        @NotBlank(message = "Введите название встречи")
        @Size(max = 100, message = "Название не длиннее 100 символов")
        String title,

        @NotNull(message = "Выберите игру")
        Long gameId,

        @NotNull(message = "Укажите дату и время")
        LocalDateTime eventDate,

        @Min(value = 1, message = "Номер стола - от 1")
        @Max(value = 50, message = "Номер стола - не больше 50")
        int tableNo,

        @NotBlank(message = "Укажите ведущего")
        @Size(max = 100, message = "Имя ведущего не длиннее 100 символов")
        String host,

        @Min(value = 1, message = "Мест должно быть хотя бы 1")
        @Max(value = 20, message = "Мест - не больше 20")
        int maxPlayers) {
}
