package com.example.boardgames.service;

import com.example.boardgames.dto.GameRequest;
import com.example.boardgames.dto.GameResponse;
import com.example.boardgames.exception.BadRequestException;
import com.example.boardgames.exception.NotFoundException;
import com.example.boardgames.model.Game;
import com.example.boardgames.repository.EventRepository;
import com.example.boardgames.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Бизнес-логика каталога настольных игр.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GameService {

    private final GameRepository gameRepository;
    private final EventRepository eventRepository;

    /**
     * Поиск игр. Любой параметр может быть пустым.
     *
     * @param search  часть названия или издателя
     * @param genre   жанр
     * @param players сколько человек хотят играть (0 - не важно)
     * @return список найденных игр
     */
    public List<GameResponse> search(String search, String genre, int players) {
        return gameRepository.search(clean(search), clean(genre), players).stream()
                .map(GameResponse::from)
                .toList();
    }

    public GameResponse findById(Long id) {
        return GameResponse.from(getGame(id));
    }

    public GameResponse create(GameRequest request) {
        Game game = new Game();
        fill(game, request);
        Game saved = gameRepository.save(game);
        log.info("Добавлена игра '{}' (id={})", saved.getTitle(), saved.getId());
        return GameResponse.from(saved);
    }

    public GameResponse update(Long id, GameRequest request) {
        Game game = getGame(id);
        fill(game, request);
        log.info("Изменена игра '{}' (id={})", game.getTitle(), id);
        return GameResponse.from(gameRepository.save(game));
    }

    /**
     * Удаляет игру. Игру, по которой назначены встречи, удалить нельзя.
     *
     * @param id идентификатор игры
     */
    public void delete(Long id) {
        Game game = getGame(id);
        if (eventRepository.existsByGameId(id)) {
            throw new BadRequestException("Нельзя удалить игру '" + game.getTitle()
                    + "': по ней назначены встречи. Сначала удалите эти встречи");
        }
        gameRepository.delete(game);
        log.info("Удалена игра '{}' (id={})", game.getTitle(), id);
    }

    /** Ищет игру или выбрасывает NotFoundException (используется и в EventService). */
    Game getGame(Long id) {
        return gameRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Игра с id " + id + " не найдена"));
    }

    /** Копирует поля из запроса в сущность и проверяет их согласованность. */
    private void fill(Game game, GameRequest r) {
        if (r.minPlayers() > r.maxPlayers()) {
            throw new BadRequestException("Минимальное число игроков не может быть больше максимального");
        }
        game.setTitle(r.title().trim());
        game.setGenre(r.genre().trim());
        game.setPublisher(r.publisher() == null ? null : r.publisher().trim());
        game.setMinPlayers(r.minPlayers());
        game.setMaxPlayers(r.maxPlayers());
        game.setPlayTime(r.playTime());
        game.setMinAge(r.minAge());
        game.setCopies(r.copies());
        game.setDescription(r.description());
    }

    private String clean(String s) {
        return s == null ? "" : s.trim();
    }
}
