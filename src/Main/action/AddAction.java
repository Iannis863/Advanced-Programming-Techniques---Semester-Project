package Main.action;

import Main.domain.Identifiable;
import Main.repository.IRepository;

public class AddAction<ID, T extends Identifiable<ID>> implements Action {
    private final IRepository<ID, T> repository;
    private final T entity;

    public AddAction(IRepository<ID, T> repository, T entity) {
        this.repository = repository;
        this.entity = entity;
    }

    @Override
    public void execute() {
        repository.add(entity);
    }

    @Override
    public void undo() {
        repository.delete(entity.getId());
    }

    @Override
    public void redo() {
        execute();
    }
}
