package com.example.boardgames.exception;

/**
 * Действие невозможно из-за некорректных или противоречивых данных (HTTP 400).
 * Например: email уже занят, на встрече нет свободных мест.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
