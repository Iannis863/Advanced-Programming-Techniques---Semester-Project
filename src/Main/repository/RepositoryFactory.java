package Main.repository;

import Main.config.Settings;
import Main.domain.Client;
import Main.domain.Session;
import Main.repository.database.ClientDataBaseRepository;
import Main.repository.database.SessionDataBaseRepository;
import Main.repository.file.BinaryFileRepository;
import Main.repository.file.TextClientRepository;
import Main.repository.file.TextSessionRepository;

import java.util.Map;
import java.util.function.Function;

public class RepositoryFactory {
    private final Settings settings;
    private final Map<String, Function<String, IRepository<Integer, Client>>> clientRepositoryFactories;
    private final Map<String, Function<String, IRepository<Integer, Session>>> sessionRepositoryFactories;

    public RepositoryFactory(Settings settings) {
        this.settings = settings;
        this.clientRepositoryFactories = Map.of(
            "binary", BinaryFileRepository::new,
            "text", TextClientRepository::new,
            "database", ClientDataBaseRepository::new
        );
        this.sessionRepositoryFactories = Map.of(
            "binary", BinaryFileRepository::new,
            "text", TextSessionRepository::new,
            "database", SessionDataBaseRepository::new
        );
    }

    public IRepository<Integer, Client> createClientRepository() {
        return createRepository(
            settings.getRepositoryType(),
            clientRepositoryFactories,
            settings::getClientsPath,
            settings::getDatabasePath
        );
    }

    public IRepository<Integer, Session> createSessionRepository() {
        return createRepository(
            settings.getRepositoryType(),
            sessionRepositoryFactories,
            settings::getSessionsPath,
            settings::getDatabasePath
        );
    }

    private <T> T createRepository(String type, Map<String, Function<String, T>> factories, java.util.function.Supplier<String> filePathSupplier, java.util.function.Supplier<String> databasePathSupplier) {
        String path = "database".equals(type) ? databasePathSupplier.get() : filePathSupplier.get();
        return java.util.Optional.ofNullable(factories.get(type))
                .map(factory -> factory.apply(path))
                .orElseThrow(() -> new IllegalStateException("Unexpected repository type: " + type));
    }
}