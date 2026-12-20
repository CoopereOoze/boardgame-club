package com.example.boardgamesclient.controller;

import com.example.boardgamesclient.ClubApp;
import com.example.boardgamesclient.api.ApiClient;
import com.example.boardgamesclient.api.ApiException;
import com.example.boardgamesclient.model.Game;
import com.example.boardgamesclient.util.Dialogs;
import com.example.boardgamesclient.util.Validator;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.util.List;

/**
 * Вкладка "Каталог игр": таблица, поиск, сортировка (щелчок по заголовку столбца),
 * добавление, изменение и удаление игр.
 */
public class GamesController {

    private static final String ALL_GENRES = "Все жанры";

    @FXML private TextField searchField;
    @FXML private ComboBox<String> genreBox;
    @FXML private Spinner<Integer> playersSpinner;
    @FXML private HBox editBar;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private TableView<Game> table;
    @FXML private TableColumn<Game, String> titleColumn;
    @FXML private TableColumn<Game, String> genreColumn;
    @FXML private TableColumn<Game, String> publisherColumn;
    @FXML private TableColumn<Game, String> playersColumn;
    @FXML private TableColumn<Game, Number> timeColumn;
    @FXML private TableColumn<Game, Number> ageColumn;
    @FXML private TableColumn<Game, Number> copiesColumn;
    @FXML private Label descriptionLabel;

    @FXML
    private void initialize() {
        // Что показывать в каждом столбце
        titleColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().title()));
        genreColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().genre()));
        publisherColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().publisher()));
        playersColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().players()));
        timeColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().playTime()));
        ageColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().minAge()));
        copiesColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().copies()));

        genreBox.getItems().add(ALL_GENRES);
        genreBox.getItems().addAll(Validator.GENRES);
        genreBox.setValue(ALL_GENRES);
        playersSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 20, 0));

        // Кнопки редактирования видны только сотруднику и администратору
        editBar.setVisible(ApiClient.canEdit());
        editBar.setManaged(ApiClient.canEdit());
        // "Изменить" и "Удалить" недоступны, пока не выбрана строка
        editButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, game) -> {
            if (game != null) {
                descriptionLabel.setText(game.title() + ": " + (game.description() == null ? "" : game.description()));
            }
        });
        // Двойной щелчок по строке - редактирование
        table.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && ApiClient.canEdit() && table.getSelectionModel().getSelectedItem() != null) {
                onEdit();
            }
        });

        loadGames();
    }

    /** Загружает игры с сервера с учётом условий поиска. */
    private void loadGames() {
        String genre = ALL_GENRES.equals(genreBox.getValue()) ? "" : genreBox.getValue();
        int players = playersSpinner.getValue() == null ? 0 : playersSpinner.getValue();
        try {
            List<Game> games = ApiClient.getGames(searchField.getText(), genre, players);
            table.getItems().setAll(games);
            table.sort(); // сохраняем сортировку, выбранную щелчком по заголовку
            MainController.setStatus("Игр найдено: " + games.size());
        } catch (ApiException e) {
            Dialogs.error(e.getMessage());
        }
    }

    /** Обновляет таблицу (вызывается при переходе на вкладку). */
    public void refresh() {
        loadGames();
    }

    @FXML
    private void onSearch() {
        loadGames();
        if (table.getItems().isEmpty()) {
            Dialogs.info("По заданным условиям игры не найдены. Измените условия поиска.");
        }
    }

    @FXML
    private void onReset() {
        searchField.clear();
        genreBox.setValue(ALL_GENRES);
        playersSpinner.getValueFactory().setValue(0);
        loadGames();
    }

    @FXML
    private void onAdd() {
        openDialog(null);
    }

    @FXML
    private void onEdit() {
        openDialog(table.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void onDelete() {
        Game game = table.getSelectionModel().getSelectedItem();
        if (game == null || !Dialogs.confirm("Удалить игру «" + game.title() + "»?")) {
            return;
        }
        try {
            ApiClient.deleteGame(game.id());
            loadGames();
        } catch (ApiException e) {
            Dialogs.error(e.getMessage());
        }
    }

    /** Открывает окно добавления (game == null) или изменения игры. */
    private void openDialog(Game game) {
        FXMLLoader loader = ClubApp.load("game-dialog.fxml");
        GameDialogController dialog = loader.getController();
        dialog.setGame(game);
        ClubApp.showModal(loader, game == null ? "Новая игра" : "Изменение игры");
        if (dialog.isSaved()) {
            loadGames();
        }
    }
}
