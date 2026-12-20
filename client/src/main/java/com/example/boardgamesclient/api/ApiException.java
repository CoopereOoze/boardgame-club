package com.example.boardgamesclient.api;

/**
 * Ошибка при обращении к серверу. Сообщение уже переведено
 * в понятный пользователю вид и показывается в окне ошибки.
 */
public class ApiException extends Exception {

    /** HTTP-код ответа (0 - сервер недоступен). */
    private final int status;

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
