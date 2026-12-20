package com.example.boardgames.controller;

import com.example.boardgames.dto.AuthResponse;
import com.example.boardgames.dto.LoginRequest;
import com.example.boardgames.dto.RegisterRequest;
import com.example.boardgames.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Вход и регистрация. Доступны без токена.
 */
@Tag(name = "1. Авторизация")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Вход по email и паролю, возвращает JWT-токен")
    @PostMapping("/login")
    public AuthResponse login(@RequestBody @Valid LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "Регистрация нового посетителя (роль USER)")
    @PostMapping("/register")
    public AuthResponse register(@RequestBody @Valid RegisterRequest request) {
        return authService.register(request);
    }
}
