package com.example.boardgames.service;

import com.example.boardgames.dto.UserResponse;
import com.example.boardgames.exception.BadRequestException;
import com.example.boardgames.exception.NotFoundException;
import com.example.boardgames.model.Role;
import com.example.boardgames.model.User;
import com.example.boardgames.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Управление пользователями (доступно только администратору).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<UserResponse> findAll() {
        return userRepository.findAllByOrderByIdAsc().stream()
                .map(UserResponse::from)
                .toList();
    }

    /**
     * Меняет роль пользователя. Администратор не может понизить сам себя,
     * чтобы в системе не остаться без администратора.
     *
     * @param id           идентификатор пользователя
     * @param roleName     новая роль
     * @param currentEmail email администратора, выполняющего действие
     * @return пользователь с новой ролью
     */
    public UserResponse changeRole(Long id, String roleName, String currentEmail) {
        User user = getUser(id);
        Role role;
        try {
            role = Role.valueOf(roleName.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Неизвестная роль: " + roleName);
        }
        if (user.getEmail().equals(currentEmail) && role != Role.ADMIN) {
            throw new BadRequestException("Нельзя снять роль администратора с самого себя");
        }
        user.setRole(role);
        log.info("Пользователю {} назначена роль {}", user.getEmail(), role);
        return UserResponse.from(userRepository.save(user));
    }

    public void delete(Long id, String currentEmail) {
        User user = getUser(id);
        if (user.getEmail().equals(currentEmail)) {
            throw new BadRequestException("Нельзя удалить собственную учётную запись");
        }
        userRepository.delete(user);
        log.info("Удалён пользователь {}", user.getEmail());
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь с id " + id + " не найден"));
    }
}
