package com.example.boardgamesclient.controller;

import com.example.boardgamesclient.ClubApp;
import com.example.boardgamesclient.api.ApiClient;
import com.example.boardgamesclient.api.ApiException;
import com.example.boardgamesclient.util.Validator;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Экран регистрации нового посетителя.
 */
public class RegisterController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField repeatField;
    @FXML private Label errorLabel;

    @FXML
    private void onRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (name.isEmpty()) {
            errorLabel.setText("Введите имя");
        } else if (!Validator.isEmail(email)) {
            errorLabel.setText("Введите корректный email");
        } else if (password.length() < 6) {
            errorLabel.setText("Пароль должен быть не короче 6 символов");
        } else if (!password.equals(repeatField.getText())) {
            errorLabel.setText("Пароли не совпадают");
        } else {
            try {
                ApiClient.register(email, password, name);
                ClubApp.showMain();
            } catch (ApiException e) {
                errorLabel.setText(e.getMessage());
            }
        }
    }

    @FXML
    private void onBack() {
        ClubApp.showLogin();
    }
}
