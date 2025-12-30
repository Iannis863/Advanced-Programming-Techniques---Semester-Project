package Main.repository;

import Main.domain.Identifiable;
import java.util.Collection;
import java.util.Optional;

public interface IRepository<ID, T extends Identifiable<ID>> {
    Optional<T> findById(ID id);
    Collection<T> findAll();
    void add(T entity);
    void update(T entity);
    Optional<T> delete(ID id);
    int size();
}
