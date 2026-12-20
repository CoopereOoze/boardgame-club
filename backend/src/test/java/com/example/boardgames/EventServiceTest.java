package com.example.boardgames;

import com.example.boardgames.dto.EventResponse;
import com.example.boardgames.exception.BadRequestException;
import com.example.boardgames.model.Event;
import com.example.boardgames.model.Game;
import com.example.boardgames.repository.EventRepository;
import com.example.boardgames.service.EventService;
import com.example.boardgames.service.GameService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Модульные тесты записи посетителей на игровые встречи.
 */
@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;
    @Mock
    private GameService gameService;
    @InjectMocks
    private EventService eventService;

    private Event event;

    @BeforeEach
    void setUp() {
        Game game = new Game();
        game.setId(1L);
        game.setTitle("Диксит");
        game.setMaxPlayers(8);

        event = new Event();
        event.setId(5L);
        event.setTitle("Вечер Диксита");
        event.setGame(game);
        event.setEventDate(LocalDateTime.now().plusDays(3));
        event.setMaxPlayers(2);
        when(eventRepository.findById(5L)).thenReturn(Optional.of(event));
    }

    @Test
    void userCanJoinEventWithFreeSeats() {
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));

        EventResponse result = eventService.join(5L, "user@club.ru");

        assertTrue(result.joined());
        assertEquals(1, result.participantsCount());
    }

    @Test
    void userCannotJoinTwice() {
        event.getParticipants().add("user@club.ru");
        BadRequestException e = assertThrows(BadRequestException.class,
                () -> eventService.join(5L, "user@club.ru"));
        assertEquals("Вы уже записаны на эту встречу", e.getMessage());
    }

    @Test
    void userCannotJoinFullEvent() {
        event.getParticipants().add("a@club.ru");
        event.getParticipants().add("b@club.ru");
        assertThrows(BadRequestException.class, () -> eventService.join(5L, "user@club.ru"));
    }

    @Test
    void userCannotJoinPastEvent() {
        event.setEventDate(LocalDateTime.now().minusDays(1));
        assertThrows(BadRequestException.class, () -> eventService.join(5L, "user@club.ru"));
    }

    @Test
    void leaveWithoutRegistrationIsRejected() {
        assertThrows(BadRequestException.class, () -> eventService.leave(5L, "user@club.ru"));
    }

    @Test
    void leaveRemovesParticipant() {
        event.getParticipants().add("user@club.ru");
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));

        EventResponse result = eventService.leave(5L, "user@club.ru");

        assertFalse(result.joined());
        assertEquals(0, result.participantsCount());
    }
}
