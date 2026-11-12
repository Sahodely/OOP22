package ru.oop.textworld;

import org.junit.jupiter.api.Test;
import ru.oop.textworld.command.*;
import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.exception.GameException;
import ru.oop.textworld.exception.IllegalMoveException;
import ru.oop.textworld.exception.InvalidCommandException;
import ru.oop.textworld.loader.TextWorldLoader;
import ru.oop.textworld.model.*;
import ru.oop.textworld.parser.CommandParser;
import ru.oop.textworld.service.CommandHistory;
import ru.oop.textworld.service.GameEngine;
import ru.oop.textworld.service.TriggerService;

import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TextWorldMechanicsTest {

    // ---------- Проверка разбора команд ----------

    // Проверяет преобразование команды "go north" в MoveCommand
    @Test
    void parsesMoveCommand() {

        CommandParser parser =
                new CommandParser(new CommandHistory());

        // Передаём текстовую команду в парсер
        Command command =
                parser.parse("go north");

        // Проверяем тип созданной команды
        assertInstanceOf(
                MoveCommand.class,
                command
        );

        // Проверяем выбранное направление
        assertEquals(
                Direction.NORTH,
                ((MoveCommand) command).getDirection()
        );
    }

    // Проверяет сокращённую запись направления "n"
    @Test
    void parsesShortDirection() {

        CommandParser parser =
                new CommandParser(new CommandHistory());

        // Разбираем сокращённую команду перемещения
        MoveCommand command =
                (MoveCommand) parser.parse("go n");

        // Буква n должна соответствовать NORTH
        assertEquals(
                Direction.NORTH,
                command.getDirection()
        );
    }

    // Проверяет преобразование команды взятия предмета в TakeCommand
    @Test
    void parsesTakeCommand() {

        CommandParser parser =
                new CommandParser(new CommandHistory());

        // Разбираем команду взятия ключа
        Command command =
                parser.parse("take old_key");

        // Проверяем создание TakeCommand
        assertInstanceOf(
                TakeCommand.class,
                command
        );

        // Проверяем название предмета
        assertEquals(
                "old_key",
                ((TakeCommand) command).getItemName()
        );
    }

    // Проверяет преобразование команды выбрасывания предмета в DropCommand
    @Test
    void parsesDropCommand() {

        CommandParser parser =
                new CommandParser(new CommandHistory());

        // Разбираем команду выбрасывания предмета
        Command command =
                parser.parse("drop old_key");

        // Должен быть создан DropCommand
        assertInstanceOf(
                DropCommand.class,
                command
        );
    }

    // Проверяет преобразование команды осмотра комнаты в LookCommand
    @Test
    void parsesLookCommand() {

        CommandParser parser =
                new CommandParser(new CommandHistory());

        // Проверяем создание команды осмотра комнаты
        assertInstanceOf(
                LookCommand.class,
                parser.parse("look")
        );
    }

    // Проверяет преобразование команды просмотра инвентаря в InventoryCommand
    @Test
    void parsesInventoryCommand() {

        CommandParser parser =
                new CommandParser(new CommandHistory());

        // Проверяем создание команды просмотра инвентаря
        assertInstanceOf(
                InventoryCommand.class,
                parser.parse("inventory")
        );
    }

    // Проверяет преобразование команды использования ключа в UseCommand
    @Test
    void parsesUseCommand() {

        CommandParser parser =
                new CommandParser(new CommandHistory());

        // Разбираем команду использования ключа
        Command command =
                parser.parse("use old_key north");

        assertInstanceOf(
                UseCommand.class,
                command
        );

        UseCommand useCommand =
                (UseCommand) command;

        // Проверяем выбранный предмет
        assertEquals(
                "old_key",
                useCommand.getItemName()
        );

        // Проверяем направление двери
        assertEquals(
                Direction.NORTH,
                useCommand.getDirection()
        );
    }

    // Проверяет преобразование команды отмены действия в UndoCommand
    @Test
    void parsesUndoCommand() {

        CommandParser parser =
                new CommandParser(new CommandHistory());

        // Проверяем создание команды отмены действия
        assertInstanceOf(
                UndoCommand.class,
                parser.parse("undo")
        );
    }

    // Проверяет появление исключения при вводе неизвестной команды
    @Test
    void unknownCommandThrowsException() {

        CommandParser parser =
                new CommandParser(new CommandHistory());

        // Неизвестная команда должна вызвать исключение
        assertThrows(
                InvalidCommandException.class,
                () -> parser.parse("fly")
        );
    }

    // Проверяет ошибку при команде перемещения без направления
    @Test
    void moveWithoutDirectionThrowsException() {

        CommandParser parser =
                new CommandParser(new CommandHistory());

        // Команда go без направления считается неправильной
        assertThrows(
                InvalidCommandException.class,
                () -> parser.parse("go")
        );
    }


    // ---------- Проверка перемещения ----------

    // Проверяет изменение текущей комнаты после успешного перемещения
    @Test
    void moveChangesCurrentRoom() {

        GameState state =
                createGameState();

        // Для теста открываем дверь в северном направлении
        state.getRoom("hall")
                .getExit(Direction.NORTH)
                .unlock();

        MoveCommand command =
                new MoveCommand(Direction.NORTH);

        // Перемещаем игрока
        command.execute(state);

        // Игрок должен оказаться в кладовой
        assertEquals(
                "storage",
                state.getPlayer().getCurrentRoomId()
        );
    }

    // Проверяет ошибку при попытке идти туда, где нет выхода
    @Test
    void moveWithoutExitThrowsException() {

        GameState state =
                createGameState();

        // В холле нет выхода на запад
        assertThrows(
                IllegalMoveException.class,
                () -> new MoveCommand(Direction.WEST)
                        .execute(state)
        );
    }

    // Проверяет запрет перемещения через запертую дверь
    @Test
    void moveThroughLockedDoorThrowsException() {

        GameState state =
                createGameState();

        // Северная дверь изначально заперта
        assertThrows(
                IllegalMoveException.class,
                () -> new MoveCommand(Direction.NORTH)
                        .execute(state)
        );
    }


    // ---------- Проверка предметов и инвентаря ----------

    // Проверяет перенос предмета из комнаты в инвентарь игрока
    @Test
    void takeItemMovesItToInventory() {

        GameState state =
                createGameState();

        // Игрок берёт ключ из комнаты
        new TakeCommand("old_key")
                .execute(state);

        // Ключ должен появиться в инвентаре
        assertTrue(
                state.getPlayer()
                        .hasItem("old_key")
        );

        // В комнате ключа больше быть не должно
        assertNull(
                state.getRoom("hall")
                        .findItem("old_key")
        );
    }

    // Проверяет ошибку при попытке взять отсутствующий предмет
    @Test
    void takeMissingItemThrowsException() {

        GameState state =
                createGameState();

        // Меча в комнате нет, поэтому команда должна завершиться ошибкой
        assertThrows(
                GameException.class,
                () -> new TakeCommand("sword")
                        .execute(state)
        );
    }

    // Проверяет запрет взятия предмета без признака TAKEABLE
    @Test
    void cannotTakeNonTakeableItem() {

        GameState state =
                createGameState();

        // Создаём предмет, который нельзя брать
        Item statue =
                new Item(
                        "statue",
                        "Статуя",
                        "Тяжёлая статуя",
                        EnumSet.noneOf(
                                ItemFeature.class
                        )
                );

        state.getCurrentRoom()
                .addItem(statue);

        // Попытка взять статую должна вызвать исключение
        assertThrows(
                GameException.class,
                () -> new TakeCommand("statue")
                        .execute(state)
        );
    }

    // Проверяет перенос выброшенного предмета из инвентаря обратно в комнату
    @Test
    void dropItemMovesItToRoom() {

        GameState state =
                createGameState();

        // Сначала берём ключ
        new TakeCommand("old_key")
                .execute(state);

        // Затем выбрасываем его
        new DropCommand("old_key")
                .execute(state);

        // В инвентаре ключа больше нет
        assertFalse(
                state.getPlayer()
                        .hasItem("old_key")
        );

        // Ключ снова должен находиться в комнате
        assertNotNull(
                state.getCurrentRoom()
                        .findItem("old_key")
        );
    }

    // Проверяет ошибку при попытке выбросить отсутствующий в инвентаре предмет
    @Test
    void dropMissingItemThrowsException() {

        GameState state =
                createGameState();

        // Игрок ещё не брал ключ, поэтому выбросить его нельзя
        assertThrows(
                GameException.class,
                () -> new DropCommand("old_key")
                        .execute(state)
        );
    }

    // Проверяет сортировку предметов инвентаря по названию
    @Test
    void inventoryIsSortedByName() {

        Player player =
                new Player("hall");

        // Добавляем предметы в неправильном алфавитном порядке
        player.addItem(
                new Item(
                        "b",
                        "Бумага",
                        "",
                        EnumSet.of(
                                ItemFeature.TAKEABLE
                        )
                )
        );

        player.addItem(
                new Item(
                        "a",
                        "Артефакт",
                        "",
                        EnumSet.of(
                                ItemFeature.TAKEABLE
                        )
                )
        );

        // Получаем отсортированный инвентарь
        List<Item> inventory =
                player.getSortedInventory();

        // Артефакт должен находиться первым
        assertEquals(
                "Артефакт",
                inventory.get(0).getName()
        );

        // Бумага должна находиться второй
        assertEquals(
                "Бумага",
                inventory.get(1).getName()
        );
    }


    // ---------- Проверка ключей и запертых дверей ----------

    // Проверяет открытие запертой двери подходящим ключом
    @Test
    void correctKeyUnlocksDoor() {

        GameState state =
                createGameState();

        // Игрок берёт подходящий ключ
        new TakeCommand("old_key")
                .execute(state);

        // Используем ключ на северной двери
        new UseCommand(
                "old_key",
                Direction.NORTH
        ).execute(state);

        // После использования ключа дверь должна быть открыта
        assertFalse(
                state.getRoom("hall")
                        .getExit(Direction.NORTH)
                        .isLocked()
        );
    }

    // Проверяет, что неподходящий ключ не открывает дверь
    @Test
    void wrongKeyDoesNotUnlockDoor() {

        GameState state =
                createGameState();

        // Создаём другой ключ
        Item wrongKey =
                new Item(
                        "wrong_key",
                        "Другой ключ",
                        "",
                        EnumSet.of(
                                ItemFeature.TAKEABLE,
                                ItemFeature.KEY
                        )
                );

        state.getPlayer()
                .addItem(wrongKey);

        // Неподходящий ключ должен вызвать ошибку
        assertThrows(
                GameException.class,
                () -> new UseCommand(
                        "wrong_key",
                        Direction.NORTH
                ).execute(state)
        );

        // После ошибки дверь должна остаться запертой
        assertTrue(
                state.getRoom("hall")
                        .getExit(Direction.NORTH)
                        .isLocked()
        );
    }


    // ---------- Проверка undo и истории команд ----------

    // Проверяет возврат игрока в предыдущую комнату после отмены перемещения
    @Test
    void undoMoveReturnsPlayerToPreviousRoom() {

        GameState state =
                createGameState();

        state.getRoom("hall")
                .getExit(Direction.NORTH)
                .unlock();

        CommandHistory history =
                new CommandHistory();

        // Выполняем перемещение через историю команд
        history.execute(
                new MoveCommand(Direction.NORTH),
                state
        );

        // Отменяем последнее действие
        history.undo(state);

        // Игрок должен вернуться в холл
        assertEquals(
                "hall",
                state.getPlayer().getCurrentRoomId()
        );
    }

    // Проверяет возврат взятого предмета обратно в комнату после undo
    @Test
    void undoTakeReturnsItemToRoom() {

        GameState state =
                createGameState();

        CommandHistory history =
                new CommandHistory();

        // Берём ключ и сохраняем действие в истории
        history.execute(
                new TakeCommand("old_key"),
                state
        );

        // Отменяем взятие предмета
        history.undo(state);

        // В инвентаре ключа быть не должно
        assertFalse(
                state.getPlayer()
                        .hasItem("old_key")
        );

        // Ключ должен вернуться в комнату
        assertNotNull(
                state.getCurrentRoom()
                        .findItem("old_key")
        );
    }

    // Проверяет повторное запирание двери после отмены использования ключа
    @Test
    void undoUnlockLocksDoorAgain() {

        GameState state =
                createGameState();

        // Сначала помещаем ключ в инвентарь
        new TakeCommand("old_key")
                .execute(state);

        CommandHistory history =
                new CommandHistory();

        // Открываем дверь через историю команд
        history.execute(
                new UseCommand(
                        "old_key",
                        Direction.NORTH
                ),
                state
        );

        // Отменяем открытие двери
        history.undo(state);

        // Дверь снова должна быть заперта
        assertTrue(
                state.getRoom("hall")
                        .getExit(Direction.NORTH)
                        .isLocked()
        );
    }

    // Проверяет ошибку при попытке отменить действие с пустой историей
    @Test
    void undoWithEmptyHistoryThrowsException() {

        CommandHistory history =
                new CommandHistory();

        GameState state =
                createGameState();

        // История пустая, поэтому отменять нечего
        assertThrows(
                GameException.class,
                () -> history.undo(state)
        );
    }


    // ---------- Проверка условий и триггеров ----------

    // Проверяет условие нахождения игрока в определённой комнате
    @Test
    void currentRoomConditionWorks() {

        GameState state =
                createGameState();

        Condition condition =
                new CurrentRoomCondition("hall");

        // Игрок начинает игру в hall, поэтому условие должно выполняться
        assertTrue(
                condition.test(state)
        );
    }

    // Проверяет условие наличия определённого предмета в инвентаре
    @Test
    void hasItemConditionWorks() {

        GameState state =
                createGameState();

        // Помещаем ключ в инвентарь
        new TakeCommand("old_key")
                .execute(state);

        Condition condition =
                new HasItemCondition("old_key");

        // Проверяем выполнение условия наличия ключа
        assertTrue(
                condition.test(state)
        );
    }

    // Проверяет срабатывание победного триггера и завершение игры
    @Test
    void victoryTriggerFinishesGame() {

        GameState state =
                createGameState();

        // Перемещаем игрока в комнату победы
        state.getPlayer()
                .setCurrentRoomId("treasure");

        Item artifact =
                state.getRoom("treasure")
                        .findItem("artifact");

        // Переносим артефакт из комнаты в инвентарь игрока
        state.getRoom("treasure")
                .removeItem(artifact);

        state.getPlayer()
                .addItem(artifact);

        TriggerService service =
                new TriggerService();

        // Проверяем триггеры после выполнения условий победы
        List<GameEvent> events =
                service.checkTriggers(state);

        // Игра должна завершиться
        assertTrue(
                state.isFinished()
        );

        // Завершение должно быть именно победой
        assertTrue(
                state.isVictory()
        );

        // Триггер должен создать игровое событие
        assertFalse(
                events.isEmpty()
        );
    }


    // ---------- Проверка полного прохождения игры ----------

    // Проверяет полное прохождение игры без консольного ввода и вывода
    @Test
    void completeGameEndsWithVictory() {

        GameState state =
                createGameState();

        CommandHistory history =
                new CommandHistory();

        CommandParser parser =
                new CommandParser(history);

        GameEngine engine =
                new GameEngine(history);

        // Игрок берёт ключ
        engine.execute(
                parser.parse("take old_key"),
                state
        );

        // Открывает запертую дверь
        engine.execute(
                parser.parse("use old_key north"),
                state
        );

        // Переходит в кладовую
        engine.execute(
                parser.parse("go north"),
                state
        );

        // Переходит в сокровищницу
        engine.execute(
                parser.parse("go east"),
                state
        );

        // Берёт артефакт и выполняет условие победы
        engine.execute(
                parser.parse("take artifact"),
                state
        );

        // Проверяем завершение игры
        assertTrue(
                state.isFinished()
        );

        // Проверяем победный результат
        assertTrue(
                state.isVictory()
        );

        // Игрок должен находиться в сокровищнице
        assertEquals(
                "treasure",
                state.getPlayer()
                        .getCurrentRoomId()
        );

        // Артефакт должен находиться в инвентаре
        assertTrue(
                state.getPlayer()
                        .hasItem("artifact")
        );
    }


    // ---------- Проверка загрузки внешнего мира ----------

    // Проверяет успешную загрузку мира из файла world.txt
    @Test
    void worldFileLoadsSuccessfully() {

        TextWorldLoader loader =
                new TextWorldLoader();

        // Загружаем игровой мир из внешнего файла
        GameState state =
                loader.load(
                        Path.of(
                                "src/main/resources/world.txt"
                        )
                );

        // Проверяем стартовую комнату
        assertEquals(
                "hall",
                state.getPlayer()
                        .getCurrentRoomId()
        );

        // Проверяем загрузку кладовой
        assertNotNull(
                state.getRoom("storage")
        );

        // Проверяем загрузку сокровищницы
        assertNotNull(
                state.getRoom("treasure")
        );
    }


    // ---------- Вспомогательный игровой мир ----------

    // Создаёт небольшой игровой мир, который используется во всех тестах
    private GameState createGameState() {

        // Создаём основные комнаты тестового мира
        Room hall =
                new Room(
                        "hall",
                        "Холл",
                        "Старый холл"
                );

        Room storage =
                new Room(
                        "storage",
                        "Кладовая",
                        "Тёмная кладовая"
                );

        Room treasure =
                new Room(
                        "treasure",
                        "Сокровищница",
                        "Комната с артефактом"
                );

        // Создаём ключ, которым можно открыть запертую дверь
        Item key =
                new Item(
                        "old_key",
                        "Старый ключ",
                        "Ржавый ключ",
                        EnumSet.of(
                                ItemFeature.TAKEABLE,
                                ItemFeature.KEY
                        )
                );

        // Создаём предмет, необходимый для победы
        Item artifact =
                new Item(
                        "artifact",
                        "Артефакт",
                        "Древний артефакт",
                        EnumSet.of(
                                ItemFeature.TAKEABLE
                        )
                );

        // Раскладываем предметы по комнатам
        hall.addItem(key);
        treasure.addItem(artifact);

        // Создаём запертую дверь из холла в кладовую
        hall.addExit(
                Direction.NORTH,
                new Exit(
                        "storage",
                        true,
                        "old_key"
                )
        );

        // Создаём обратный выход из кладовой в холл
        storage.addExit(
                Direction.SOUTH,
                new Exit("hall")
        );

        // Создаём переход из кладовой в сокровищницу
        storage.addExit(
                Direction.EAST,
                new Exit("treasure")
        );

        // Создаём обратный выход из сокровищницы
        treasure.addExit(
                Direction.WEST,
                new Exit("storage")
        );

        // Создаём игрока в стартовой комнате hall
        Player player =
                new Player("hall");

        GameState state =
                new GameState(player);

        // Добавляем комнаты в общее состояние игры
        state.addRoom(hall);
        state.addRoom(storage);
        state.addRoom(treasure);

        // Победа наступает, когда игрок находится
        // в сокровищнице и имеет артефакт
        state.addTrigger(
                new Trigger(
                        "victory",
                        List.of(
                                new CurrentRoomCondition(
                                        "treasure"
                                ),
                                new HasItemCondition(
                                        "artifact"
                                )
                        ),
                        "Победа!",
                        true
                )
        );

        // Возвращаем полностью подготовленное состояние игры
        return state;
    }
}