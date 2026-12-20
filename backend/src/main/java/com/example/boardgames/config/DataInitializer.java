package com.example.boardgames.config;

import com.example.boardgames.model.Role;
import com.example.boardgames.model.User;
import com.example.boardgames.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * При запуске сервера создаёт учётные записи по умолчанию, если их ещё нет.
 * Пароли сохраняются в виде BCrypt-хеша.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        createIfNotExists("admin@club.ru", "admin123", "Администратор клуба", Role.ADMIN);
        createIfNotExists("manager@club.ru", "manager123", "Игорь Петров", Role.MANAGER);
        createIfNotExists("user@club.ru", "user123", "Сергей Кузнецов", Role.USER);
        createIfNotExists("maria@club.ru", "maria123", "Мария Орлова", Role.USER);
    }

    private void createIfNotExists(String email, String password, String fullName, Role role) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFullName(fullName);
        user.setRole(role);
        userRepository.save(user);
        log.info("Создан пользователь {} с ролью {}", email, role);
    }
}
