package Main.repository;

import Main.domain.Identifiable;
import java.util.*;

public class InMemoryRepository<ID, T extends Identifiable<ID>> implements IRepository<ID, T> {
    protected final Map<ID, T> storage = new HashMap<>();

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Collection<T> findAll() {
        return Collections.unmodifiableCollection(storage.values());
    }

    @Override
    public void add(T entity) {
        ID id = entity.getId();
        if (storage.containsKey(id)) {
            throw new IllegalArgumentException("Entity with id " + id + " already exists");
        }
        storage.put(id, entity);
    }

    @Override
    public void update(T entity) {
        ID id = entity.getId();
        if (!storage.containsKey(id)) {
            throw new NoSuchElementException("Entity with id " + id + " does not exist");
        }
        storage.put(id, entity);
    }

    @Override
    public Optional<T> delete(ID id) {
        return Optional.ofNullable(storage.remove(id));
    }

    @Override
    public int size() {
        return storage.size();
    }
}
