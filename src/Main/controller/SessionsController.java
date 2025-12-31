package Main.controller;

import Main.domain.Session;
import Main.service.SessionService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class SessionsController {

    @FXML private TableView<Session> sessionsTable;
    @FXML private TableColumn<Session, Integer> columnId;
    @FXML private TableColumn<Session, Integer> columnClientId;
    @FXML private TableColumn<Session, String> columnDateTime;
    @FXML private TableColumn<Session, String> columnDescription;

    @FXML private TextField idField;
    @FXML private TextField clientIdField;
    @FXML private DatePicker datePicker;
    @FXML private TextField timeField;
    @FXML private TextField descriptionField;

    @FXML private TextField filterClientIdField;
    @FXML private DatePicker filterStartDate;
    @FXML private DatePicker filterEndDate;

    @FXML private Button buttonAdd, buttonUpdate, buttonDelete, buttonUndo, buttonRedo;

    private SessionService sessionService;
    private final ObservableList<Session> sessions = FXCollections.observableArrayList();

    public void setService(SessionService sessionService) {
        this.sessionService = sessionService;
        loadSessions();
        attachActions();
    }

    @FXML
    public void initialize() {
        columnId.setCellValueFactory(session -> new javafx.beans.property.SimpleIntegerProperty(session.getValue().getId()).asObject());
        columnClientId.setCellValueFactory(session -> new javafx.beans.property.SimpleIntegerProperty(session.getValue().getClientId()).asObject());
        columnDateTime.setCellValueFactory(session -> new javafx.beans.property.SimpleStringProperty(session.getValue().getDateTime().toString()));
        columnDescription.setCellValueFactory(session -> new javafx.beans.property.SimpleStringProperty(session.getValue().getDescription()));

        sessionsTable.getSelectionModel().selectedItemProperty().addListener((_, _, newSession) -> {
            if (newSession != null) {
                idField.setText(String.valueOf(newSession.getId()));
                clientIdField.setText(String.valueOf(newSession.getClientId()));
                datePicker.setValue(newSession.getDateTime().toLocalDate());
                timeField.setText(newSession.getDateTime().toLocalTime().toString());
                descriptionField.setText(newSession.getDescription());
            }
        });
    }

    private void attachActions() {
        buttonAdd.setOnAction(_ -> onAdd());
        buttonUpdate.setOnAction(_ -> onUpdate());
        buttonDelete.setOnAction(_ -> onDelete());
        buttonUndo.setOnAction(_ -> onUndo());
        buttonRedo.setOnAction(_ -> onRedo());

        filterClientIdField.textProperty().addListener((_, _, _) -> applyFilters());
        filterStartDate.valueProperty().addListener((_, _, _) -> applyFilters());
        filterEndDate.valueProperty().addListener((_, _, _) -> applyFilters());
    }

    private void onUndo() {
        sessionService.undo();
        loadSessions();
    }

    private void onRedo() {
        sessionService.redo();
        loadSessions();
    }

    private void loadSessions() {
        sessions.setAll(sessionService.getAll());
        sessionsTable.setItems(sessions);
    }

    private void applyFilters() {
        sessions.setAll(sessionService.getAll());

        if (!filterClientIdField.getText().isEmpty()) {
            try {
                int clientId = Integer.parseInt(filterClientIdField.getText());
                sessions.removeIf(session -> session.getClientId() != clientId);
            } catch (NumberFormatException ignored) {}
        }

        LocalDate startDateValue = filterStartDate.getValue();
        if (startDateValue != null) sessions.removeIf(s -> s.getDateTime().toLocalDate().isBefore(startDateValue));

        LocalDate endDateValue = filterEndDate.getValue();
        if (endDateValue != null) sessions.removeIf(s -> s.getDateTime().toLocalDate().isAfter(endDateValue));
    }

    private LocalDateTime buildDateTime() {
        LocalDate date = datePicker.getValue();
        if (date == null) return null;

        try {
            LocalTime time = LocalTime.parse(timeField.getText());
            return LocalDateTime.of(date, time);
        } catch (Exception e) {
            showError("Invalid time format. Use HH:MM");
            return null;
        }
    }

    private void onAdd() {
        try {
            int id = Integer.parseInt(idField.getText());
            int clientId = Integer.parseInt(clientIdField.getText());
            LocalDateTime dateTime = buildDateTime();
            if (dateTime == null) return;
            sessionService.add(new Session(id, clientId, dateTime, descriptionField.getText()));
            loadSessions();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void onUpdate() {
        try {
            int id = Integer.parseInt(idField.getText());
            int clientId = Integer.parseInt(clientIdField.getText());
            LocalDateTime dateTime = buildDateTime();
            if (dateTime == null) return;
            sessionService.update(new Session(id, clientId, dateTime, descriptionField.getText()));
            loadSessions();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void onDelete() {
        try {
            int id = Integer.parseInt(idField.getText());
            sessionService.delete(id);
            loadSessions();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).show();
    }
}
