package com.example.boardgames.service;

import com.example.boardgames.dto.StatisticsResponse;
import com.example.boardgames.model.Event;
import com.example.boardgames.model.Game;
import com.example.boardgames.repository.EventRepository;
import com.example.boardgames.repository.GameRepository;
import com.example.boardgames.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Расчёт статистических показателей клуба.
 */
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final UserRepository userRepository;
    private final GameRepository gameRepository;
    private final EventRepository eventRepository;

    public StatisticsResponse getStatistics() {
        List<Game> games = gameRepository.findAll();
        List<Event> events = eventRepository.findAll();

        // Всего экземпляров игр в клубе
        long copies = 0;
        for (Game g : games) {
            copies += g.getCopies();
        }

        // Средняя заполненность встреч и самая популярная игра
        long participants = 0;
        double fillSum = 0;
        Map<String, Integer> playersByGame = new HashMap<>();
        for (Event e : events) {
            int count = e.getParticipants().size();
            participants += count;
            fillSum += 100.0 * count / e.getMaxPlayers();
            playersByGame.merge(e.getGame().getTitle(), count, Integer::sum);
        }
        double avgParticipants = events.isEmpty() ? 0 : (double) participants / events.size();
        double avgFill = events.isEmpty() ? 0 : fillSum / events.size();

        String popular = "нет данных";
        int max = 0;
        for (Map.Entry<String, Integer> entry : playersByGame.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                popular = entry.getKey();
            }
        }

        // Количество игр по жанрам - для гистограммы
        Map<String, Long> byGenre = new LinkedHashMap<>();
        for (Object[] row : gameRepository.countByGenre()) {
            byGenre.put((String) row[0], (Long) row[1]);
        }

        Double avgPlayTime = gameRepository.averagePlayTime();

        return new StatisticsResponse(
                userRepository.count(),
                games.size(),
                copies,
                events.size(),
                eventRepository.countByEventDateAfter(LocalDateTime.now()),
                round(avgPlayTime == null ? 0 : avgPlayTime),
                round(avgParticipants),
                round(avgFill),
                popular,
                byGenre);
    }

    /** Округление до одного знака после запятой. */
    private double round(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
