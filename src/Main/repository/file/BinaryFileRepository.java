package Main.repository.file;

import Main.domain.Identifiable;
import Main.exceptions.RepositoryException;
import Main.repository.InMemoryRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

public class BinaryFileRepository<ID, T extends Identifiable<ID> & Serializable> extends InMemoryRepository<ID, T> {
    private final Path file;

    public BinaryFileRepository(String filePath) {
        this.file = Path.of(filePath);
        load();
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try (ObjectInputStream objectInputStream = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(file)))) {
            Object readObject = objectInputStream.readObject();
            if (readObject instanceof Collection) {
                @SuppressWarnings("unchecked")
                Collection<T> items = (Collection<T>) readObject;
                items.forEach(item -> storage.put(item.getId(), item));
            }
        } catch (IOException | ClassNotFoundException exception) {
            throw new RepositoryException("Failed to load binary data from " + file, exception);
        }
    }

    private void save() {
        try {
            Files.createDirectories(file.getParent() != null ? file.getParent() : Path.of("."));
            try (ObjectOutputStream objectOutputStream = new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(file)))) {
                objectOutputStream.writeObject(new ArrayList<>(storage.values()));
            }
        } catch (IOException exception) {
            throw new RepositoryException("Failed to save binary data to " + file, exception);
        }
    }

    @Override
    public void add(T entity) {
        super.add(entity);
        save();
    }

    @Override
    public void update(T entity) {
        super.update(entity);
        save();
    }

    @Override
    public Optional<T> delete(ID id) {
        Optional<T> removed = super.delete(id);
        if (removed.isPresent()) save();
        return removed;
    }
}
