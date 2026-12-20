package com.example.boardgames.repository;

import com.example.boardgames.model.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Доступ к таблице games.
 */
public interface GameRepository extends JpaRepository<Game, Long> {

    /**
     * Поиск игр по сложному критерию. Пустой параметр означает "не учитывать".
     * Параметры передаются через :имя, поэтому SQL-инъекция невозможна.
     *
     * @param search  часть названия или издателя
     * @param genre   жанр
     * @param players число игроков, которое должна поддерживать игра (0 - любое)
     * @return найденные игры, отсортированные по названию
     */
    @Query("SELECT g FROM Game g WHERE "
            + "(:search = '' OR LOWER(g.title) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "               OR LOWER(g.publisher) LIKE LOWER(CONCAT('%', :search, '%'))) "
            + "AND (:genre = '' OR g.genre = :genre) "
            + "AND (:players = 0 OR (g.minPlayers <= :players AND g.maxPlayers >= :players)) "
            + "ORDER BY g.title")
    List<Game> search(@Param("search") String search,
                      @Param("genre") String genre,
                      @Param("players") int players);

    /** Количество игр каждого жанра: [жанр, количество]. Нужно для диаграммы. */
    @Query("SELECT g.genre, COUNT(g) FROM Game g GROUP BY g.genre ORDER BY g.genre")
    List<Object[]> countByGenre();

    /** Средняя длительность партии в минутах. */
    @Query("SELECT AVG(g.playTime) FROM Game g")
    Double averagePlayTime();
}
