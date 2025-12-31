package Main.service;

import Main.action.*;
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
    private final UndoService undoService;

    public SessionService(IRepository<Integer, Session> repository, Validator<Session> validator, UndoService undoService) {
        this.repository = repository;
        this.filteredRepository = new FilteredRepository<>(repository);
        this.validator = validator;
        this.undoService = undoService;
    }

    public Collection<Session> getAll() { return repository.findAll(); }

    public Optional<Session> getById(int id) { return repository.findById(id); }

    public void add(Session session) {
        validator.validate(session);
        Action action = new AddAction<>(repository, session);
        undoService.executeAction(action);
    }

    public void update(Session session) {
        validator.validate(session);
        Optional<Session> oldSession = repository.findById(session.getId());
        if (oldSession.isPresent()) {
            Action action = new UpdateAction<>(repository, oldSession.get(), session);
            undoService.executeAction(action);
        }
    }

    public Optional<Session> delete(int id) {
        Optional<Session> sessionToDelete = repository.findById(id);
        if (sessionToDelete.isPresent()) {
            Action action = new DeleteAction<>(repository, sessionToDelete.get());
            undoService.executeAction(action);
            return sessionToDelete;
        }
        return Optional.empty();
    }

    public void undo() {
        undoService.undo();
    }

    public void redo() {
        undoService.redo();
    }

    public List<Session> filter(AbstractFilter<Session> filter) { return filteredRepository.filter(filter); }
}
