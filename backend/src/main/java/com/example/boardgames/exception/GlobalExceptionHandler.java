package com.example.boardgames.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

/**
 * Единый обработчик ошибок. Любое исключение превращается в понятный
 * JSON-ответ {@link AppError}, поэтому сервер никогда не "падает",
 * а клиент может показать пользователю текст ошибки.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Запись не найдена - 404. */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<AppError> handleNotFound(NotFoundException e) {
        log.warn("Не найдено: {}", e.getMessage());
        return build(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /** Бизнес-ошибка (противоречивые данные) - 400. */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<AppError> handleBadRequest(BadRequestException e) {
        log.warn("Некорректный запрос: {}", e.getMessage());
        return build(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /** Не прошла проверка полей (@NotBlank, @Min ...) - 400, все сообщения через перевод строки. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<AppError> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .distinct()
                .collect(Collectors.joining("\n"));
        log.warn("Ошибка проверки данных: {}", message);
        return build(HttpStatus.BAD_REQUEST, message);
    }

    /** Тело запроса не читается (например, текст вместо числа) - 400. */
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<AppError> handleUnreadable(Exception e) {
        log.warn("Неверный формат данных: {}", e.getMessage());
        return build(HttpStatus.BAD_REQUEST, "Неверный формат данных");
    }

    /** Неверный логин или пароль - 401. */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<AppError> handleBadCredentials(BadCredentialsException e) {
        log.warn("Неудачная попытка входа");
        return build(HttpStatus.UNAUTHORIZED, "Неверный email или пароль");
    }

    /** Не хватает прав для действия - 403. */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<AppError> handleAccessDenied(AccessDeniedException e) {
        log.warn("Отказано в доступе: {}", e.getMessage());
        return build(HttpStatus.FORBIDDEN, "Недостаточно прав для выполнения действия");
    }

    /** Несуществующий адрес - 404. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<AppError> handleNoResource(NoResourceFoundException e) {
        return build(HttpStatus.NOT_FOUND, "Страница не найдена");
    }

    /** Любая другая непредвиденная ошибка - 500. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<AppError> handleOther(Exception e) {
        log.error("Непредвиденная ошибка", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера. Попробуйте позже");
    }

    private ResponseEntity<AppError> build(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new AppError(status.value(), message));
    }
}
