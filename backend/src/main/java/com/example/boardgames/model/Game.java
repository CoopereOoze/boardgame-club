package com.example.boardgames.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Настольная игра из каталога клуба (таблица games).
 * Является "родительской" сущностью для игровых встреч {@link Event}.
 */
@Entity
@Table(name = "games")
@Getter
@Setter
@NoArgsConstructor
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Название игры. */
    private String title;

    /** Жанр (стратегия, вечеринка, кооперативная ...). */
    private String genre;

    /** Издатель. */
    private String publisher;

    /** Минимальное число игроков. */
    @Column(name = "min_players")
    private int minPlayers;

    /** Максимальное число игроков. */
    @Column(name = "max_players")
    private int maxPlayers;

    /** Длительность партии в минутах. */
    @Column(name = "play_time")
    private int playTime;

    /** Минимальный возраст игрока. */
    @Column(name = "min_age")
    private int minAge;

    /** Количество экземпляров игры в клубе. */
    private int copies;

    /** Краткое описание. */
    private String description;
}
