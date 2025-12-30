package Main.app;

import Main.controller.ClientsController;
import Main.controller.ReportsController;
import Main.controller.SessionsController;
import Main.service.ClientService;
import Main.service.ReportService;
import Main.service.SessionService;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;

import java.io.IOException;

public class Navigation {

    private Navigation() {}

    public static Parent load(String fxml, ClientService clientService, SessionService sessionService, ReportService reportService) {
        try {
            FXMLLoader loader = new FXMLLoader(Navigation.class.getResource("/Main/view/" + fxml));
            Parent root = loader.load();
            Object controller = loader.getController();
            wireController(controller, clientService, sessionService, reportService);
            return root;
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
            return null;
        }
    }

    private static void wireController(Object controller, ClientService clientService, SessionService sessionService, ReportService reportService) {
        switch (controller) {
            case ClientsController clientsController -> clientsController.setService(clientService);
            case SessionsController sessionsController -> sessionsController.setService(sessionService);
            case ReportsController reportsController -> reportsController.setService(reportService);
            default -> System.err.println("Unknown controller: " + controller.getClass());
        }
    }
}
