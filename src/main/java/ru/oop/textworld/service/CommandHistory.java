package ru.oop.textworld.service;

import ru.oop.textworld.command.Command;
import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.event.GameEventType;
import ru.oop.textworld.exception.GameException;
import ru.oop.textworld.model.GameState;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class CommandHistory {

    private final Deque<Command> history =
            new ArrayDeque<>();

    public List<GameEvent> execute(
            Command command,
            GameState state) {

        if (command == null) {
            throw new IllegalArgumentException(
                    "Команда обязательна"
            );
        }

        // Выполняем команду и получаем события без вывода в консоль
        List<GameEvent> events =
                command.execute(state);

        // В историю попадают только действия, которые можно отменить
        if (command.canUndo()) {
            history.push(command);
        }

        return events;
    }

    public List<GameEvent> undo(GameState state) {

        if (history.isEmpty()) {
            throw new GameException(
                    "Нет действий для отмены"
            );
        }

        // Берём последнюю выполненную команду
        Command command =
                history.pop();

        // Команда сама знает, как вернуть своё изменение
        command.undo(state);

        return List.of(
                new GameEvent(
                        GameEventType.UNDO,
                        "Последнее действие отменено"
                )
        );
    }

    public int size() {
        return history.size();
    }

    public boolean isEmpty() {
        return history.isEmpty();
    }

    public void clear() {
        history.clear();
    }
}