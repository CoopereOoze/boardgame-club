package com.example.boardgames.exception;

/**
 * Запись не найдена в базе данных (HTTP 404).
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
