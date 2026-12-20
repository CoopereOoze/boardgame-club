package com.example.boardgames.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Данные игры, которые клиент присылает при создании и изменении.
 */
public record GameRequest(
        @NotBlank(message = "Введите название игры")
        @Size(max = 100, message = "Название не длиннее 100 символов")
        String title,

        @NotBlank(message = "Выберите жанр")
        String genre,

        @Size(max = 100, message = "Издатель не длиннее 100 символов")
        String publisher,

        @Min(value = 1, message = "Минимум игроков - от 1")
        @Max(value = 20, message = "Минимум игроков - не больше 20")
        int minPlayers,

        @Min(value = 1, message = "Максимум игроков - от 1")
        @Max(value = 20, message = "Максимум игроков - не больше 20")
        int maxPlayers,

        @Min(value = 5, message = "Длительность партии - от 5 минут")
        @Max(value = 600, message = "Длительность партии - не больше 600 минут")
        int playTime,

        @Min(value = 0, message = "Возраст не может быть отрицательным")
        @Max(value = 21, message = "Возраст - не больше 21")
        int minAge,

        @Min(value = 0, message = "Количество экземпляров не может быть отрицательным")
        @Max(value = 100, message = "Количество экземпляров - не больше 100")
        int copies,

        @Size(max = 1000, message = "Описание не длиннее 1000 символов")
        String description) {
}
