package com.example.boardgames.controller;

import com.example.boardgames.dto.EventRequest;
import com.example.boardgames.dto.EventResponse;
import com.example.boardgames.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * REST API расписания игровых встреч.
 * Principal - текущий пользователь, его email берётся из JWT-токена.
 */
@Tag(name = "3. Игровые встречи")
@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @Operation(summary = "Расписание встреч с поиском")
    @GetMapping
    public List<EventResponse> search(@RequestParam(defaultValue = "") String search,
                                      @RequestParam(defaultValue = "false") boolean onlyUpcoming,
                                      Principal principal) {
        return eventService.search(search, onlyUpcoming, principal.getName());
    }

    @Operation(summary = "Создать встречу (MANAGER, ADMIN)")
    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public EventResponse create(@RequestBody @Valid EventRequest request, Principal principal) {
        return eventService.create(request, principal.getName());
    }

    @Operation(summary = "Изменить встречу (MANAGER, ADMIN)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public EventResponse update(@PathVariable Long id, @RequestBody @Valid EventRequest request,
                                Principal principal) {
        return eventService.update(id, request, principal.getName());
    }

    @Operation(summary = "Удалить встречу (MANAGER, ADMIN)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public void delete(@PathVariable Long id) {
        eventService.delete(id);
    }

    @Operation(summary = "Записаться на встречу")
    @PostMapping("/{id}/join")
    public EventResponse join(@PathVariable Long id, Principal principal) {
        return eventService.join(id, principal.getName());
    }

    @Operation(summary = "Отменить запись на встречу")
    @DeleteMapping("/{id}/join")
    public EventResponse leave(@PathVariable Long id, Principal principal) {
        return eventService.leave(id, principal.getName());
    }
}
