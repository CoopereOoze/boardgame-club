package com.example.boardgamesclient.controller;

import com.example.boardgamesclient.api.ApiClient;
import com.example.boardgamesclient.api.ApiException;
import com.example.boardgamesclient.model.Event;
import com.example.boardgamesclient.model.Game;
import com.example.boardgamesclient.util.Dialogs;
import com.example.boardgamesclient.util.Validator;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Окно добавления и изменения игровой встречи.
 * Игра выбирается из выпадающего списка, заполненного данными каталога.
 */
public class EventDialogController {

    @FXML private TextField titleField;
    @FXML private ComboBox<Game> gameBox;
    @FXML private DatePicker datePicker;
    @FXML private TextField timeField;
    @FXML private Spinner<Integer> tableSpinner;
    @FXML private TextField hostField;
    @FXML private Spinner<Integer> seatsSpinner;
    @FXML private Label errorLabel;

    private Event event;
    private boolean saved;

    @FXML
    private void initialize() {
        tableSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 50, 1));
        seatsSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 4));
        datePicker.setValue(LocalDate.now().plusDays(1));
        timeField.setText("19:00");
        // При выборе игры число мест по умолчанию = максимум игроков этой игры
        gameBox.valueProperty().addListener((obs, old, game) -> {
            if (game != null && event == null) {
                seatsSpinner.getValueFactory().setValue(game.maxPlayers());
            }
        });
    }

    /**
     * Загружает список игр и заполняет поля (для изменения).
     *
     * @param event встреча или null для новой
     * @return false, если список игр загрузить не удалось
     */
    public boolean setEvent(Event event) {
        try {
            gameBox.getItems().setAll(ApiClient.getGames("", "", 0));
        } catch (ApiException e) {
            Dialogs.error(e.getMessage());
            return false;
        }
        this.event = event;
        if (event != null) {
            titleField.setText(event.title());
            for (Game g : gameBox.getItems()) {
                if (g.id().equals(event.gameId())) {
                    gameBox.setValue(g);
                }
            }
            datePicker.setValue(event.eventDate().toLocalDate());
            timeField.setText(event.eventDate().toLocalTime().toString());
            tableSpinner.getValueFactory().setValue(event.tableNo());
            hostField.setText(event.host());
            seatsSpinner.getValueFactory().setValue(event.maxPlayers());
        }
        return true;
    }

    public boolean isSaved() {
        return saved;
    }

    @FXML
    private void onSave() {
        LocalTime time = Validator.parseTime(timeField.getText());
        if (Validator.isBlank(titleField.getText())) {
            errorLabel.setText("Введите название встречи");
        } else if (gameBox.getValue() == null) {
            errorLabel.setText("Выберите игру");
        } else if (datePicker.getValue() == null) {
            errorLabel.setText("Выберите дату");
        } else if (time == null) {
            errorLabel.setText("Время нужно ввести в формате ЧЧ:ММ, например 19:30");
        } else if (Validator.isBlank(hostField.getText())) {
            errorLabel.setText("Укажите ведущего");
        } else {
            save(LocalDateTime.of(datePicker.getValue(), time));
        }
    }

    private void save(LocalDateTime dateTime) {
        Game game = gameBox.getValue();
        Event data = new Event(event == null ? null : event.id(), titleField.getText().trim(), game.id(),
                game.title(), dateTime, tableSpinner.getValue(), hostField.getText().trim(),
                seatsSpinner.getValue(), 0, false);
        try {
            if (event == null) {
                ApiClient.createEvent(data);
            } else {
                ApiClient.updateEvent(data);
            }
            saved = true;
            ((Stage) titleField.getScene().getWindow()).close();
        } catch (ApiException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancel() {
        ((Stage) titleField.getScene().getWindow()).close();
    }
}
