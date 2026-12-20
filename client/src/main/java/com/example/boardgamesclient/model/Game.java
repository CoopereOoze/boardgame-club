package com.example.boardgamesclient.model;

/**
 * Настольная игра (такая же структура, как в ответе сервера).
 * Этот же объект отправляется на сервер при добавлении и изменении игры.
 */
public record Game(Long id, String title, String genre, String publisher,
                   int minPlayers, int maxPlayers, int playTime, int minAge,
                   int copies, String description) {

    /** Строка "2-5" для колонки "Игроков". */
    public String players() {
        return minPlayers == maxPlayers ? String.valueOf(minPlayers) : minPlayers + "-" + maxPlayers;
    }

    /** Так игра выглядит в выпадающем списке. */
    @Override
    public String toString() {
        return title;
    }
}
