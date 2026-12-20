package com.example.boardgames.controller;

import com.example.boardgames.dto.GameRequest;
import com.example.boardgames.dto.GameResponse;
import com.example.boardgames.service.GameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API каталога игр.
 * Просматривать могут все вошедшие пользователи, изменять - сотрудник и администратор.
 */
@Tag(name = "2. Каталог игр")
@RestController
@RequestMapping("/api/v1/games")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    @Operation(summary = "Список игр с поиском по названию/издателю, жанру и числу игроков")
    @GetMapping
    public List<GameResponse> search(@RequestParam(defaultValue = "") String search,
                                     @RequestParam(defaultValue = "") String genre,
                                     @RequestParam(defaultValue = "0") int players) {
        return gameService.search(search, genre, players);
    }

    @Operation(summary = "Одна игра по id")
    @GetMapping("/{id}")
    public GameResponse findById(@PathVariable Long id) {
        return gameService.findById(id);
    }

    @Operation(summary = "Добавить игру (MANAGER, ADMIN)")
    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public GameResponse create(@RequestBody @Valid GameRequest request) {
        return gameService.create(request);
    }

    @Operation(summary = "Изменить игру (MANAGER, ADMIN)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public GameResponse update(@PathVariable Long id, @RequestBody @Valid GameRequest request) {
        return gameService.update(id, request);
    }

    @Operation(summary = "Удалить игру (MANAGER, ADMIN)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public void delete(@PathVariable Long id) {
        gameService.delete(id);
    }
}
