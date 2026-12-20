package com.example.boardgamesclient.controller;

import com.example.boardgamesclient.ClubApp;
import com.example.boardgamesclient.api.ApiClient;
import com.example.boardgamesclient.api.ApiException;
import com.example.boardgamesclient.model.Event;
import com.example.boardgamesclient.util.Dialogs;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Вкладка "Игровые встречи": расписание, поиск, запись посетителей,
 * а для сотрудника и администратора - добавление, изменение и удаление встреч.
 */
public class EventsController {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @FXML private TextField searchField;
    @FXML private CheckBox upcomingCheck;
    @FXML private Button joinButton;
    @FXML private Button leaveButton;
    @FXML private HBox editBar;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private TableView<Event> table;
    @FXML private TableColumn<Event, LocalDateTime> dateColumn;
    @FXML private TableColumn<Event, String> titleColumn;
    @FXML private TableColumn<Event, String> gameColumn;
    @FXML private TableColumn<Event, String> hostColumn;
    @FXML private TableColumn<Event, Number> tableColumn;
    @FXML private TableColumn<Event, String> seatsColumn;
    @FXML private TableColumn<Event, String> joinedColumn;

    @FXML
    private void initialize() {
        dateColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().eventDate()));
        // Дата хранится как LocalDateTime (правильная сортировка), а выводится в виде 15.12.2026 19:00
        dateColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime date, boolean empty) {
                super.updateItem(date, empty);
                setText(empty || date == null ? null : date.format(FORMAT));
            }
        });
        titleColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().title()));
        gameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().gameTitle()));
        hostColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().host()));
        tableColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().tableNo()));
        seatsColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().seats()));
        joinedColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().joined() ? "да" : ""));

        editBar.setVisible(ApiClient.canEdit());
        editBar.setManaged(ApiClient.canEdit());

        // Кнопки активны только когда они имеют смысл для выбранной встречи
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, e) -> updateButtons(e));
        updateButtons(null);

        loadEvents();
    }

    private void updateButtons(Event e) {
        boolean selected = e != null;
        boolean future = selected && e.eventDate().isAfter(LocalDateTime.now());
        joinButton.setDisable(!future || e.joined() || e.participantsCount() >= e.maxPlayers());
        leaveButton.setDisable(!selected || !e.joined());
        editButton.setDisable(!selected);
        deleteButton.setDisable(!selected);
    }

    private void loadEvents() {
        try {
            List<Event> events = ApiClient.getEvents(searchField.getText(), upcomingCheck.isSelected());
            table.getItems().setAll(events);
            table.sort(); // сохраняем сортировку, выбранную щелчком по заголовку
            MainController.setStatus("Встреч найдено: " + events.size());
        } catch (ApiException e) {
            Dialogs.error(e.getMessage());
        }
    }

    /** Обновляет таблицу (вызывается при переходе на вкладку). */
    public void refresh() {
        loadEvents();
    }

    @FXML
    private void onSearch() {
        loadEvents();
    }

    @FXML
    private void onReset() {
        searchField.clear();
        upcomingCheck.setSelected(false);
        loadEvents();
    }

    @FXML
    private void onJoin() {
        Event event = table.getSelectionModel().getSelectedItem();
        try {
            ApiClient.joinEvent(event.id());
            Dialogs.info("Вы записаны на встречу «" + event.title() + "» "
                    + event.eventDate().format(FORMAT) + ", стол №" + event.tableNo());
            loadEvents();
        } catch (ApiException e) {
            Dialogs.error(e.getMessage());
        }
    }

    @FXML
    private void onLeave() {
        Event event = table.getSelectionModel().getSelectedItem();
        if (!Dialogs.confirm("Отменить запись на встречу «" + event.title() + "»?")) {
            return;
        }
        try {
            ApiClient.leaveEvent(event.id());
            loadEvents();
        } catch (ApiException e) {
            Dialogs.error(e.getMessage());
        }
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
        Event event = table.getSelectionModel().getSelectedItem();
        String warning = event.participantsCount() > 0
                ? "\nНа неё записано участников: " + event.participantsCount() : "";
        if (!Dialogs.confirm("Удалить встречу «" + event.title() + "»?" + warning)) {
            return;
        }
        try {
            ApiClient.deleteEvent(event.id());
            loadEvents();
        } catch (ApiException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private void openDialog(Event event) {
        FXMLLoader loader = ClubApp.load("event-dialog.fxml");
        EventDialogController dialog = loader.getController();
        if (!dialog.setEvent(event)) {
            return; // не удалось загрузить список игр - ошибка уже показана
        }
        ClubApp.showModal(loader, event == null ? "Новая встреча" : "Изменение встречи");
        if (dialog.isSaved()) {
            loadEvents();
        }
    }
}
