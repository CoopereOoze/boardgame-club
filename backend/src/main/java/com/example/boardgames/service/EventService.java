package com.example.boardgames.service;

import com.example.boardgames.dto.EventRequest;
import com.example.boardgames.dto.EventResponse;
import com.example.boardgames.exception.BadRequestException;
import com.example.boardgames.exception.NotFoundException;
import com.example.boardgames.model.Event;
import com.example.boardgames.model.Game;
import com.example.boardgames.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Бизнес-логика расписания игровых встреч и записи посетителей.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final GameService gameService;

    /**
     * Поиск встреч.
     *
     * @param search       часть названия встречи, игры или имени ведущего
     * @param onlyUpcoming только будущие встречи
     * @param userEmail    email текущего пользователя
     * @return список встреч по возрастанию даты
     */
    public List<EventResponse> search(String search, boolean onlyUpcoming, String userEmail) {
        String text = search == null ? "" : search.trim();
        return eventRepository.search(text, onlyUpcoming, LocalDateTime.now()).stream()
                .map(e -> EventResponse.from(e, userEmail))
                .toList();
    }

    public EventResponse create(EventRequest request, String userEmail) {
        Event event = new Event();
        fill(event, request);
        Event saved = eventRepository.save(event);
        log.info("Создана встреча '{}' (id={})", saved.getTitle(), saved.getId());
        return EventResponse.from(saved, userEmail);
    }

    public EventResponse update(Long id, EventRequest request, String userEmail) {
        Event event = getEvent(id);
        if (request.maxPlayers() < event.getParticipants().size()) {
            throw new BadRequestException("На встречу уже записано " + event.getParticipants().size()
                    + " чел. - нельзя сделать мест меньше");
        }
        fill(event, request);
        log.info("Изменена встреча '{}' (id={})", event.getTitle(), id);
        return EventResponse.from(eventRepository.save(event), userEmail);
    }

    public void delete(Long id) {
        Event event = getEvent(id);
        eventRepository.delete(event);
        log.info("Удалена встреча '{}' (id={})", event.getTitle(), id);
    }

    /**
     * Записывает посетителя на встречу.
     *
     * @param id        идентификатор встречи
     * @param userEmail email посетителя
     * @return обновлённая встреча
     */
    public EventResponse join(Long id, String userEmail) {
        Event event = getEvent(id);
        if (event.getEventDate().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Встреча уже прошла - записаться нельзя");
        }
        if (event.getParticipants().contains(userEmail)) {
            throw new BadRequestException("Вы уже записаны на эту встречу");
        }
        if (event.getParticipants().size() >= event.getMaxPlayers()) {
            throw new BadRequestException("Свободных мест нет. Выберите другую встречу");
        }
        event.getParticipants().add(userEmail);
        log.info("{} записался на встречу id={}", userEmail, id);
        return EventResponse.from(eventRepository.save(event), userEmail);
    }

    /**
     * Отменяет запись посетителя на встречу.
     */
    public EventResponse leave(Long id, String userEmail) {
        Event event = getEvent(id);
        if (!event.getParticipants().remove(userEmail)) {
            throw new BadRequestException("Вы не записаны на эту встречу");
        }
        log.info("{} отменил запись на встречу id={}", userEmail, id);
        return EventResponse.from(eventRepository.save(event), userEmail);
    }

    private Event getEvent(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Встреча с id " + id + " не найдена"));
    }

    private void fill(Event event, EventRequest r) {
        Game game = gameService.getGame(r.gameId());
        if (r.maxPlayers() > game.getMaxPlayers()) {
            throw new BadRequestException("В игру '" + game.getTitle() + "' можно играть максимум "
                    + game.getMaxPlayers() + " игрокам");
        }
        event.setTitle(r.title().trim());
        event.setGame(game);
        event.setEventDate(r.eventDate());
        event.setTableNo(r.tableNo());
        event.setHost(r.host().trim());
        event.setMaxPlayers(r.maxPlayers());
    }
}
