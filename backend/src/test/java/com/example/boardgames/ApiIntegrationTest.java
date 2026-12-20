package com.example.boardgames;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Интеграционные тесты: поднимается всё приложение (контроллеры, безопасность,
 * сервисы, JPA, миграции Flyway) на встроенной БД H2 и выполняются настоящие HTTP-запросы.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    /** Выполняет вход и возвращает заголовок "Bearer токен". */
    private String login(String email, String password) throws Exception {
        String json = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = json.split("\"token\":\"")[1].split("\"")[0];
        return "Bearer " + token;
    }

    private String game(String title, int min, int max) {
        return "{\"title\":\"" + title + "\",\"genre\":\"Семейная\",\"publisher\":\"Тест\","
                + "\"minPlayers\":" + min + ",\"maxPlayers\":" + max + ",\"playTime\":30,"
                + "\"minAge\":6,\"copies\":1,\"description\":\"\"}";
    }

    @Test
    void loginReturnsTokenAndRole() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@club.ru\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyString())))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void wrongPasswordReturns401() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@club.ru\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Неверный email или пароль"));
    }

    @Test
    void requestWithoutTokenReturns401() throws Exception {
        mvc.perform(get("/api/v1/games")).andExpect(status().isUnauthorized());
    }

    @Test
    void anyUserCanSeeCatalogFromMigration() throws Exception {
        mvc.perform(get("/api/v1/games").header("Authorization", login("user@club.ru", "user123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(12)));
    }

    @Test
    void searchByGenreAndPlayers() throws Exception {
        mvc.perform(get("/api/v1/games").param("genre", "Вечеринка").param("players", "10")
                        .header("Authorization", login("user@club.ru", "user123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Мафия"));
    }

    @Test
    void visitorCannotAddGames() throws Exception {
        mvc.perform(post("/api/v1/games").header("Authorization", login("user@club.ru", "user123"))
                        .contentType(MediaType.APPLICATION_JSON).content(game("Новая", 2, 4)))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerAddsUpdatesAndDeletesGame() throws Exception {
        String auth = login("manager@club.ru", "manager123");
        String json = mvc.perform(post("/api/v1/games").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content(game("Тестовая игра", 2, 4)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Тестовая игра"))
                .andReturn().getResponse().getContentAsString();
        String id = json.split("\"id\":")[1].split(",")[0];

        mvc.perform(put("/api/v1/games/" + id).header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content(game("Изменённая игра", 2, 6)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maxPlayers").value(6));

        mvc.perform(delete("/api/v1/games/" + id).header("Authorization", auth))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/games/" + id).header("Authorization", auth))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidGameReturnsReadableMessage() throws Exception {
        mvc.perform(post("/api/v1/games").header("Authorization", login("admin@club.ru", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON).content(game("", 2, 4)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Введите название игры"));
    }

    @Test
    void registerCreatesVisitorAndRejectsDuplicate() throws Exception {
        String body = "{\"email\":\"new@club.ru\",\"password\":\"secret1\",\"fullName\":\"Новый Игрок\"}";
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("USER"));
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void onlyAdminSeesUsers() throws Exception {
        mvc.perform(get("/api/v1/users").header("Authorization", login("manager@club.ru", "manager123")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/users").header("Authorization", login("admin@club.ru", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    @Test
    void statisticsAreCalculated() throws Exception {
        mvc.perform(get("/api/v1/statistics").header("Authorization", login("user@club.ru", "user123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gamesCount", greaterThanOrEqualTo(12)))
                .andExpect(jsonPath("$.gamesByGenre.Карточная").value(3));
    }
}
