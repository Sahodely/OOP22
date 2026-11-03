package ru.oop.textworld.command;

import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.event.GameEventType;
import ru.oop.textworld.model.GameState;

import java.util.List;
import java.util.stream.Collectors;

public class InventoryCommand implements Command {

    @Override
    public List<GameEvent> execute(GameState state) {

        // Получаем уже отсортированный инвентарь игрока
        String items =
                state.getPlayer()
                        .getSortedInventory()
                        .stream()
                        .map(item -> item.getName())
                        .collect(Collectors.joining(", "));

        if (items.isEmpty()) {
            items = "пусто";
        }

        return List.of(
                new GameEvent(
                        GameEventType.INVENTORY,
                        "Инвентарь: " + items
                )
        );
    }

    @Override
    public void undo(GameState state) {
        // Просмотр инвентаря не меняет состояние
    }

    @Override
    public boolean canUndo() {
        return false;
    }
}