package com.example.boardgamesclient.controller;

import com.example.boardgamesclient.api.ApiClient;
import com.example.boardgamesclient.api.ApiException;
import com.example.boardgamesclient.model.User;
import com.example.boardgamesclient.util.Dialogs;
import com.example.boardgamesclient.util.Validator;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

/**
 * Вкладка "Пользователи" (только для администратора):
 * просмотр пользователей, изменение ролей и удаление.
 */
public class UsersController {

    /** Роли в том виде, как их понимает сервер. */
    private static final String[] ROLES = {"USER", "MANAGER", "ADMIN"};

    @FXML private ComboBox<String> roleBox;
    @FXML private Button roleButton;
    @FXML private Button deleteButton;
    @FXML private TableView<User> table;
    @FXML private TableColumn<User, Number> idColumn;
    @FXML private TableColumn<User, String> nameColumn;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private TableColumn<User, String> roleColumn;

    @FXML
    private void initialize() {
        if (!ApiClient.isAdmin()) {
            return; // вкладка всё равно скрыта, данные не загружаем
        }
        idColumn.setCellValueFactory(c -> new SimpleLongProperty(c.getValue().id()));
        nameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().fullName()));
        emailColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().email()));
        roleColumn.setCellValueFactory(c -> new SimpleStringProperty(Validator.roleTitle(c.getValue().role())));

        for (String role : ROLES) {
            roleBox.getItems().add(Validator.roleTitle(role));
        }
        roleButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        // При выборе пользователя в списке ролей подставляется его текущая роль
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, user) -> {
            if (user != null) {
                roleBox.setValue(Validator.roleTitle(user.role()));
            }
        });
        loadUsers();
    }

    private void loadUsers() {
        try {
            List<User> users = ApiClient.getUsers();
            table.getItems().setAll(users);
            table.sort(); // сохраняем сортировку, выбранную щелчком по заголовку
            MainController.setStatus("Пользователей: " + users.size());
        } catch (ApiException e) {
            Dialogs.error(e.getMessage());
        }
    }

    /** Обновляет таблицу (вызывается при переходе на вкладку). */
    public void refresh() {
        loadUsers();
    }

    @FXML
    private void onRefresh() {
        loadUsers();
    }

    @FXML
    private void onChangeRole() {
        User user = table.getSelectionModel().getSelectedItem();
        int index = roleBox.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            Dialogs.error("Выберите новую роль в списке");
            return;
        }
        try {
            ApiClient.changeRole(user.id(), ROLES[index]);
            Dialogs.info("Пользователю " + user.fullName() + " назначена роль «" + roleBox.getValue() + "»");
            loadUsers();
        } catch (ApiException e) {
            Dialogs.error(e.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        User user = table.getSelectionModel().getSelectedItem();
        if (!Dialogs.confirm("Удалить пользователя " + user.fullName() + " (" + user.email() + ")?")) {
            return;
        }
        try {
            ApiClient.deleteUser(user.id());
            loadUsers();
        } catch (ApiException e) {
            Dialogs.error(e.getMessage());
        }
    }
}
