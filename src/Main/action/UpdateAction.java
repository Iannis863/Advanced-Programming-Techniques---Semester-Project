package Main.action;

import Main.domain.Identifiable;
import Main.repository.IRepository;

public class UpdateAction<ID, T extends Identifiable<ID>> implements Action {
    private final IRepository<ID, T> repository;
    private final T oldEntity;
    private final T newEntity;

    public UpdateAction(IRepository<ID, T> repository, T oldEntity, T newEntity) {
        this.repository = repository;
        this.oldEntity = oldEntity;
        this.newEntity = newEntity;
    }

    @Override
    public void execute() {
        repository.update(newEntity);
    }

    @Override
    public void undo() {
        repository.update(oldEntity);
    }

    @Override
    public void redo() {
        execute();
    }
}
