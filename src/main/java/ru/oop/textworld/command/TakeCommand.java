package ru.oop.textworld.command;

import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.event.GameEventType;
import ru.oop.textworld.exception.GameException;
import ru.oop.textworld.model.GameState;
import ru.oop.textworld.model.Item;
import ru.oop.textworld.model.ItemFeature;
import ru.oop.textworld.model.Room;

import java.util.List;

public class TakeCommand implements Command {

    private final String itemName;

    private Item takenItem;
    private String roomId;
    private boolean executed;

    public TakeCommand(String itemName) {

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

        Item item = room.findItem(itemName);

        // Проверяем, есть ли такой предмет в текущей комнате
        if (item == null) {
            throw new GameException(
                    "Предмет не найден: "
                            + itemName
            );
        }

        // Брать можно только предметы с признаком TAKEABLE
        if (!item.hasFeature(ItemFeature.TAKEABLE)) {
            throw new GameException(
                    "Этот предмет нельзя взять"
            );
        }

        roomId = room.getId();
        takenItem = item;

        // Перемещаем предмет из комнаты в инвентарь игрока
        room.removeItem(item);
        state.getPlayer().addItem(item);

        executed = true;

        return List.of(
                new GameEvent(
                        GameEventType.ITEM_TAKEN,
                        "Игрок взял предмет: "
                                + item.getName()
                )
        );
    }

    @Override
    public void undo(GameState state) {

        if (!executed || takenItem == null) {
            return;
        }

        Room room = state.getRoom(roomId);

        if (room == null) {
            throw new GameException(
                    "Не удалось отменить действие: комната не найдена"
            );
        }

        // При отмене возвращаем предмет из инвентаря обратно в комнату
        state.getPlayer().removeItem(takenItem);
        room.addItem(takenItem);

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