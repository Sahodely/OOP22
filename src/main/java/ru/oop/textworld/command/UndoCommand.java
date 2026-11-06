package ru.oop.textworld.command;

import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.model.GameState;
import ru.oop.textworld.service.CommandHistory;

import java.util.List;

public class UndoCommand implements Command {

    private final CommandHistory history;

    public UndoCommand(CommandHistory history) {

        if (history == null) {
            throw new IllegalArgumentException(
                    "История команд обязательна"
            );
        }

        this.history = history;
    }

    @Override
    public List<GameEvent> execute(GameState state) {

        // Отменяем последнюю изменяющую состояние команду
        return history.undo(state);
    }

    @Override
    public void undo(GameState state) {
        // Саму команду undo повторно не отменяем
    }

    @Override
    public boolean canUndo() {
        return false;
    }
}