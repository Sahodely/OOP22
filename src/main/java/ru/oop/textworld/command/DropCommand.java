package ru.oop.textworld.command;

import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.event.GameEventType;
import ru.oop.textworld.exception.GameException;
import ru.oop.textworld.model.GameState;
import ru.oop.textworld.model.Item;
import ru.oop.textworld.model.Room;

import java.util.List;

public class DropCommand implements Command {

    private final String itemName;

    private Item droppedItem;
    private String roomId;
    private boolean executed;

    public DropCommand(String itemName) {

        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException(
                    "Название предмета обязательно"
            );
        }

        this.itemName = itemName.trim();
    }

    @Override
    public List<GameEvent> execute(GameState state) {

        Room room = state.getCurrentRoom();

        if (room == null) {
            throw new GameException(
                    "Текущая комната игрока не найдена"
            );
        }

        Item item =
                state.getPlayer().findItem(itemName);

        // Проверяем, находится ли предмет в инвентаре
        if (item == null) {
            throw new GameException(
                    "В инвентаре нет предмета: "
                            + itemName
            );
        }

        roomId = room.getId();
        droppedItem = item;

        // Перемещаем предмет из инвентаря обратно в комнату
        state.getPlayer().removeItem(item);
        room.addItem(item);

        executed = true;

        return List.of(
                new GameEvent(
                        GameEventType.ITEM_DROPPED,
                        "Игрок выбросил предмет: "
                                + item.getName()
                )
        );
    }

    @Override
    public void undo(GameState state) {

        if (!executed || droppedItem == null) {
            return;
        }

        Room room = state.getRoom(roomId);

        if (room == null) {
            throw new GameException(
                    "Не удалось отменить действие"
            );
        }

        // При отмене снова возвращаем предмет игроку
        room.removeItem(droppedItem);
        state.getPlayer().addItem(droppedItem);

        executed = false;
    }

    @Override
    public boolean canUndo() {
        return executed;
    }

    public String getItemName() {
        return itemName;
    }
}