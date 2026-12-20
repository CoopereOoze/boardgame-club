package com.example.boardgamesclient.util;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/**
 * Проверка введённых пользователем данных до отправки на сервер.
 */
public final class Validator {

    /** Списки жанров для выпадающих списков. */
    public static final String[] GENRES = {
            "Вечеринка", "Карточная", "Кооперативная", "Семейная", "Стратегия", "Экономическая"
    };

    private Validator() {
    }

    /** Проверка формата email: что-то@что-то.домен */
    public static boolean isEmail(String text) {
        return text != null && text.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    /** true, если строка пустая или состоит из пробелов. */
    public static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    /**
     * Разбирает время в формате ЧЧ:ММ.
     *
     * @param text строка, например "19:30"
     * @return время или null, если формат неверный
     */
    public static LocalTime parseTime(String text) {
        if (isBlank(text)) {
            return null;
        }
        try {
            return LocalTime.parse(text.trim().length() == 4 ? "0" + text.trim() : text.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Русское название роли. */
    public static String roleTitle(String role) {
        return switch (role) {
            case "ADMIN" -> "Администратор";
            case "MANAGER" -> "Сотрудник клуба";
            default -> "Посетитель";
        };
    }
}
