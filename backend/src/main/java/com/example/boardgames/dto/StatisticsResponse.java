package com.example.boardgames.dto;

import java.util.Map;

/**
 * Статистика клуба для вкладки "Статистика".
 *
 * @param usersCount            всего пользователей
 * @param gamesCount            всего игр в каталоге
 * @param copiesCount           всего экземпляров игр
 * @param eventsCount           всего встреч
 * @param upcomingEventsCount   предстоящих встреч
 * @param averagePlayTime       средняя длительность партии, мин
 * @param averageParticipants   среднее число участников на встрече
 * @param averageFillPercent    средняя заполненность встреч, %
 * @param mostPopularGame       игра, на встречи по которой записалось больше всего людей
 * @param gamesByGenre          количество игр по жанрам (для гистограммы)
 */
public record StatisticsResponse(long usersCount, long gamesCount, long copiesCount,
                                 long eventsCount, long upcomingEventsCount,
                                 double averagePlayTime, double averageParticipants,
                                 double averageFillPercent, String mostPopularGame,
                                 Map<String, Long> gamesByGenre) {
}
