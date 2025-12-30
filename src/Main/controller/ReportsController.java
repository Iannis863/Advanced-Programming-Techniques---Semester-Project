package Main.controller;

import Main.domain.Client;
import Main.domain.Session;
import Main.service.ReportService;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.Map;
import java.util.Optional;

public class ReportsController {

    @FXML private Button buttonSessionsPerClient;
    @FXML private Button buttonMoreThanN;
    @FXML private Button buttonNoSessions;
    @FXML private Button buttonLatestSession;
    @FXML private Button buttonAverage;

    @FXML private TextField nField;
    @FXML private ListView<String> reportList;

    private ReportService reportService;

    public void setService(ReportService service) {
        this.reportService = service;
    }

    @FXML
    public void initialize() {
        buttonSessionsPerClient.setOnAction(_ -> showSessionsPerClient());
        buttonMoreThanN.setOnAction(_ -> showMoreThanN());
        buttonNoSessions.setOnAction(_ -> showNoSessions());
        buttonLatestSession.setOnAction(_ -> showLatestPerClient());
        buttonAverage.setOnAction(_ -> showAverage());
    }

    private void showSessionsPerClient() {
        reportList.getItems().clear();
        for (var entry : reportService.sessionsPerClient().entrySet()) {
            reportList.getItems().add(entry.getKey().getName() + " -> " + entry.getValue());
        }
    }

    private void showMoreThanN() {
        reportList.getItems().clear();
        long n;
        try {
            n = Long.parseLong(nField.getText());
        } catch (Exception e) {
            showError();
            return;
        }
        for (Client client : reportService.clientsWithMoreThanNSessions(n)) {
            reportList.getItems().add(client.getName());
        }
    }

    private void showNoSessions() {
        reportList.getItems().clear();
        for (Client client : reportService.clientsWithNoSessions()) {
            reportList.getItems().add(client.getName());
        }
    }

    private void showLatestPerClient() {
        reportList.getItems().clear();
        Map<Client, Optional<Session>> map = reportService.latestSessionPerClient();
        for (var entry : map.entrySet()) {
            String client = entry.getKey().getName();
            String session = entry.getValue().map(session1 -> session1.getDateTime() + " - " + session1.getDescription()).orElse("No sessions");
            reportList.getItems().add(client + ": " + session);
        }
    }

    private void showAverage() {
        reportList.getItems().clear();
        double averageSessionsPerClient = reportService.averageSessionsPerClient();
        reportList.getItems().add("Average sessions per client: " + averageSessionsPerClient);
    }

    private void showError() {
        new Alert(Alert.AlertType.ERROR, "N must be a number").show();
    }
}
