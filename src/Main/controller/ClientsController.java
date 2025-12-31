package Main.controller;

import Main.domain.Client;
import Main.service.ClientService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class ClientsController {

    @FXML private TableView<Client> clientsTable;
    @FXML private TableColumn<Client, Integer> columnId;
    @FXML private TableColumn<Client, String> columnName;
    @FXML private TableColumn<Client, String> columnEmail;
    @FXML private TableColumn<Client, String> columnPhone;
    @FXML private TableColumn<Client, Boolean> columnGym;

    @FXML private TextField idField, nameField, emailField, phoneField, gymField;
    @FXML private TextField filterNameField, filterDomainField;

    @FXML private Button buttonAdd, buttonUpdate, buttonDelete, buttonUndo, buttonRedo;

    private ClientService clientService;
    private final ObservableList<Client> clients = FXCollections.observableArrayList();

    public void setService(ClientService service) {
        this.clientService = service;
        loadClients();
        attachActions();
    }

    @FXML
    public void initialize() {
        columnId.setCellValueFactory(client -> new javafx.beans.property.SimpleIntegerProperty(client.getValue().getId()).asObject());
        columnName.setCellValueFactory(client -> new javafx.beans.property.SimpleStringProperty(client.getValue().getName()));
        columnEmail.setCellValueFactory(client -> new javafx.beans.property.SimpleStringProperty(client.getValue().getEmail()));
        columnPhone.setCellValueFactory(client -> new javafx.beans.property.SimpleStringProperty(client.getValue().getPhone()));
        columnGym.setCellValueFactory(client -> new javafx.beans.property.SimpleBooleanProperty(client.getValue().hasGymMembership()).asObject());

        clientsTable.getSelectionModel().selectedItemProperty().addListener((_, _, newClient) -> {
            if (newClient != null) {
                idField.setText(String.valueOf(newClient.getId()));
                nameField.setText(newClient.getName());
                emailField.setText(newClient.getEmail());
                phoneField.setText(newClient.getPhone());
                gymField.setText(String.valueOf(newClient.hasGymMembership()));
            }
        });
    }

    private void attachActions() {
        buttonAdd.setOnAction(_ -> onAdd());
        buttonUpdate.setOnAction(_ -> onUpdate());
        buttonDelete.setOnAction(_ -> onDelete());
        buttonUndo.setOnAction(_ -> onUndo());
        buttonRedo.setOnAction(_ -> onRedo());

        filterNameField.textProperty().addListener((_, _, _) -> applyFilters());
        filterDomainField.textProperty().addListener((_, _, _) -> applyFilters());
    }

    private void onUndo() {
        clientService.undo();
        loadClients();
    }

    private void onRedo() {
        clientService.redo();
        loadClients();
    }

    private void loadClients() {
        clients.setAll(clientService.getAll());
        clientsTable.setItems(clients);
    }

    private void applyFilters() {
        String nameFilter = filterNameField.getText().trim().toLowerCase();
        String domainFilter = filterDomainField.getText().trim().toLowerCase();

        clients.setAll(clientService.getAll().stream()
                .filter(client -> nameFilter.isEmpty() || client.getName().toLowerCase().contains(nameFilter))
                .filter(client -> domainFilter.isEmpty() || client.getEmail().toLowerCase().endsWith(domainFilter))
                .toList());

        clientsTable.setItems(clients);
    }

    private void onAdd() {
        try {
            clientService.add(new Client(Integer.parseInt(idField.getText()), nameField.getText(), emailField.getText(), phoneField.getText(), gymField.getText().equals("true")));
            loadClients();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void onUpdate() {
        try {
            clientService.update(new Client(Integer.parseInt(idField.getText()), nameField.getText(), emailField.getText(), phoneField.getText(), gymField.getText().equals("true")));
            loadClients();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void onDelete() {
        try {
            clientService.delete(Integer.parseInt(idField.getText()));
            loadClients();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).show();
    }
}
