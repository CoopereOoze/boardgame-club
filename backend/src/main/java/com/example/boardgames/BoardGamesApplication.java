package com.example.boardgames;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа серверной части информационно-справочной системы
 * клуба настольных игр.
 */
@SpringBootApplication
public class BoardGamesApplication {

    /**
     * Запускает Spring Boot приложение (встроенный сервер Tomcat на порту 8080).
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(BoardGamesApplication.class, args);
    }
}
