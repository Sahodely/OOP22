package ru.oop.textworld.command;

import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.event.GameEventType;
import ru.oop.textworld.exception.GameException;
import ru.oop.textworld.exception.IllegalMoveException;
import ru.oop.textworld.model.Direction;
import ru.oop.textworld.model.Exit;
import ru.oop.textworld.model.GameState;
import ru.oop.textworld.model.Room;

import java.util.List;

public class MoveCommand implements Command {

    private final Direction direction;

    private String previousRoomId;
    private boolean executed;

    public MoveCommand(Direction direction) {

        if (direction == null) {
            throw new IllegalArgumentException(
                    "Направление обязательно"
            );
        }

        this.direction = direction;
    }

    @Override
    public List<GameEvent> execute(GameState state) {

        Room currentRoom = state.getCurrentRoom();

        if (currentRoom == null) {
            throw new GameException(
                    "Текущая комната игрока не найдена"
            );
        }

        Exit exit = currentRoom.getExit(direction);

        // Проверяем, существует ли выход в выбранном направлении
        if (exit == null) {
            throw new IllegalMoveException(
                    "В направлении "
                            + direction
                            + " выхода нет"
            );
        }

        // Через запертую дверь пройти нельзя
        if (exit.isLocked()) {
            throw new IllegalMoveException(
                    "Дверь заперта"
            );
        }

        Room targetRoom =
                state.getRoom(exit.getTargetRoomId());

        if (targetRoom == null) {
            throw new GameException(
                    "Комната "
                            + exit.getTargetRoomId()
                            + " не существует"
            );
        }

        // Запоминаем прошлую комнату, чтобы действие можно было отменить
        previousRoomId =
                state.getPlayer().getCurrentRoomId();

        // Изменяем положение игрока в игровом мире
        state.getPlayer().setCurrentRoomId(
                targetRoom.getId()
        );

        executed = true;

        return List.of(
                new GameEvent(
                        GameEventType.MOVED,
                        "Игрок перешёл в комнату: "
                                + targetRoom.getName()
                )
        );
    }

    @Override
    public void undo(GameState state) {

        if (!executed || previousRoomId == null) {
            return;
        }

        // Возвращаем игрока в комнату, где он был до команды
        state.getPlayer().setCurrentRoomId(
                previousRoomId
        );

        executed = false;
    }

    @Override
    public boolean canUndo() {
        return executed;
    }

    public Direction getDirection() {
        return direction;
    }
}