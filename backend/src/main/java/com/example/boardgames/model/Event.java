package com.example.boardgames.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Игровая встреча (таблица events) - "дочерняя" сущность:
 * каждая встреча проводится по одной игре {@link Game}.
 */
@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Название встречи, например "Турнир по Каркассону". */
    private String title;

    /** Игра, в которую играют на встрече (связь многие-к-одному). */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    /** Дата и время начала. */
    @Column(name = "event_date")
    private LocalDateTime eventDate;

    /** Номер стола в клубе. */
    @Column(name = "table_no")
    private int tableNo;

    /** Ведущий встречи. */
    private String host;

    /** Максимальное число участников. */
    @Column(name = "max_players")
    private int maxPlayers;

    /** Email посетителей, записавшихся на встречу. */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "event_participants", joinColumns = @JoinColumn(name = "event_id"))
    @Column(name = "user_email")
    private Set<String> participants = new HashSet<>();
}
