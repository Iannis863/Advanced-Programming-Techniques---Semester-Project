package Main.action;

import Main.domain.Identifiable;
import Main.repository.IRepository;

public class DeleteAction<ID, T extends Identifiable<ID>> implements Action {
    private final IRepository<ID, T> repository;
    private final T entity;

    public DeleteAction(IRepository<ID, T> repository, T entity) {
        this.repository = repository;
        this.entity = entity;
    }

    @Override
    public void execute() {
        repository.delete(entity.getId());
    }

    @Override
    public void undo() {
        repository.add(entity);
    }

    @Override
    public void redo() {
        execute();
    }
}
