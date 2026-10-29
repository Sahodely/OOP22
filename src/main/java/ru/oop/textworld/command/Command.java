package ru.oop.textworld.command;

import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.model.GameState;

import java.util.List;

public interface Command {

    List<GameEvent> execute(GameState state);

    void undo(GameState state);

    boolean canUndo();
}