package com.example.boardgamesclient.api;

import com.example.boardgamesclient.model.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Клиент REST API сервера. Каждый метод отправляет HTTP-запрос
 * и превращает JSON-ответ в Java-объект.
 * <p>
 * После входа здесь хранится текущий пользователь и его JWT-токен,
 * который автоматически добавляется ко всем запросам.
 */
public class ApiClient {

    /** Адрес сервера. */
    private static String baseUrl = "http://localhost:8080/api/v1";

    private static final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private static final ObjectMapper json = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    /** Текущий пользователь (null - никто не вошёл). */
    private static AuthResponse currentUser;

    private ApiClient() {
    }

    // ==================== Текущий пользователь ====================

    public static AuthResponse getCurrentUser() {
        return currentUser;
    }

    /** true, если текущий пользователь может редактировать каталог и расписание. */
    public static boolean canEdit() {
        return currentUser != null
                && (currentUser.role().equals("MANAGER") || currentUser.role().equals("ADMIN"));
    }

    /** true, если текущий пользователь - администратор. */
    public static boolean isAdmin() {
        return currentUser != null && currentUser.role().equals("ADMIN");
    }

    public static void logout() {
        currentUser = null;
    }

    public static void setBaseUrl(String url) {
        baseUrl = url;
    }

    // ==================== Авторизация ====================

    public static void login(String email, String password) throws ApiException {
        currentUser = send("POST", "/auth/login", Map.of("email", email, "password", password),
                AuthResponse.class);
    }

    public static void register(String email, String password, String fullName) throws ApiException {
        currentUser = send("POST", "/auth/register",
                Map.of("email", email, "password", password, "fullName", fullName), AuthResponse.class);
    }

    // ==================== Игры ====================

    public static List<Game> getGames(String search, String genre, int players) throws ApiException {
        String query = "?search=" + encode(search) + "&genre=" + encode(genre) + "&players=" + players;
        return send("GET", "/games" + query, null, new TypeReference<List<Game>>() { });
    }

    public static void createGame(Game game) throws ApiException {
        send("POST", "/games", game, Game.class);
    }

    public static void updateGame(Game game) throws ApiException {
        send("PUT", "/games/" + game.id(), game, Game.class);
    }

    public static void deleteGame(long id) throws ApiException {
        send("DELETE", "/games/" + id, null, Void.class);
    }

    // ==================== Встречи ====================

    public static List<Event> getEvents(String search, boolean onlyUpcoming) throws ApiException {
        String query = "?search=" + encode(search) + "&onlyUpcoming=" + onlyUpcoming;
        return send("GET", "/events" + query, null, new TypeReference<List<Event>>() { });
    }

    public static void createEvent(Event event) throws ApiException {
        send("POST", "/events", event, Event.class);
    }

    public static void updateEvent(Event event) throws ApiException {
        send("PUT", "/events/" + event.id(), event, Event.class);
    }

    public static void deleteEvent(long id) throws ApiException {
        send("DELETE", "/events/" + id, null, Void.class);
    }

    public static void joinEvent(long id) throws ApiException {
        send("POST", "/events/" + id + "/join", null, Event.class);
    }

    public static void leaveEvent(long id) throws ApiException {
        send("DELETE", "/events/" + id + "/join", null, Event.class);
    }

    // ==================== Статистика и пользователи ====================

    public static Statistics getStatistics() throws ApiException {
        return send("GET", "/statistics", null, Statistics.class);
    }

    public static List<User> getUsers() throws ApiException {
        return send("GET", "/users", null, new TypeReference<List<User>>() { });
    }

    public static void changeRole(long userId, String role) throws ApiException {
        send("PUT", "/users/" + userId + "/role", Map.of("role", role), User.class);
    }

    public static void deleteUser(long userId) throws ApiException {
        send("DELETE", "/users/" + userId, null, Void.class);
    }

    // ==================== Отправка запросов ====================

    private static <T> T send(String method, String path, Object body, Class<T> type) throws ApiException {
        String response = sendRaw(method, path, body);
        return convert(response, json.getTypeFactory().constructType(type));
    }

    private static <T> T send(String method, String path, Object body, TypeReference<T> type) throws ApiException {
        String response = sendRaw(method, path, body);
        return convert(response, json.getTypeFactory().constructType(type));
    }

    /**
     * Отправляет запрос и возвращает тело ответа.
     * Любая проблема (нет сети, ошибка сервера) превращается в ApiException с понятным текстом.
     */
    private static String sendRaw(String method, String path, Object body) throws ApiException {
        try {
            HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json");
            if (currentUser != null) {
                request.header("Authorization", "Bearer " + currentUser.token());
            }
            if (body == null) {
                request.method(method, HttpRequest.BodyPublishers.noBody());
            } else {
                request.method(method, HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)));
            }

            HttpResponse<String> response = http.send(request.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            if (response.statusCode() >= 400) {
                throw new ApiException(response.statusCode(), errorMessage(response));
            }
            return response.body();
        } catch (IOException e) {
            throw new ApiException(0, "Нет связи с сервером. Проверьте, что сервер запущен (" + baseUrl + ")");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(0, "Запрос прерван");
        }
    }

    /** Достаёт текст ошибки из ответа сервера вида {"status":400,"message":"..."} */
    private static String errorMessage(HttpResponse<String> response) {
        try {
            JsonNode node = json.readTree(response.body());
            if (node != null && node.hasNonNull("message")) {
                return node.get("message").asText();
            }
        } catch (IOException ignored) {
            // тело ответа не JSON - используем стандартный текст ниже
        }
        return switch (response.statusCode()) {
            case 401 -> "Сеанс истёк или не выполнен вход. Войдите заново";
            case 403 -> "Недостаточно прав для выполнения действия";
            case 404 -> "Запись не найдена";
            default -> "Ошибка сервера (код " + response.statusCode() + ")";
        };
    }

    private static <T> T convert(String body, com.fasterxml.jackson.databind.JavaType type) throws ApiException {
        if (body == null || body.isBlank() || type.getRawClass() == Void.class) {
            return null;
        }
        try {
            return json.readValue(body, type);
        } catch (IOException e) {
            throw new ApiException(0, "Сервер вернул данные в неожиданном формате");
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value.trim(), StandardCharsets.UTF_8);
    }
}
