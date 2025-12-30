package Main.repository.file;

import Main.domain.Identifiable;
import Main.exceptions.RepositoryException;
import Main.repository.InMemoryRepository;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;

public abstract class TextFileRepository<ID, T extends Identifiable<ID>> extends InMemoryRepository<ID, T> {
    private final Path file;

    protected TextFileRepository(String filePath) {
        this.file = Path.of(filePath);
        load();
    }

    protected abstract T parseLine(String line);
    protected abstract String formatLine(T entity);

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
            lines.map(String::trim)
                 .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                 .map(this::parseLine)
                 .forEach(entity -> storage.put(entity.getId(), entity));
        } catch (IOException e) {
            throw new RepositoryException("Failed to load text data from " + file, e);
        }
    }

    private void saveAll() {
        try {
            Optional.ofNullable(file.getParent())
                    .ifPresent(parent -> {
                        try {
                            Files.createDirectories(parent);
                        } catch (IOException e) {
                            throw new RepositoryException("Failed to create directory", e);
                        }
                    });

            try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                storage.values().stream()
                       .map(this::formatLine)
                       .forEach(line -> {
                           try {
                               writer.write(line);
                               writer.newLine();
                           } catch (IOException e) {
                               throw new RepositoryException("Failed to write line", e);
                           }
                       });
            }
        } catch (IOException ioException) {
            throw new RepositoryException("Failed to save text data to " + file, ioException);
        }
    }

    @Override
    public void add(T entity) {
        super.add(entity);
        saveAll();
    }

    @Override
    public void update(T entity) {
        super.update(entity);
        saveAll();
    }

    @Override
    public Optional<T> delete(ID id) {
        Optional<T> removed = super.delete(id);
        removed.ifPresent(_ -> saveAll());
        return removed;
    }
}