package com.example.boardgames.controller;

import com.example.boardgames.dto.StatisticsResponse;
import com.example.boardgames.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Статистика клуба (доступна всем вошедшим пользователям).
 */
@Tag(name = "4. Статистика")
@RestController
@RequestMapping("/api/v1/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @Operation(summary = "Сводные показатели клуба")
    @GetMapping
    public StatisticsResponse get() {
        return statisticsService.getStatistics();
    }
}
