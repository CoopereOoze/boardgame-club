package com.example.boardgamesclient.controller;

import com.example.boardgamesclient.ClubApp;
import com.example.boardgamesclient.api.ApiClient;
import com.example.boardgamesclient.api.ApiException;
import com.example.boardgamesclient.util.Validator;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.prefs.Preferences;

/**
 * Экран входа в систему.
 * Последний введённый email запоминается и подставляется при следующем запуске.
 */
public class LoginController {

    private final Preferences prefs = Preferences.userNodeForPackage(LoginController.class);

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void initialize() {
        emailField.setText(prefs.get("lastEmail", ""));
    }

    @FXML
    private void onLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        if (!Validator.isEmail(email)) {
            errorLabel.setText("Введите корректный email, например user@club.ru");
            return;
        }
        if (password.isEmpty()) {
            errorLabel.setText("Введите пароль");
            return;
        }
        try {
            ApiClient.login(email, password);
            prefs.put("lastEmail", email);
            ClubApp.showMain();
        } catch (ApiException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void onRegister() {
        ClubApp.showRegister();
    }
}
