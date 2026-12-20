package com.example.boardgames.exception;

/**
 * Тело ответа об ошибке, которое получает клиент.
 *
 * @param status  HTTP-код ошибки
 * @param message понятное описание проблемы на русском языке
 */
public record AppError(int status, String message) {
}
