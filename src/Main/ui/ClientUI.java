package Main.ui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.input.KeyCode;
import Main.domain.Client;
import Main.service.ClientService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Optional;

public class ClientUI extends BorderPane {
    private final ClientService clientService;
    private final ObservableList<Client> clients = FXCollections.observableArrayList();

    private final TableView<Client> table = new TableView<>();
    private final TextField idField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField phoneField = new TextField();
    private final CheckBox gymField = new CheckBox();

    private final Button addButton = new Button("Add");
    private final Button updateButton = new Button("Update");
    private final Button deleteButton = new Button("Delete");
    private final Button clearButton = new Button("Clear");
    private final Button threadsButton = new Button("Update with threads");
    private final Button undoButton = new Button("Undo");
    private final Button redoButton = new Button("Redo");

    public ClientUI(ClientService clientService) {
        this.clientService = clientService;
        buildUi();
        loadData();
        attachHandlers();
    }

    private void buildUi() {
        Label title = new Label("Clients");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        HBox top = new HBox(title);
        top.setPadding(new Insets(10));
        setTop(top);

        TableColumn<Client, Integer> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(cellDataFeatures -> new SimpleObjectProperty<>(cellDataFeatures.getValue().getId()));
        idColumn.setPrefWidth(80);

        TableColumn<Client, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(cellDataFeatures -> new SimpleObjectProperty<>(cellDataFeatures.getValue().getName()));
        nameColumn.setPrefWidth(180);

        TableColumn<Client, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(cellDataFeatures -> new SimpleObjectProperty<>(cellDataFeatures.getValue().getEmail()));
        emailColumn.setPrefWidth(220);

        TableColumn<Client, String> phoneColumn = new TableColumn<>("Phone");
        phoneColumn.setCellValueFactory(cellDataFeatures -> new SimpleObjectProperty<>(cellDataFeatures.getValue().getPhone()));
        phoneColumn.setPrefWidth(140);

        TableColumn<Client, Boolean> gymColumn = new TableColumn<>("Gym Member");
        gymColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().hasGymMembership()));
        gymColumn.setPrefWidth(100);

        table.getColumns().addAll(idColumn, nameColumn, emailColumn, phoneColumn, gymColumn);
        table.setItems(clients);
        table.setPlaceholder(new Label("No clients"));

        setCenter(table);
        BorderPane.setMargin(table, new Insets(8));

        GridPane form = new GridPane();
        form.setPadding(new Insets(10));
        form.setHgap(8);
        form.setVgap(8);

        idField.setEditable(false);
        idField.setPromptText("Auto-generated");
        form.add(new Label("ID:"), 0, 0);
        form.add(idField, 1, 0);

        form.add(new Label("Name:"), 0, 1);
        form.add(nameField, 1, 1);

        form.add(new Label("Email:"), 0, 2);
        form.add(emailField, 1, 2);

        form.add(new Label("Phone:"), 0, 3);
        form.add(phoneField, 1, 3);

        gymField.setSelected(false);
        form.add(new Label("Gym membership:"), 0, 4);
        form.add(gymField, 1, 4);

        HBox buttons = new HBox(8, addButton, updateButton, deleteButton, clearButton, undoButton, redoButton);
        buttons.setPadding(new Insets(8, 0, 0, 0));
        form.add(buttons, 0, 5, 2, 1);

        VBox rightBox = new VBox();
        rightBox.setPadding(new Insets(10));
        rightBox.setSpacing(6);
        rightBox.getChildren().addAll(new Label("Client details"), form, threadsButton);
        rightBox.setPrefWidth(380);

        setRight(rightBox);
    }

    private void loadData() {
        clients.setAll(new ArrayList<>(clientService.getAll()));
        sortClients();
        clearForm();
    }

    private void sortClients() {
        clients.sort(Comparator.comparing(Client::getId));
    }

    private void attachHandlers() {
        table.getSelectionModel().selectedItemProperty().addListener((_, _, newClient) -> {
            if (newClient == null) {
                clearForm();
            } else {
                populateForm(newClient);
            }
        });

        addButton.setOnAction(_ -> onAdd());
        updateButton.setOnAction(_ -> onUpdate());
        deleteButton.setOnAction(_ -> onDelete());
        clearButton.setOnAction(_ -> {
            table.getSelectionModel().clearSelection();
            clearForm();
        });

        threadsButton.setOnAction(_ -> {
            clientService.updateClients(10);
            loadData();
            showInfo("Done", "Updated using Threads");
        });

        undoButton.setOnAction(_ -> {
            clientService.undo();
            loadData();
        });

        redoButton.setOnAction(_ -> {
            clientService.redo();
            loadData();
        });

        nameField.setOnKeyPressed(event -> { if (event.getCode() == KeyCode.ENTER) onAdd(); });
        emailField.setOnKeyPressed(event -> { if (event.getCode() == KeyCode.ENTER) onAdd(); });
        phoneField.setOnKeyPressed(event -> { if (event.getCode() == KeyCode.ENTER) onAdd(); });
    }

    private void populateForm(Client client) {
        idField.setText(String.valueOf(client.getId()));
        nameField.setText(client.getName());
        emailField.setText(client.getEmail());
        phoneField.setText(client.getPhone());
    }

    private void clearForm() {
        idField.setText("");
        nameField.clear();
        emailField.clear();
        phoneField.clear();
    }

    private void onAdd() {
        try {
            int newId = nextId();
            String name = nameField.getText();
            String email = emailField.getText();
            String phone = phoneField.getText();
            boolean hasGymMembership = gymField.isSelected();

            Client newClient = new Client(newId, name, email, phone, hasGymMembership);
            clientService.add(newClient);

            clients.add(newClient);
            sortClients();
            table.getSelectionModel().select(newClient);
            showInfo("Added", "Client added with ID " + newId);
        } catch (Exception ex) {
            showError("Add failed", ex.getMessage(), ex);
        }
    }

    private void onUpdate() {
        Client selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Update", "No client selected to update.", null);
            return;
        }
        try {
            int id = selected.getId();
            String name = nameField.getText();
            String email = emailField.getText();
            String phone = phoneField.getText();
            boolean hasGymMembership = gymField.isSelected();

            Client updated = new Client(id, name, email, phone, hasGymMembership);
            clientService.update(updated);

            int index = clients.indexOf(selected);
            if (index >= 0) {
                clients.set(index, updated);
                sortClients();
                table.getSelectionModel().select(updated);
            } else {
                loadData();
            }
            showInfo("Updated", "Client " + id + " updated.");
        } catch (Exception ex) {
            showError("Update failed", ex.getMessage(), ex);
        }
    }

    private void onDelete() {
        Client selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Delete", "No client selected to delete.", null);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete client ID " + selected.getId() + " (" + selected.getName() + ")?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirm deletion");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.YES) return;

        try {
            clientService.delete(selected.getId());
            clients.remove(selected);
            clearForm();
            showInfo("Deleted", "Client deleted.");
        } catch (Exception ex) {
            showError("Delete failed", ex.getMessage(), ex);
        }
    }

    private int nextId() {
        return clientService.getAll()
                .stream()
                .mapToInt(Client::getId)
                .max()
                .orElse(0) + 1;
    }

    private void showError(String title, String message, Exception ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message == null ? (ex == null ? "Unknown error" : ex.toString()) : message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
