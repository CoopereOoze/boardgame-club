package com.example.boardgamesclient.model;

import java.time.LocalDateTime;

/**
 * Игровая встреча.
 *
 * @param participantsCount сколько человек уже записалось
 * @param joined            записан ли текущий пользователь
 */
public record Event(Long id, String title, Long gameId, String gameTitle,
                    LocalDateTime eventDate, int tableNo, String host,
                    int maxPlayers, int participantsCount, boolean joined) {

    /** Строка "3 / 8" для колонки "Мест занято". */
    public String seats() {
        return participantsCount + " / " + maxPlayers;
    }
}
