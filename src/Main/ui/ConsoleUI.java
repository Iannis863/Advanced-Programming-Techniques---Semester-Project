package Main.ui;

import Main.constants.ClientMenuConstants;
import Main.constants.MainMenuConstants;
import Main.constants.SessionMenuConstants;
import Main.constants.ReportsMenuConstants;
import Main.domain.Client;
import Main.domain.Session;
import Main.exceptions.RepositoryException;
import Main.exceptions.ValidationException;
import Main.filter.client.ClientEmailDomainFilter;
import Main.filter.client.ClientNameContainsFilter;
import Main.filter.session.SessionByClientIdFilter;
import Main.filter.session.SessionByDateRangeFilter;
import Main.service.ClientService;
import Main.service.ReportService;
import Main.service.SessionService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;
import static Main.constants.MainMenuConstants.*;
import static Main.constants.ClientMenuConstants.*;
import static Main.constants.SessionMenuConstants.*;
import static Main.constants.ReportsMenuConstants.*;

public class ConsoleUI {
    private final ClientService clientService;
    private final SessionService sessionService;
    private final ReportService reportService;

    public ConsoleUI(ClientService clientService, SessionService sessionService) {
        this.clientService = clientService;
        this.sessionService = sessionService;
        this.reportService = new ReportService(clientService, sessionService);
    }

