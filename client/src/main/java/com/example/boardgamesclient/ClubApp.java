package com.example.boardgamesclient;

import com.example.boardgamesclient.util.Dialogs;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Главный класс клиентского приложения JavaFX.
 * Хранит главное окно и умеет переключать экраны (вход / основное окно).
 */
public class ClubApp extends Application {

    private static Stage mainStage;

    @Override
    public void start(Stage stage) {
        mainStage = stage;
        // Любая непредвиденная ошибка показывается в окне, а программа продолжает работать
        Thread.setDefaultUncaughtExceptionHandler((thread, error) ->
                Platform.runLater(() -> Dialogs.error("Непредвиденная ошибка: " + error.getMessage())));
        stage.setTitle("Клуб настольных игр");
        showLogin();
        stage.show();
    }

    /** Показывает экран входа. */
    public static void showLogin() {
        setScene("login.fxml", 420, 460);
    }

    /** Показывает экран регистрации. */
    public static void showRegister() {
        setScene("register.fxml", 420, 520);
    }

    /** Показывает главное окно программы. */
    public static void showMain() {
        setScene("main.fxml", 1150, 680);
    }

    /**
     * Открывает модальное окно (поверх главного) и ждёт его закрытия.
     *
     * @param loader загрузчик FXML с уже загруженным содержимым
     * @param title  заголовок окна
     */
    public static void showModal(FXMLLoader loader, String title) {
        Stage dialog = new Stage();
        dialog.setTitle(title);
        dialog.initOwner(mainStage);
        dialog.initModality(Modality.WINDOW_MODAL);
        Scene scene = new Scene(loader.getRoot());
        scene.getStylesheets().add(ClubApp.class.getResource("style.css").toExternalForm());
        dialog.setScene(scene);
        dialog.setResizable(false);
        dialog.showAndWait();
    }

    /** Создаёт загрузчик FXML-файла из папки ресурсов и загружает его. */
    public static FXMLLoader load(String fxml) {
        FXMLLoader loader = new FXMLLoader(ClubApp.class.getResource(fxml));
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось загрузить " + fxml, e);
        }
        return loader;
    }

    private static void setScene(String fxml, double width, double height) {
        Parent root = load(fxml).getRoot();
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(ClubApp.class.getResource("style.css").toExternalForm());
        mainStage.setScene(scene);
        mainStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
