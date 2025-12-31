package Main.repository.database;

import Main.domain.Client;
import Main.exceptions.RepositoryException;
import Main.repository.IRepository;

import java.sql.*;
import java.util.Collection;
import java.util.Optional;

public class ClientDataBaseRepository implements IRepository<Integer, Client> {
    private final String dataBaseURL;

    public ClientDataBaseRepository(String dataBaseURL) {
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
                "CREATE TABLE IF NOT EXISTS Clients (" +
                "  id INTEGER PRIMARY KEY," +
                "  name TEXT NOT NULL," +
                "  email TEXT NOT NULL," +
                "  phone TEXT NOT NULL," +
                "hasGymMembership BOOLEAN NOT NULL DEFAULT 0," +
                "  UNIQUE(email)" +
                ")"
            );
        } catch (Exception e) {
            throw new RepositoryException("Error creating Clients table", e);
        }
    }

    @Override
    public Optional<Client> findById(Integer id) {
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement("SELECT * FROM Clients WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Client client = new Client(
                        resultSet.getInt("id"),
                        resultSet.getString("name"),
                        resultSet.getString("email"),
                        resultSet.getString("phone"),
                        resultSet.getBoolean("hasGymMembership")
                    );
                    return Optional.of(client);
                } else {
                    return Optional.empty();
                }
            }
        } catch (Exception e) {
            throw new RepositoryException("Error finding client by id" + id, e);
        }
    }

    @Override
    public Collection<Client> findAll() {
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement("SELECT * FROM Clients")) {
            try (ResultSet resultSet = statement.executeQuery()) {
                Collection<Client> clients = new java.util.ArrayList<>();
                while (resultSet.next()) {
                    Client client = new Client(
                        resultSet.getInt("id"),
                        resultSet.getString("name"),
                        resultSet.getString("email"),
                        resultSet.getString("phone"),
                        resultSet.getBoolean("hasGymMembership")
                    );
                    clients.add(client);
                }
                return clients;
            }
        } catch (Exception e) {
            throw new RepositoryException("Error retrieving all clients", e);
        }
    }

    @Override
    public void add(Client client) {
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement("INSERT INTO Clients (id, name, email, phone, hasGymMembership) VALUES (?, ?, ?, ?, ?)")) {
            if (client.getId() != null) {
                statement.setInt(1, client.getId());
            } else {
                statement.setNull(1, Types.INTEGER);
            }
            statement.setString(2, client.getName());
            statement.setString(3, client.getEmail());
            statement.setString(4, client.getPhone());
            statement.setBoolean(5, client.hasGymMembership());
            statement.executeUpdate();
        } catch (Exception e) {
            throw new RepositoryException("Error adding client", e);
        }
    }

    @Override
    public void update(Client client) {
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement("UPDATE Clients SET name = ?, email = ?, phone = ?, hasGymMembership = ? WHERE id = ?")) {
            statement.setString(1, client.getName());
            statement.setString(2, client.getEmail());
            statement.setString(3, client.getPhone());
            statement.setBoolean(4, client.hasGymMembership());
            statement.setInt(5, client.getId());
            statement.executeUpdate();
        } catch (Exception e) {
            throw new RepositoryException("Error updating client", e);
        }
    }

    @Override
    public Optional<Client> delete(Integer id) {
        try (Connection connection = openConnection()) {
            Optional<Client> clientToDelete = findById(id);
            if (clientToDelete.isEmpty()) {
                return Optional.empty();
            }
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM Clients WHERE id = ?")) {
                statement.setInt(1, id);
                statement.executeUpdate();
            }
            return clientToDelete;
        } catch (Exception e) {
            throw new RepositoryException("Error deleting client", e);
        }
    }

    @Override
    public int size() {
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM Clients")) {
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        } catch (Exception e) {
            throw new RepositoryException("Error counting clients", e);
        }
    }

    public synchronized void updateBatch(Collection<Client> clients) {
        String sql = "UPDATE Clients SET hasGymMembership = ? WHERE id = ?";
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (Client client : clients) {
                    statement.setBoolean(1, client.hasGymMembership());
                    statement.setInt(2, client.getId());
                    statement.addBatch();
                }
                statement.executeBatch();
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw new RepositoryException("Batch update failed", e);
            }
        } catch (Exception e) {
            throw new RepositoryException("Database error during batch update", e);
        }
    }
}
