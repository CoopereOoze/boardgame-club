# Информационно-справочная система клуба настольных игр

Курсовая работа по дисциплине «Современные технологии программирования».
Автор: Березин М. Г., группа ТРПО24-4.

## Состав проекта

| Папка | Что внутри |
|-------|-----------|
| `backend/` | Сервер: Java 21, Spring Boot 4, Spring Security + JWT, Spring Data JPA (Hibernate), PostgreSQL, Flyway, Swagger, Logback |
| `client/`  | Клиент с графическим интерфейсом на JavaFX |
| `docker-compose.yml` | Запуск сервера и БД в Docker |

## Запуск без Docker

1. Создать базу данных `boardgames_db` в PostgreSQL (пользователь `postgres`, пароль `postgres`).
   Таблицы и начальные данные создадутся автоматически миграциями Flyway.
2. Сервер: `cd backend` → `mvn spring-boot:run` (или в IDEA запустить `BoardGamesApplication`).
3. Клиент: `cd client` → `mvn javafx:run` (или в IDEA запустить `Launcher`).

## Запуск в Docker

```
docker compose up -d --build
```
Затем запустить клиент, как в п. 3.

## Полезные адреса

* Swagger UI: http://localhost:8080/swagger-ui.html
* Логи сервера: `backend/logs/boardgames.log`

## Учётные записи

| Роль | Email | Пароль |
|------|-------|--------|
| Администратор | admin@club.ru | admin123 |
| Сотрудник клуба | manager@club.ru | manager123 |
| Посетитель | user@club.ru | user123 |
| Посетитель | maria@club.ru | maria123 |

## Тесты

`mvn test` в папке `backend` (27 тестов, отчёт о покрытии `target/site/jacoco/index.html`)
и в папке `client` (10 тестов).
