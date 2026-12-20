package com.example.boardgames.dto;

import com.example.boardgames.model.Game;

/**
 * Игра в том виде, в котором её получает клиент.
 */
public record GameResponse(Long id, String title, String genre, String publisher,
                           int minPlayers, int maxPlayers, int playTime, int minAge,
                           int copies, String description) {

    /**
     * Преобразует сущность БД в ответ для клиента.
     *
     * @param g игра из базы данных
     * @return объект для отправки клиенту
     */
    public static GameResponse from(Game g) {
        return new GameResponse(g.getId(), g.getTitle(), g.getGenre(), g.getPublisher(),
                g.getMinPlayers(), g.getMaxPlayers(), g.getPlayTime(), g.getMinAge(),
                g.getCopies(), g.getDescription());
    }
}
