package com.example.boardgamesclient.controller;

import com.example.boardgamesclient.api.ApiClient;
import com.example.boardgamesclient.api.ApiException;
import com.example.boardgamesclient.model.Game;
import com.example.boardgamesclient.util.Validator;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * Окно добавления и изменения игры.
 * Числовые поля - счётчики (Spinner), поэтому ввести буквы вместо чисел нельзя.
 */
public class GameDialogController {

    @FXML private TextField titleField;
    @FXML private ComboBox<String> genreBox;
    @FXML private TextField publisherField;
    @FXML private Spinner<Integer> minPlayersSpinner;
    @FXML private Spinner<Integer> maxPlayersSpinner;
    @FXML private Spinner<Integer> playTimeSpinner;
    @FXML private Spinner<Integer> ageSpinner;
    @FXML private Spinner<Integer> copiesSpinner;
    @FXML private TextArea descriptionArea;
    @FXML private Label errorLabel;

    /** Редактируемая игра (null - добавление новой). */
    private Game game;
    private boolean saved;

    @FXML
    private void initialize() {
        genreBox.getItems().addAll(Validator.GENRES);
        minPlayersSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 2));
        maxPlayersSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 4));
        playTimeSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(5, 600, 60, 5));
        ageSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 21, 8));
        copiesSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100, 1));
    }

    /** Заполняет поля данными игры (для изменения). */
    public void setGame(Game game) {
        this.game = game;
        if (game == null) {
            return;
        }
        titleField.setText(game.title());
        genreBox.setValue(game.genre());
        publisherField.setText(game.publisher());
        minPlayersSpinner.getValueFactory().setValue(game.minPlayers());
        maxPlayersSpinner.getValueFactory().setValue(game.maxPlayers());
        playTimeSpinner.getValueFactory().setValue(game.playTime());
        ageSpinner.getValueFactory().setValue(game.minAge());
        copiesSpinner.getValueFactory().setValue(game.copies());
        descriptionArea.setText(game.description());
    }

    /** true, если пользователь нажал "Сохранить" и сервер принял данные. */
    public boolean isSaved() {
        return saved;
    }

    @FXML
    private void onSave() {
        if (Validator.isBlank(titleField.getText())) {
            errorLabel.setText("Введите название игры");
            return;
        }
        if (genreBox.getValue() == null) {
            errorLabel.setText("Выберите жанр");
            return;
        }
        if (minPlayersSpinner.getValue() > maxPlayersSpinner.getValue()) {
            errorLabel.setText("«Игроков от» не может быть больше, чем «Игроков до»");
            return;
        }
        Game data = new Game(game == null ? null : game.id(), titleField.getText().trim(), genreBox.getValue(),
                publisherField.getText(), minPlayersSpinner.getValue(), maxPlayersSpinner.getValue(),
                playTimeSpinner.getValue(), ageSpinner.getValue(), copiesSpinner.getValue(),
                descriptionArea.getText());
        try {
            if (game == null) {
                ApiClient.createGame(data);
            } else {
                ApiClient.updateGame(data);
            }
            saved = true;
            close();
        } catch (ApiException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancel() {
        close();
    }

    private void close() {
        ((Stage) titleField.getScene().getWindow()).close();
    }
}