    public void run() {
        Scanner scanner = new Scanner(System.in);
        boolean isRunning = true;
        while (isRunning) {
            printMainMenu();
            System.out.print("Choose an option: ");
            String choiceString = scanner.nextLine().trim();
            int choiceInt = Integer.parseInt(choiceString);
            MainMenuConstants choiceConstant = MainMenuConstants.getConstant(choiceInt);
            try {
                switch (choiceConstant) {
                    case CLIENT:
                        runClientsMenu(scanner);
                        break;
                    case SESSION:
                        runSessionsMenu(scanner);
                        break;
                    case REPORTS:
                        runReportsMenu(scanner);
                        break;
                    case UNDO:
                        clientService.undo();
                        System.out.println("Undo performed.");
                        break;
                    case REDO:
                        clientService.redo();
                        System.out.println("Redo performed.");
                        break;
                    case EXIT:
                        isRunning = false;
                        System.out.println("Exiting. Goodbye!");
                        break;
                    case null:
                        break;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            } catch (ValidationException | RepositoryException exception) {
                System.out.println("Error: " + exception.getMessage());
            } catch (IllegalArgumentException exception) {
                System.out.println("Input error: " + exception.getMessage());
            } catch (Exception exception) {
                System.out.println("Unexpected error: " + exception.getMessage());
            }
            System.out.println();
        }
    }

    private void printMainMenu() {
        System.out.println("=== Gym Management ===");
        System.out.println(CLIENT.value() + ". Clients");
        System.out.println(SESSION.value() + ". Sessions");
        System.out.println(REPORTS.value() + ". Reports");
        System.out.println(UNDO.value() + ". Undo");
        System.out.println(REDO.value() + ". Redo");
        System.out.println(MainMenuConstants.EXIT.value() + ". Exit");
    }

    private void runClientsMenu(Scanner scanner) {
        boolean backOptionSelected = false;
        while (!backOptionSelected) {
            printClientsMenu();
            System.out.print("Choose: ");
            String choiceString = scanner.nextLine().trim();
            int choiceInt = Integer.parseInt(choiceString);
            ClientMenuConstants choiceConstant = ClientMenuConstants.getConstant(choiceInt);
            switch (choiceConstant) {
                case PRINT_CLIENT:
                    listClients();
                    break;
                case ADD_CLIENT:
                    addClient(scanner);
                    break;
                case UPDATE_CLIENT:
                    updateClient(scanner);
                    break;
                case DELETE_CLIENT:
                    deleteClient(scanner);
                    break;
                case FIND_CLIENT:
                    findClient(scanner);
                    break;
                case FILTER_BY_NAME:
                    filterClientsByName(scanner);
                    break;
                case FILTER_BY_DOMAIN:
                    filterClientsByDomain(scanner);
                    break;
                case EXIT:
                    backOptionSelected = true;
                    break;
                case null:
                    break;
            }
            System.out.println();
        }
    }

    private void printClientsMenu() {
        System.out.println("--- Client Management ---");
        System.out.println(PRINT_CLIENT.value() + ". List all clients");
        System.out.println(ADD_CLIENT.value() + ". Add a client");
        System.out.println(UPDATE_CLIENT.value() + ". Update a client");
        System.out.println(DELETE_CLIENT.value() + ". Delete a client");
        System.out.println(FIND_CLIENT.value() + ". Find client by ID");
        System.out.println(FILTER_BY_NAME.value() + ". Filter by name");
        System.out.println(FILTER_BY_DOMAIN.value() + ". Filter by email domain");
        System.out.println(ClientMenuConstants.EXIT.value() + ". Back");
    }

    private void listClients() {
        if (clientService.getAll().isEmpty()) {
            System.out.println("No clients available.");
            return;
        }
        clientService.getAll().forEach(System.out::println);
    }

    private void addClient(Scanner scanner) {
        int id = readInt(scanner, "ID: ");
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Has gym membership? (y/n): ");
        String hasMembershipString = scanner.nextLine().trim();
        boolean hasGymMembership = hasMembershipString.equalsIgnoreCase("y");
        clientService.add(new Client(id, name, email, phone, hasGymMembership));
        System.out.println("Client added.");
    }

    private void updateClient(Scanner scanner) {
        int id = readInt(scanner, "ID of client to update: ");
        System.out.print("New name: ");
        String name = scanner.nextLine().trim();
        System.out.print("New email: ");
        String email = scanner.nextLine().trim();
        System.out.print("New phone: ");
        String phone = scanner.nextLine().trim();
        String hasMembershipString = scanner.nextLine().trim();
        boolean hasGymMembership = hasMembershipString.equalsIgnoreCase("y");
        clientService.update(new Client(id, name, email, phone, hasGymMembership));
        System.out.println("Client updated.");
    }

    private void deleteClient(Scanner scanner) {
        int id = readInt(scanner, "ID of client to delete: ");
        boolean removed = clientService.delete(id).isPresent();
        System.out.println(removed ? "Client deleted." : "Client not found.");
    }

    private void findClient(Scanner scanner) {
        int id = readInt(scanner, "ID to find: ");
        clientService.getById(id)
                .ifPresentOrElse(System.out::println, () -> System.out.println("Client not found."));
    }

    private void filterClientsByName(Scanner scanner) {
        System.out.print("Name contains: ");
        String fragment = scanner.nextLine().trim();
        List<Client> result = clientService.filter(new ClientNameContainsFilter(fragment));
        result.forEach(System.out::println);
        if (result.isEmpty()) System.out.println("No matches.");
    }

    private void filterClientsByDomain(Scanner scanner) {
        System.out.print("Email Main.domain (e.g., example.com): ");
        String domain = scanner.nextLine().trim();
        List<Client> result = clientService.filter(new ClientEmailDomainFilter(domain));
        result.forEach(System.out::println);
        if (result.isEmpty()) System.out.println("No matches.");
    }

    private void runSessionsMenu(Scanner scanner) {
        boolean backOptionSelected = false;
        while (!backOptionSelected) {
            printSessionsMenu();
            System.out.print("Choose: ");
            String choiceString = scanner.nextLine().trim();
            int choiceInt = Integer.parseInt(choiceString);
            SessionMenuConstants choiceConstant = SessionMenuConstants.getConstant(choiceInt);
            switch (choiceConstant) {
                case PRINT_SESSION:
                    listSessions();
                    break;
                case ADD_SESSION:
                    addSession(scanner);
                    break;
                case UPDATE_SESSION:
                    updateSession(scanner);
                    break;
                case DELETE_SESSION:
                    deleteSession(scanner);
                    break;
                case FIND_SESSION:
                    findSession(scanner);
                    break;
                case FILTER_BY_CLIENT_ID:
                    filterSessionsByClientId(scanner);
                    break;
                case FILTER_BY_DATE_RANGE:
                    filterSessionsByDateRange(scanner);
                    break;
                case EXIT:
                    backOptionSelected = true;
                    break;
                case null:
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
            System.out.println();
        }
    }

    private void printSessionsMenu() {
        System.out.println("--- Session Management ---");
        System.out.println(PRINT_SESSION.value() + ". List all sessions");
        System.out.println(ADD_SESSION.value() + ". Add a session");
        System.out.println(UPDATE_SESSION.value() + ". Update a session");
        System.out.println(DELETE_SESSION.value() + ". Delete a session");
        System.out.println(FIND_SESSION.value() + ". Find session by ID");
        System.out.println(FILTER_BY_CLIENT_ID.value() + ". Filter by client ID");
        System.out.println(FILTER_BY_DATE_RANGE.value() + ". Filter by date range");
        System.out.println(SessionMenuConstants.EXIT.value() + ". Back");
    }

    private void listSessions() {
        if (sessionService.getAll().isEmpty()) {
            System.out.println("No sessions available.");
            return;
        }
        sessionService.getAll().forEach(System.out::println);
    }

    private void addSession(Scanner scanner) {
        int id = readInt(scanner, "ID: ");
        int clientId = readInt(scanner, "Client ID: ");
        LocalDateTime dt = readDateTime(scanner, "DateTime (yyyy-MM-dd HH:mm): ");
        System.out.print("Description: ");
        String desc = scanner.nextLine().trim();
        sessionService.add(new Session(id, clientId, dt, desc));
        System.out.println("Session added.");
    }

    private void updateSession(Scanner scanner) {
        int id = readInt(scanner, "ID of session to update: ");
        int clientId = readInt(scanner, "New Client ID: ");
        LocalDateTime dateTime = readDateTime(scanner, "New DateTime (yyyy-MM-dd HH:mm): ");
        System.out.print("New Description: ");
        String desc = scanner.nextLine().trim();
        sessionService.update(new Session(id, clientId, dateTime, desc));
        System.out.println("Session updated.");
    }

    private void deleteSession(Scanner scanner) {
        int id = readInt(scanner, "ID of session to delete: ");
        boolean removed = sessionService.delete(id).isPresent();
        System.out.println(removed ? "Session deleted." : "Session not found.");
    }

    private void findSession(Scanner scanner) {
        int id = readInt(scanner, "ID to find: ");
        sessionService.getById(id)
                .ifPresentOrElse(System.out::println, () -> System.out.println("Session not found."));
    }

    private void filterSessionsByClientId(Scanner scanner) {
        int clientId = readInt(scanner, "Client ID: ");
        sessionService.filter(new SessionByClientIdFilter(clientId))
                .forEach(System.out::println);
    }

    private void filterSessionsByDateRange(Scanner scanner) {
        System.out.print("From (yyyy-MM-dd HH:mm or empty): ");
        String startDateString = scanner.nextLine().trim();
        System.out.print("To (yyyy-MM-dd HH:mm or empty): ");
        String endDateString = scanner.nextLine().trim();
        LocalDateTime startDate = startDateString.isEmpty() ? null : parseDateTime(startDateString);
        LocalDateTime endDate = endDateString.isEmpty() ? null : parseDateTime(endDateString);
        sessionService.filter(new SessionByDateRangeFilter(startDate, endDate))
                .forEach(System.out::println);
    }

    private int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private LocalDateTime readDateTime(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return parseDateTime(line);
            } catch (Exception exception) {
                System.out.println("Please use format yyyy-MM-dd HH:mm");
            }
        }
    }

