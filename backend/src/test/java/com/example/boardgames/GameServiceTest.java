package com.example.boardgames;

import com.example.boardgames.dto.GameRequest;
import com.example.boardgames.dto.GameResponse;
import com.example.boardgames.exception.BadRequestException;
import com.example.boardgames.exception.NotFoundException;
import com.example.boardgames.model.Game;
import com.example.boardgames.repository.EventRepository;
import com.example.boardgames.repository.GameRepository;
import com.example.boardgames.service.GameService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Модульные тесты логики каталога игр. Репозитории заменены заглушками (Mockito),
 * поэтому база данных не нужна.
 */
@ExtendWith(MockitoExtension.class)
class GameServiceTest {

    @Mock
    private GameRepository gameRepository;
    @Mock
    private EventRepository eventRepository;
    @InjectMocks
    private GameService gameService;

    private GameRequest request(int min, int max) {
        return new GameRequest(" Каркассон ", "Стратегия", "Hobby World", min, max, 40, 7, 2, "описание");
    }

    @Test
    void createSavesGameWithTrimmedTitle() {
        when(gameRepository.save(any(Game.class))).thenAnswer(inv -> {
            Game g = inv.getArgument(0);
            g.setId(10L);
            return g;
        });

        GameResponse result = gameService.create(request(2, 5));

        assertEquals(10L, result.id());
        assertEquals("Каркассон", result.title());
        assertEquals(5, result.maxPlayers());
    }

    @Test
    void createRejectsMinPlayersGreaterThanMax() {
        BadRequestException e = assertThrows(BadRequestException.class, () -> gameService.create(request(6, 2)));
        assertTrue(e.getMessage().contains("Минимальное число игроков"));
        verify(gameRepository, never()).save(any());
    }

    @Test
    void searchReplacesNullParametersWithEmptyStrings() {
        when(gameRepository.search("", "", 0)).thenReturn(List.of());
        assertTrue(gameService.search(null, null, 0).isEmpty());
        verify(gameRepository).search("", "", 0);
    }

    @Test
    void findMissingGameThrowsNotFound() {
        when(gameRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> gameService.findById(99L));
    }

    @Test
    void deleteIsForbiddenWhenGameHasEvents() {
        Game game = new Game();
        game.setId(1L);
        game.setTitle("Каркассон");
        when(gameRepository.findById(1L)).thenReturn(Optional.of(game));
        when(eventRepository.existsByGameId(1L)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> gameService.delete(1L));
        verify(gameRepository, never()).delete(any());
    }

    @Test
    void deleteRemovesGameWithoutEvents() {
        Game game = new Game();
        game.setId(2L);
        when(gameRepository.findById(2L)).thenReturn(Optional.of(game));
        when(eventRepository.existsByGameId(2L)).thenReturn(false);

        gameService.delete(2L);

        verify(gameRepository).delete(game);
    }
}
