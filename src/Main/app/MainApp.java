package Main.app;

import Main.service.UndoService;
import Main.controller.MainController;
import Main.domain.Client;
import Main.domain.Session;
import Main.repository.IRepository;
import Main.repository.RepositoryFactory;
import Main.config.Settings;
import Main.service.ClientService;
import Main.service.SessionService;
import Main.service.ReportService;
import Main.validation.ClientValidator;
import Main.validation.SessionValidator;
import Main.validation.Validator;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;

public class MainApp extends Application {

    private ClientService clientService;
    private SessionService sessionService;
    private ReportService reportService;

    @Override
    public void init() {
        UndoService undoService = new UndoService();
        RepositoryFactory factory = createFactory();
        IRepository<Integer, Client> clientRepository = factory.createClientRepository();
        IRepository<Integer, Session> sessionRepository = factory.createSessionRepository();
        clientService = createClientService(clientRepository, sessionRepository, undoService);
        sessionService = createSessionService(sessionRepository, clientService, undoService);
        reportService = new ReportService(clientService, sessionService);
        if (clientService.getAll().isEmpty()) populateClients(clientService);
        if (sessionService.getAll().isEmpty()) populateSessions(sessionService);
    }

    @Override
    public void start(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Main/view/main.fxml"));
            BorderPane root = loader.load();
            MainController controller = loader.getController();
            controller.setServices(clientService, sessionService, reportService);
            Scene scene = new Scene(root, 1000, 600);
            stage.setScene(scene);
            stage.setTitle("Gym Manager");
            stage.show();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    private RepositoryFactory createFactory() {
        Path settingsFilePath = Path.of("settings.properties");
        Settings settings = new Settings(settingsFilePath);
        return new RepositoryFactory(settings);
    }

    private ClientService createClientService(IRepository<Integer, Client> clientIRepository, IRepository<Integer, Session> sessionIRepository, UndoService undoService){
        Validator<Client> clientValidator = new ClientValidator();
        return new ClientService(clientIRepository, sessionIRepository, clientValidator, undoService);
    }

    private SessionService createSessionService(IRepository<Integer, Session> sessionIRepository, ClientService clientService, UndoService undoService){
        Validator<Session> sessionValidator = new SessionValidator(clientService);
        return new SessionService(sessionIRepository, sessionValidator, undoService);
    }

    private void populateClients(ClientService clientService){
        clientService.add(new Client(1, "Alice Johnson", "alice.johnson@example.com", "+1-555-0101", true));
        clientService.add(new Client(2, "Bob Smith", "bob.smith@example.com", "+1-555-0102", true));
        clientService.add(new Client(3, "Carla Gomez", "carla.gomez@example.com", "+1-555-0103", true));
        clientService.add(new Client(4, "Daniel Wu", "daniel.wu@example.com", "+1-555-0104", true));
        clientService.add(new Client(5, "Eva Rossi", "eva.rossi@example.com", "+1-555-0105", true));
    }

    private void populateSessions(SessionService sessionService){
        sessionService.add(new Session(100, 1, LocalDateTime.now().plusDays(1).withHour(9).withMinute(0), "Strength training"));
        sessionService.add(new Session(101, 2, LocalDateTime.now().plusDays(1).withHour(10).withMinute(30), "Cardio"));
        sessionService.add(new Session(102, 3, LocalDateTime.now().plusDays(2).withHour(8).withMinute(0), "Full body"));
        sessionService.add(new Session(103, 4, LocalDateTime.now().plusDays(2).withHour(10).withMinute(30), "Strength training"));
        sessionService.add(new Session(104, 5, LocalDateTime.now().plusDays(3).withHour(8).withMinute(0), "Cardio"));
    }
}
