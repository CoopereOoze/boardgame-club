package com.example.boardgamesclient.model;

import java.util.Map;

/**
 * Статистика клуба, рассчитанная сервером.
 */
public record Statistics(long usersCount, long gamesCount, long copiesCount,
                         long eventsCount, long upcomingEventsCount,
                         double averagePlayTime, double averageParticipants,
                         double averageFillPercent, String mostPopularGame,
                         Map<String, Long> gamesByGenre) {
}
