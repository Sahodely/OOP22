package ru.oop.textworld.command;

import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.event.GameEventType;
import ru.oop.textworld.exception.GameException;
import ru.oop.textworld.model.GameState;
import ru.oop.textworld.model.Room;

import java.util.List;
import java.util.stream.Collectors;

public class LookCommand implements Command {

    @Override
    public List<GameEvent> execute(GameState state) {

        Room room = state.getCurrentRoom();

        if (room == null) {
            throw new GameException(
                    "Текущая комната игрока не найдена"
            );
        }

        // Формируем список предметов комнаты через Stream API
        String items = room.getItems()
                .stream()
                .map(item -> item.getName())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.joining(", "));

        if (items.isEmpty()) {
            items = "нет";
        }

        String message =
                room.getName()
                        + ". "
                        + room.getDescription()
                        + ". Предметы: "
                        + items;

        return List.of(
                new GameEvent(
                        GameEventType.LOOK,
                        message
                )
        );
    }

    @Override
    public void undo(GameState state) {
        // Команда ничего не изменяет
    }

    @Override
    public boolean canUndo() {
        return false;
    }
}