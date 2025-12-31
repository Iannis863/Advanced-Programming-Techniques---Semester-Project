package Main.ui;

import Main.service.UndoService;
import Main.domain.Client;
import Main.domain.Session;
import Main.repository.IRepository;
import Main.repository.RepositoryFactory;
import Main.config.Settings;
import Main.service.ClientService;
import Main.service.SessionService;
import Main.validation.ClientValidator;
import Main.validation.SessionValidator;
import Main.validation.Validator;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.time.LocalDateTime;

public class ClientFXApp extends Application {

    private ClientService clientService;

    @Override
    public void init() {
        UndoService undoService = new UndoService();
        RepositoryFactory factory = createFactory();
        IRepository<Integer, Client> clientRepository = factory.createClientRepository();
        IRepository<Integer, Session> sessionRepository = factory.createSessionRepository();
        clientService = createClientService(clientRepository, sessionRepository, undoService);
        SessionService sessionService = createSessionService(sessionRepository, clientService, undoService);
        if (clientService.getAll().size() < 10000) populateClients(clientService);
        if (sessionService.getAll().isEmpty()) populateSessions(sessionService);
    }

    @Override
    public void start(Stage stage) {
        ClientUI ui = new ClientUI(clientService);
        Scene scene = new Scene(ui, 1000, 600);
        stage.setScene(scene);
        stage.setTitle("Client Manager");
        stage.show();
    }

    private RepositoryFactory createFactory(){
        Path settingsFilePath = Path.of("settings.properties");
        Settings settings = new Settings(settingsFilePath);
        return new RepositoryFactory(settings);
    }

    private ClientService createClientService(IRepository<Integer, Client> clientRepository, IRepository<Integer, Session> sessionRepository, UndoService undoService){
        Validator<Client> clientValidator = new ClientValidator();
        return new ClientService(clientRepository, sessionRepository, clientValidator, undoService);
    }

    private SessionService createSessionService(IRepository<Integer, Session> sessionRepository, ClientService clientService, UndoService undoService){
        Validator<Session> sessionValidator = new SessionValidator(clientService);
        return new SessionService(sessionRepository, sessionValidator, undoService);
    }

    private void populateClients(ClientService clientService){
        clientService.generateData(10000);
    }

    private void populateSessions(SessionService sessionService){
        sessionService.add(new Session(100, 1, LocalDateTime.now().plusDays(1).withHour(9).withMinute(0), "Strength training"));
        sessionService.add(new Session(101, 2, LocalDateTime.now().plusDays(1).withHour(10).withMinute(30), "Cardio"));
        sessionService.add(new Session(102, 3, LocalDateTime.now().plusDays(2).withHour(8).withMinute(0), "Full body"));
        sessionService.add(new Session(103, 4, LocalDateTime.now().plusDays(2).withHour(10).withMinute(30), "Strength training"));
        sessionService.add(new Session(104, 5, LocalDateTime.now().plusDays(3).withHour(8).withMinute(0), "Cardio"));
    }
}
