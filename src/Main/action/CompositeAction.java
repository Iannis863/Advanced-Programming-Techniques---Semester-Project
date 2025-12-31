package Main.action;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

public class CompositeAction implements Action {
    private final List<Action> actions = new ArrayList<>();

    public void addCommand(Action action) {
        actions.add(action);
    }

    @Override
    public void execute() {
        for (Action action : actions) {
            action.execute();
        }
    }

    @Override
    public void undo() {
        ListIterator<Action> iterator = actions.listIterator(actions.size());
        while (iterator.hasPrevious()) {
            iterator.previous().undo();
        }
    }

    @Override
    public void redo() {
        for (Action action : actions) {
            action.redo();
        }
    }
}