    private LocalDateTime parseDateTime(String line) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return LocalDateTime.parse(line, dateTimeFormatter);
    }

    private void runReportsMenu(Scanner scanner) {
        boolean backOptionSelected = false;
        while (!backOptionSelected) {
            printReportsMenu();
            System.out.print("Choose: ");
            String choiceString = scanner.nextLine().trim();
            int choiceInt = Integer.parseInt(choiceString);
            ReportsMenuConstants choiceConstant = ReportsMenuConstants.getConstant(choiceInt);
            switch (choiceConstant) {
                case SESSIONS_PER_CLIENT:
                    System.out.println("Sessions per client");
                    reportService.sessionsPerClient()
                            .forEach((client, count) -> System.out.println(client.getName() + ": " + count));
                    break;
                case CLIENTS_WITH_MORE_THAN_N_SESSIONS:
                    int n = readInt(scanner, "N = ");
                    System.out.println("Clients with more than " + n + " sessions");
                    reportService.clientsWithMoreThanNSessions(n)
                            .forEach((client) -> System.out.println(client.getName()));
                    break;
                case CLIENTS_WITH_NO_SESSIONS:
                    System.out.println("Clients with no sessions");
                    reportService.clientsWithNoSessions()
                            .forEach(client -> System.out.println(client.getName()));
                    break;
                case LATEST_SESSION_PER_CLIENT:
                    System.out.println("Latest session per client");
                    reportService.latestSessionPerClient()
                            .forEach((client, session) -> {
                                String sessionInfo = session.map(Session::getDescription).orElse("Missing session");
                                System.out.println(client.getName() + ": " + sessionInfo);
                            });
                    break;
                case AVERAGE_SESSIONS_PER_CLIENT:
                    System.out.println("Average sessions per client: " + reportService.averageSessionsPerClient());
                    break;
                case EXIT:
                    backOptionSelected = true;
                    break;
                case null:
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
            System.out.println();
        }
    }

    private void printReportsMenu(){
        System.out.println("--- Reports ---");
        System.out.println(SESSIONS_PER_CLIENT.value() + ". Sessions per client");
        System.out.println(CLIENTS_WITH_MORE_THAN_N_SESSIONS.value() + ". Clients with more than N sessions");
        System.out.println(CLIENTS_WITH_NO_SESSIONS.value() + ". Clients with no sessions");
        System.out.println(LATEST_SESSION_PER_CLIENT.value() + ". Latest session per client");
        System.out.println(AVERAGE_SESSIONS_PER_CLIENT.value() + ". Average sessions per client");
        System.out.println(ReportsMenuConstants.EXIT.value() + ". Back");
    }
}
