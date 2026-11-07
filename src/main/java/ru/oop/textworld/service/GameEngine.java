package ru.oop.textworld.service;

import ru.oop.textworld.command.Command;
import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.exception.GameException;
import ru.oop.textworld.model.GameState;

import java.util.ArrayList;
import java.util.List;

public class GameEngine {

    private final CommandHistory commandHistory;
    private final TriggerService triggerService;

    public GameEngine(CommandHistory commandHistory) {

        if (commandHistory == null) {
            throw new IllegalArgumentException(
                    "История команд обязательна"
            );
        }

        this.commandHistory = commandHistory;
        this.triggerService =
                new TriggerService();
    }

    public List<GameEvent> execute(
            Command command,
            GameState state) {

        if (state.isFinished()) {
            throw new GameException(
                    "Игра уже завершена"
            );
        }

        // Сначала выполняем команду игрока
        List<GameEvent> result =
                new ArrayList<>(
                        commandHistory.execute(
                                command,
                                state
                        )
                );

        // Затем проверяем, не выполнились ли условия триггеров
        result.addAll(
                triggerService.checkTriggers(state)
        );

        return List.copyOf(result);
    }

    public CommandHistory getCommandHistory() {
        return commandHistory;
    }
}