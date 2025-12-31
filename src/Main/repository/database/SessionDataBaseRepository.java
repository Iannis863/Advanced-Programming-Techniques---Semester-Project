package Main.repository.database;

import Main.domain.Session;
import Main.exceptions.RepositoryException;
import Main.repository.IRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Optional;

public class SessionDataBaseRepository implements IRepository<Integer, Session> {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private final String dataBaseURL;

    public SessionDataBaseRepository(String dataBaseURL) {
        this.dataBaseURL = dataBaseURL;
        createTable();
    }

    private Connection openConnection() {
        try {
            Class.forName("org.sqlite.JDBC");
            return DriverManager.getConnection(dataBaseURL);
        } catch (Exception e) {
            throw new RepositoryException("Error connecting to database", e);
        }
    }

    private void createTable() {
        try (Connection connection = openConnection(); Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                "CREATE TABLE IF NOT EXISTS Sessions (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  clientId INTEGER NOT NULL," +
                "  dateTime TEXT NOT NULL," +
                "  description TEXT NOT NULL," +
                "  FOREIGN KEY (clientId) REFERENCES Clients(id)" +
                ")"
            );
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS IX_Sessions_clientId ON Sessions(clientId)");
        } catch (Exception e) {
            throw new RepositoryException("Error creating Sessions table", e);
        }
    }

    @Override
    public Optional<Session> findById(Integer id) {
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement("SELECT * FROM Sessions WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Session session = new Session(
                        resultSet.getInt("id"),
                        resultSet.getInt("clientId"),
                        LocalDateTime.parse(resultSet.getString("dateTime"), DATE_TIME_FORMATTER),
                        resultSet.getString("description")
                    );
                    return Optional.of(session);
                } else {
                    return Optional.empty();
                }
            }
        } catch (Exception e) {
            throw new RepositoryException("Error finding session by id" + id, e);
        }
    }

    @Override
    public Collection<Session> findAll() {
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement("SELECT * FROM Sessions")) {
            try (ResultSet resultSet = statement.executeQuery()) {
                Collection<Session> sessions = new java.util.ArrayList<>();
                while (resultSet.next()) {
                    Session session = new Session(
                        resultSet.getInt("id"),
                        resultSet.getInt("clientId"),
                        LocalDateTime.parse(resultSet.getString("dateTime"), DATE_TIME_FORMATTER),
                        resultSet.getString("description")
                    );
                    sessions.add(session);
                }
                return sessions;
            }
        } catch (Exception e) {
            throw new RepositoryException("Error retrieving all sessions", e);
        }
    }

    @Override
    public void add(Session session) {
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement("INSERT INTO Sessions (id, clientId, dateTime, description) VALUES (?, ?, ?, ?)")) {
            if (session.getId() != null) {
                statement.setInt(1, session.getId());
            } else {
                statement.setNull(1, Types.INTEGER);
            }
            statement.setInt(2, session.getClientId());
            statement.setString(3, DATE_TIME_FORMATTER.format(session.getDateTime()));
            statement.setString(4, session.getDescription());
            statement.executeUpdate();
        } catch (Exception e) {
            throw new RepositoryException("Error adding session", e);
        }
    }

    @Override
    public void update(Session session) {
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement("UPDATE Sessions SET clientId = ?, dateTime = ?, description = ? WHERE id = ?")) {
            statement.setInt(1, session.getClientId());
            statement.setString(2, DATE_TIME_FORMATTER.format(session.getDateTime()));
            statement.setString(3, session.getDescription());
            statement.setInt(4, session.getId());
            statement.executeUpdate();
        } catch (Exception e) {
            throw new RepositoryException("Error updating session", e);
        }
    }

    @Override
    public Optional<Session> delete(Integer id) {
        try (Connection connection = openConnection()) {
            Optional<Session> sessionToDelete = findById(id);
            if (sessionToDelete.isEmpty()) {
                return Optional.empty();
            }
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM Sessions WHERE id = ?")) {
                statement.setInt(1, id);
                statement.executeUpdate();
            }
            return sessionToDelete;
        } catch (Exception e) {
            throw new RepositoryException("Error deleting session", e);
        }
    }

    @Override
    public int size() {
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM Sessions")) {
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        } catch (Exception e) {
            throw new RepositoryException("Error counting sessions", e);
        }
    }
}
