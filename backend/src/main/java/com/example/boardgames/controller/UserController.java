package com.example.boardgames.controller;

import com.example.boardgames.dto.RoleRequest;
import com.example.boardgames.dto.UserResponse;
import com.example.boardgames.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * Управление пользователями и их ролями. Только для администратора.
 */
@Tag(name = "5. Пользователи (ADMIN)")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Список пользователей")
    @GetMapping
    public List<UserResponse> findAll() {
        return userService.findAll();
    }

    @Operation(summary = "Изменить роль пользователя")
    @PutMapping("/{id}/role")
    public UserResponse changeRole(@PathVariable Long id, @RequestBody @Valid RoleRequest request,
                                   Principal principal) {
        return userService.changeRole(id, request.role(), principal.getName());
    }

    @Operation(summary = "Удалить пользователя")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, Principal principal) {
        userService.delete(id, principal.getName());
    }
}
