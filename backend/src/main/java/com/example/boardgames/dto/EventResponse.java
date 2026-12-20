package com.example.boardgames.dto;

import com.example.boardgames.model.Event;

import java.time.LocalDateTime;

/**
 * Игровая встреча для отображения в клиенте.
 *
 * @param joined true, если текущий пользователь записан на встречу
 */
public record EventResponse(Long id, String title, Long gameId, String gameTitle,
                            LocalDateTime eventDate, int tableNo, String host,
                            int maxPlayers, int participantsCount, boolean joined) {

    /**
     * Преобразует сущность БД в ответ для клиента.
     *
     * @param e         встреча из базы данных
     * @param userEmail email текущего пользователя (чтобы узнать, записан ли он)
     * @return объект для отправки клиенту
     */
    public static EventResponse from(Event e, String userEmail) {
        return new EventResponse(e.getId(), e.getTitle(), e.getGame().getId(), e.getGame().getTitle(),
                e.getEventDate(), e.getTableNo(), e.getHost(), e.getMaxPlayers(),
                e.getParticipants().size(), e.getParticipants().contains(userEmail));
    }
}
