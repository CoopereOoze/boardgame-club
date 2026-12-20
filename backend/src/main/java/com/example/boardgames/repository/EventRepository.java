package com.example.boardgames.repository;

import com.example.boardgames.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Доступ к таблице events.
 */
public interface EventRepository extends JpaRepository<Event, Long> {

    /**
     * Поиск встреч по названию, игре или ведущему.
     *
     * @param search       строка поиска (пустая - все встречи)
     * @param onlyUpcoming true - только встречи, которые ещё не начались
     * @param now          текущий момент времени
     * @return встречи, отсортированные по дате
     */
    @Query("SELECT e FROM Event e WHERE "
            + "(:search = '' OR LOWER(e.title) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "               OR LOWER(e.game.title) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "               OR LOWER(e.host) LIKE LOWER(CONCAT('%', :search, '%'))) "
            + "AND (:onlyUpcoming = false OR e.eventDate >= :now) "
            + "ORDER BY e.eventDate")
    List<Event> search(@Param("search") String search,
                       @Param("onlyUpcoming") boolean onlyUpcoming,
                       @Param("now") LocalDateTime now);

    boolean existsByGameId(Long gameId);

    long countByEventDateAfter(LocalDateTime date);
}
