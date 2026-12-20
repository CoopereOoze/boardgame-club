package com.example.boardgamesclient.controller;

import com.example.boardgamesclient.api.ApiClient;
import com.example.boardgamesclient.api.ApiException;
import com.example.boardgamesclient.model.Statistics;
import com.example.boardgamesclient.util.Dialogs;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

import java.util.Map;

/**
 * Вкладка "Статистика": сводные показатели и гистограмма игр по жанрам.
 */
public class StatisticsController {

    @FXML private Label usersLabel;
    @FXML private Label gamesLabel;
    @FXML private Label copiesLabel;
    @FXML private Label eventsLabel;
    @FXML private Label playTimeLabel;
    @FXML private Label participantsLabel;
    @FXML private Label fillLabel;
    @FXML private Label popularLabel;
    @FXML private BarChart<String, Number> genreChart;
    @FXML private NumberAxis countAxis;

    /** Загружает статистику с сервера и обновляет экран. */
    @FXML
    public void load() {
        try {
            Statistics s = ApiClient.getStatistics();
            usersLabel.setText(String.valueOf(s.usersCount()));
            gamesLabel.setText(String.valueOf(s.gamesCount()));
            copiesLabel.setText(String.valueOf(s.copiesCount()));
            eventsLabel.setText(s.eventsCount() + " / " + s.upcomingEventsCount());
            playTimeLabel.setText(s.averagePlayTime() + " мин");
            participantsLabel.setText(String.valueOf(s.averageParticipants()));
            fillLabel.setText(s.averageFillPercent() + " %");
            popularLabel.setText(s.mostPopularGame());

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            long max = 0;
            for (Map.Entry<String, Long> entry : s.gamesByGenre().entrySet()) {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
                max = Math.max(max, entry.getValue());
            }
            countAxis.setUpperBound(max + 1); // шкала целыми числами: 0, 1, 2 ...
            genreChart.getData().setAll(series);
            MainController.setStatus("Статистика обновлена");
        } catch (ApiException e) {
            Dialogs.error(e.getMessage());
        }
    }
}
