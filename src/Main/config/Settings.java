package Main.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class Settings {
    private final Properties properties = new Properties();

    public Settings(Path propertiesPath) {
        load(propertiesPath);
    }

    private void load(Path path) {
        if (path == null || !Files.exists(path)) {
            return;
        }
        try (FileInputStream fileInputStream = new FileInputStream(path.toFile())) {
            properties.load(fileInputStream);
        } catch (IOException ioException) {
            throw new RuntimeException("Could not load properties from " + path, ioException);
        }
    }

    public String getRepositoryType() { return properties.getProperty("Repository", "text").trim().toLowerCase(); }

    public String getClientsPath() {
        String clientsPath = properties.getProperty("Clients");
        return clientsPath != null ? clientsPath : "data/clients.txt";
    }

    public String getSessionsPath() {
        String sessionsPath = properties.getProperty("Sessions");
        return sessionsPath != null ? sessionsPath : "data/sessions.txt";
    }

    public String getDatabasePath() {
        String databasePath = properties.getProperty("DatabaseURL");
        return databasePath != null ? databasePath : "jdbc:sqlserver://localhost:1433;databaseName=Gym;encrypt=true;trustServerCertificate=true";
    }
}
