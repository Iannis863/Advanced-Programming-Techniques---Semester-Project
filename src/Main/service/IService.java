package Main.service;

import Main.filter.AbstractFilter;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface IService<T> {
    Collection<T> getAll();
    Optional<T> getById(int id);
    void add(T entity);
    void update(T entity);
    Optional<T> delete(int id);
    List<T> filter(AbstractFilter<T> filter);
}
