package com.example.boardgamesclient.controller;

import com.example.boardgamesclient.ClubApp;
import com.example.boardgamesclient.api.ApiClient;
import com.example.boardgamesclient.model.AuthResponse;
import com.example.boardgamesclient.util.Validator;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/**
 * Главное окно: меню, вкладки и строка состояния.
 * Вкладка "Пользователи" видна только администратору.
 */
public class MainController {

    /** Ссылка на текущее главное окно - нужна вкладкам, чтобы писать в строку состояния. */
    private static MainController instance;

    @FXML private Label userLabel;
    @FXML private Label statusLabel;
    @FXML private TabPane tabPane;
    @FXML private Tab gamesTab;
    @FXML private Tab eventsTab;
    @FXML private Tab statisticsTab;
    @FXML private Tab usersTab;
    // Контроллеры вкладок (fx:include) - JavaFX подставляет их по имени "fx:id + Controller"
    @FXML private GamesController gamesController;
    @FXML private EventsController eventsController;
    @FXML private StatisticsController statisticsController;
    @FXML private UsersController usersController;

    @FXML
    private void initialize() {
        instance = this;
        AuthResponse user = ApiClient.getCurrentUser();
        userLabel.setText(user.fullName() + " (" + Validator.roleTitle(user.role()) + ")");

        if (!ApiClient.isAdmin()) {
            tabPane.getTabs().remove(usersTab);
        }
        // При переходе на вкладку её данные загружаются заново с сервера
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, tab) -> {
            if (tab == gamesTab) {
                gamesController.refresh();
            } else if (tab == eventsTab) {
                eventsController.refresh();
            } else if (tab == statisticsTab) {
                statisticsController.load();
            } else if (tab == usersTab) {
                usersController.refresh();
            }
        });
        // Первая вкладка открыта сразу: перезагружаем её, чтобы строка состояния относилась к ней
        gamesController.refresh();
    }

    /**
     * Выводит текст в строку состояния внизу окна.
     *
     * @param text например "Игр в таблице: 12"
     */
    public static void setStatus(String text) {
        if (instance != null) {
            instance.statusLabel.setText(text);
        }
    }

    @FXML
    private void onLogout() {
        ApiClient.logout();
        ClubApp.showLogin();
    }

    @FXML
    private void onExit() {
        Platform.exit();
    }

    @FXML
    private void onAbout() {
        FXMLLoader loader = ClubApp.load("about.fxml");
        ClubApp.showModal(loader, "Об авторе");
    }
}
