package Main.controller;

import Main.app.Navigation;
import Main.service.ClientService;
import Main.service.ReportService;
import Main.service.SessionService;
import javafx.fxml.FXML;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.BorderPane;

public class MainController {

    @FXML private BorderPane root;
    @FXML private MenuItem menuClients;
    @FXML private MenuItem menuSessions;
    @FXML private MenuItem menuReports;

    private ClientService clientService;
    private SessionService sessionService;
    private ReportService reportService;

    public void setServices(ClientService clientService, SessionService sessionService, ReportService reportService) {
        this.clientService = clientService;
        this.sessionService = sessionService;
        this.reportService = reportService;

        root.setCenter(Navigation.load("clients.fxml", clientService, sessionService, reportService));
    }

    @FXML
    public void initialize() {
        menuClients.setOnAction(_ -> loadCenter("clients.fxml"));
        menuSessions.setOnAction(_ -> loadCenter("sessions.fxml"));
        menuReports.setOnAction(_ -> loadCenter("reports.fxml"));
    }

    private void loadCenter(String fxml) {
        if (clientService == null || sessionService == null || reportService == null) {
            System.err.println("Services not initialized yet!");
            return;
        }
        root.setCenter(Navigation.load(fxml, clientService, sessionService, reportService));
    }
}
