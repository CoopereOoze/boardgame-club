package com.example.boardgames;

import com.example.boardgames.dto.UserResponse;
import com.example.boardgames.exception.BadRequestException;
import com.example.boardgames.model.Role;
import com.example.boardgames.model.User;
import com.example.boardgames.repository.UserRepository;
import com.example.boardgames.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Модульные тесты управления пользователями.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(3L);
        user.setEmail("user@club.ru");
        user.setFullName("Сергей");
        user.setRole(Role.USER);
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
    }

    @Test
    void adminChangesRoleOfAnotherUser() {
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        UserResponse result = userService.changeRole(3L, "manager", "admin@club.ru");
        assertEquals("MANAGER", result.role());
    }

    @Test
    void unknownRoleIsRejected() {
        assertThrows(BadRequestException.class, () -> userService.changeRole(3L, "BOSS", "admin@club.ru"));
    }

    @Test
    void adminCannotDemoteHimself() {
        user.setEmail("admin@club.ru");
        user.setRole(Role.ADMIN);
        assertThrows(BadRequestException.class, () -> userService.changeRole(3L, "USER", "admin@club.ru"));
    }

    @Test
    void adminCannotDeleteHimself() {
        user.setEmail("admin@club.ru");
        assertThrows(BadRequestException.class, () -> userService.delete(3L, "admin@club.ru"));
        verify(userRepository, never()).delete(any());
    }
}
