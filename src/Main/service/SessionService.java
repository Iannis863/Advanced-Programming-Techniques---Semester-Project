package Main.service;

import Main.domain.Session;
import Main.filter.AbstractFilter;
import Main.repository.FilteredRepository;
import Main.repository.IRepository;
import Main.validation.Validator;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class SessionService implements IService<Session>{
    private final IRepository<Integer, Session> repository;
    private final FilteredRepository<Integer, Session> filteredRepository;
    private final Validator<Session> validator;

    public SessionService(IRepository<Integer, Session> repository, Validator<Session> validator) {
        this.repository = repository;
        this.filteredRepository = new FilteredRepository<>(repository);
        this.validator = validator;
    }

    public Collection<Session> getAll() { return repository.findAll(); }

    public Optional<Session> getById(int id) { return repository.findById(id); }

    public void add(Session session) {
        validator.validate(session);
        repository.add(new Session(session.getId(), session.getClientId(), session.getDateTime(), session.getDescription()));
    }

    public void update(Session session) {
        validator.validate(session);
        repository.update(new Session(session.getId(), session.getClientId(), session.getDateTime(), session.getDescription()));
    }

    public Optional<Session> delete(int id) { return repository.delete(id); }

    public List<Session> filter(AbstractFilter<Session> filter) { return filteredRepository.filter(filter); }
}
