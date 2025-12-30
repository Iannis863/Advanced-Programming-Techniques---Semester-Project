package Main.repository;

import Main.domain.Identifiable;
import Main.filter.AbstractFilter;
import java.util.ArrayList;
import java.util.List;

public class FilteredRepository<ID, T extends Identifiable<ID>> extends InMemoryRepository<ID, T> {
    public FilteredRepository(IRepository<ID, T> repository) {
        for (T item : repository.findAll()) {
            this.storage.put(item.getId(), item);
        }
    }

    public List<T> filter(AbstractFilter<T> filter) {
        List<T> result = new ArrayList<>();
        for (T item : storage.values()) {
            if (filter.test(item)) {
                result.add(item);
            }
        }
        return result;
    }
}
