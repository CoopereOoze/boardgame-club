package com.example.boardgames.service;

import com.example.boardgames.dto.AuthResponse;
import com.example.boardgames.dto.LoginRequest;
import com.example.boardgames.dto.RegisterRequest;
import com.example.boardgames.exception.BadRequestException;
import com.example.boardgames.model.Role;
import com.example.boardgames.model.User;
import com.example.boardgames.repository.UserRepository;
import com.example.boardgames.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Вход в систему и регистрация новых посетителей.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /**
     * Проверяет email и пароль и выдаёт JWT-токен.
     *
     * @param request email и пароль
     * @return токен и данные пользователя
     * @throws org.springframework.security.authentication.BadCredentialsException при неверном пароле
     */
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        // Spring Security сам сравнит пароль с BCrypt-хешем из БД
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        User user = userRepository.findByEmail(email).orElseThrow();
        log.info("Пользователь {} вошёл в систему", email);
        return new AuthResponse(jwtService.generateToken(email), user.getEmail(),
                user.getFullName(), user.getRole().name());
    }

    /**
     * Регистрирует нового посетителя с ролью USER и сразу выполняет вход.
     *
     * @param request email, пароль и имя
     * @return токен и данные пользователя
     * @throws BadRequestException если email уже занят
     */
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Пользователь с email " + email + " уже зарегистрирован");
        }
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setRole(Role.USER);
        userRepository.save(user);
        log.info("Зарегистрирован новый пользователь {}", email);
        return new AuthResponse(jwtService.generateToken(email), user.getEmail(),
                user.getFullName(), user.getRole().name());
    }
}
