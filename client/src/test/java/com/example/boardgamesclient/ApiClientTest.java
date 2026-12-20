package com.example.boardgamesclient;

import com.example.boardgamesclient.api.ApiClient;
import com.example.boardgamesclient.api.ApiException;
import com.example.boardgamesclient.model.Game;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты ApiClient. Вместо настоящего сервера запускается маленький
 * тестовый HTTP-сервер из JDK, который возвращает заранее заданные ответы.
 */
class ApiClientTest {

    private HttpServer server;
    /** Заголовок Authorization последнего запроса - проверяем, что токен отправляется. */
    private String lastAuthorization;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/api/v1/auth/login", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            if (body.contains("admin123")) {
                reply(exchange, 200, "{\"token\":\"abc\",\"email\":\"admin@club.ru\","
                        + "\"fullName\":\"Админ\",\"role\":\"ADMIN\"}");
            } else {
                reply(exchange, 401, "{\"status\":401,\"message\":\"Неверный email или пароль\"}");
            }
        });
        server.createContext("/api/v1/games", exchange -> {
            lastAuthorization = exchange.getRequestHeaders().getFirst("Authorization");
            reply(exchange, 200, "[{\"id\":1,\"title\":\"Каркассон\",\"genre\":\"Стратегия\",\"publisher\":\"HW\","
                    + "\"minPlayers\":2,\"maxPlayers\":5,\"playTime\":40,\"minAge\":7,\"copies\":3,"
                    + "\"description\":\"тайлы\",\"unknownField\":true}]");
        });
        server.createContext("/api/v1/events", exchange ->
                reply(exchange, 400, "{\"status\":400,\"message\":\"Свободных мест нет\"}"));
        server.start();
        ApiClient.setBaseUrl("http://localhost:" + server.getAddress().getPort() + "/api/v1");
        ApiClient.logout();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private static void reply(com.sun.net.httpserver.HttpExchange exchange, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    @Test
    void successfulLoginRemembersUserAndRole() throws ApiException {
        ApiClient.login("admin@club.ru", "admin123");
        assertEquals("Админ", ApiClient.getCurrentUser().fullName());
        assertTrue(ApiClient.isAdmin());
        assertTrue(ApiClient.canEdit());
    }

    @Test
    void wrongPasswordGivesServerMessage() {
        ApiException e = assertThrows(ApiException.class, () -> ApiClient.login("admin@club.ru", "bad"));
        assertEquals(401, e.getStatus());
        assertEquals("Неверный email или пароль", e.getMessage());
        assertNull(ApiClient.getCurrentUser());
    }

    @Test
    void gamesAreParsedAndTokenIsSent() throws ApiException {
        ApiClient.login("admin@club.ru", "admin123");
        List<Game> games = ApiClient.getGames("кар", "", 0);
        assertEquals(1, games.size());
        assertEquals("Каркассон", games.get(0).title());
        assertEquals("2-5", games.get(0).players());
        assertEquals("Bearer abc", lastAuthorization);
    }

    @Test
    void businessErrorIsShownToUser() {
        ApiException e = assertThrows(ApiException.class, () -> ApiClient.joinEvent(1));
        assertEquals("Свободных мест нет", e.getMessage());
    }

    @Test
    void stoppedServerGivesFriendlyMessage() {
        server.stop(0);
        ApiException e = assertThrows(ApiException.class, () -> ApiClient.getGames("", "", 0));
        assertEquals(0, e.getStatus());
        assertTrue(e.getMessage().startsWith("Нет связи с сервером"));
    }
}
