package ru.oop.textworld.command;

import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.event.GameEventType;
import ru.oop.textworld.exception.GameException;
import ru.oop.textworld.exception.IllegalMoveException;
import ru.oop.textworld.model.Direction;
import ru.oop.textworld.model.Exit;
import ru.oop.textworld.model.GameState;
import ru.oop.textworld.model.Item;
import ru.oop.textworld.model.ItemFeature;
import ru.oop.textworld.model.Room;

import java.util.List;

public class UseCommand implements Command {

    private final String itemName;
    private final Direction direction;

    private Exit unlockedExit;
    private boolean executed;

    public UseCommand(String itemName,
                      Direction direction) {

        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException(
                    "Название предмета обязательно"
            );
        }

        if (direction == null) {
            throw new IllegalArgumentException(
                    "Направление обязательно"
            );
        }

        this.itemName = itemName.trim();
        this.direction = direction;
    }

    @Override
    public List<GameEvent> execute(GameState state) {

        Room room = state.getCurrentRoom();

        if (room == null) {
            throw new GameException(
                    "Текущая комната игрока не найдена"
            );
        }

        Exit exit = room.getExit(direction);

        if (exit == null) {
            throw new IllegalMoveException(
                    "В направлении "
                            + direction
                            + " выхода нет"
            );
        }

        if (!exit.isLocked()) {
            throw new GameException(
                    "Дверь уже открыта"
            );
        }

        Item item =
                state.getPlayer()
                        .findItem(itemName);

        // Ключ должен находиться в инвентаре игрока
        if (item == null) {
            throw new GameException(
                    "В инвентаре нет предмета: "
                            + itemName
            );
        }

        if (!item.hasFeature(ItemFeature.KEY)) {
            throw new GameException(
                    "Этот предмет не является ключом"
            );
        }

        // Проверяем, подходит ли выбранный ключ к этой двери
        if (!item.getId()
                .equalsIgnoreCase(
                        exit.getRequiredKeyId()
                )) {

            throw new GameException(
                    "Этот ключ не подходит"
            );
        }

        // Открываем дверь и запоминаем её для возможного undo
        exit.unlock();

        unlockedExit = exit;
        executed = true;

        return List.of(
                new GameEvent(
                        GameEventType.DOOR_UNLOCKED,
                        "Дверь открыта ключом: "
                                + item.getName()
                )
        );
    }

    @Override
    public void undo(GameState state) {

        if (!executed || unlockedExit == null) {
            return;
        }

        // Отмена команды снова запирает открытую дверь
        unlockedExit.lock();

        executed = false;
    }

    @Override
    public boolean canUndo() {
        return executed;
    }

    public String getItemName() {
        return itemName;
    }

    public Direction getDirection() {
        return direction;
    }
}