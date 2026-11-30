package ru.oop.textworld.loader;

import ru.oop.textworld.dto.*;
import ru.oop.textworld.exception.WorldLoadException;
import ru.oop.textworld.model.Direction;
import ru.oop.textworld.model.ItemFeature;

import java.util.*;

/**
 * Проверяет правильность описания игрового мира
 * и существование всех связанных объектов.
 */
public class WorldValidator {

    /**
     * Проверяет данные игрового мира перед его загрузкой.
     *
     * @param world описание игрового мира
     * @throws WorldLoadException при обнаружении ошибки
     */
    public void validate(WorldDto world) {

        require(world != null,
                "Описание мира отсутствует");

        require(world.rooms() != null,
                "Список комнат отсутствует");

        require(world.items() != null,
                "Список предметов отсутствует");

        require(world.triggers() != null,
                "Список триггеров отсутствует");

        Map<String, RoomDto> rooms = new LinkedHashMap<>();
        Map<String, ItemDto> items = new LinkedHashMap<>();

        Set<String> roomIds = new HashSet<>();
        Set<String> itemIds = new HashSet<>();

        // Проверяем комнаты и уникальность их идентификаторов
        for (RoomDto room : world.rooms()) {

            require(room != null,
                    "Пустое описание комнаты");

            validateId(room.id(), "комнаты");

            require(roomIds.add(
                            room.id().toLowerCase(Locale.ROOT)),
                    "Повторяется ID комнаты: " + room.id());

            require(room.name() != null
                            && !room.name().isBlank(),
                    "Отсутствует название комнаты: " + room.id());

            require(room.items() != null,
                    "Отсутствует список предметов: " + room.id());

            require(room.exits() != null,
                    "Отсутствует список выходов: " + room.id());

            rooms.put(room.id(), room);
        }

        // Проверяем существование стартовой комнаты
        require(rooms.containsKey(world.startRoomId()),
                "Стартовая комната не существует: "
                        + world.startRoomId());

        // Проверяем предметы и их признаки
        for (ItemDto item : world.items()) {

            require(item != null,
                    "Пустое описание предмета");

            validateId(item.id(), "предмета");

            require(itemIds.add(
                            item.id().toLowerCase(Locale.ROOT)),
                    "Повторяется ID предмета: " + item.id());

            require(item.name() != null
                            && !item.name().isBlank(),
                    "Отсутствует название предмета: " + item.id());

            require(item.features() != null,
                    "Отсутствуют признаки предмета: " + item.id());

            for (String feature : item.features()) {
                validateFeature(feature);
            }

            items.put(item.id(), item);
        }

        Set<String> placedItems = new HashSet<>();

        for (RoomDto room : world.rooms()) {

            // Проверяем существование размещённых предметов
            for (String itemId : room.items()) {

                require(items.containsKey(itemId),
                        "Предмет не существует: " + itemId);

                require(placedItems.add(itemId),
                        "Предмет размещён несколько раз: "
                                + itemId);
            }

            // Проверяем выходы, комнаты назначения и ключи
            for (Map.Entry<String, ExitDto> entry
                    : room.exits().entrySet()) {

                validateDirection(entry.getKey());

                ExitDto exit = entry.getValue();

                require(exit != null,
                        "Пустое описание выхода");

                require(rooms.containsKey(exit.targetRoomId()),
                        "Выход из комнаты " + room.id()
                                + " ведёт в несуществующую комнату: "
                                + exit.targetRoomId());

                // Для запертой двери должен существовать ключ
                if (exit.locked()
                        || exit.requiredKeyId() != null) {

                    ItemDto key = items.get(exit.requiredKeyId());

                    require(key != null,
                            "Ключ не существует: "
                                    + exit.requiredKeyId());

                    require(key.features().contains("KEY"),
                            "Предмет не является ключом: "
                                    + exit.requiredKeyId());
                }
            }
        }

        Set<String> triggerIds = new HashSet<>();

        // Проверяем триггеры и ссылки в их условиях
        for (TriggerDto trigger : world.triggers()) {

            require(trigger != null,
                    "Пустое описание триггера");

            validateId(trigger.id(), "триггера");

            require(triggerIds.add(
                            trigger.id().toLowerCase(Locale.ROOT)),
                    "Повторяется ID триггера: " + trigger.id());

            require(trigger.conditions() != null
                            && !trigger.conditions().isEmpty(),
                    "У триггера отсутствуют условия: "
                            + trigger.id());

            // Проверяем каждое условие срабатывания
            for (TriggerDto.ConditionDto condition
                    : trigger.conditions()) {

                require(condition != null
                                && condition.type() != null,
                        "Не указан тип условия");

                switch (condition.type()) {

                    case "CURRENT_ROOM" ->
                            require(
                                    rooms.containsKey(
                                            condition.targetId()),
                                    "Комната условия не существует: "
                                            + condition.targetId()
                            );

                    case "HAS_ITEM" ->
                            require(
                                    items.containsKey(
                                            condition.targetId()),
                                    "Предмет условия не существует: "
                                            + condition.targetId()
                            );

                    default ->
                            throw new WorldLoadException(
                                    "Неизвестный тип условия: "
                                            + condition.type()
                            );
                }
            }
        }
    }

    // Проверяет правильность идентификатора объекта
    private void validateId(String id, String type) {

        require(id != null
                        && !id.isBlank()
                        && id.equals(id.trim()),
                "Некорректный ID " + type);
    }

    // Проверяет существование указанного направления
    private void validateDirection(String direction) {

        try {

            Direction.valueOf(direction);

        } catch (IllegalArgumentException
                 | NullPointerException exception) {

            throw new WorldLoadException(
                    "Неизвестное направление: " + direction
            );
        }
    }

    // Проверяет существование признака предмета
    private void validateFeature(String feature) {

        try {

            ItemFeature.valueOf(feature);

        } catch (IllegalArgumentException
                 | NullPointerException exception) {

            throw new WorldLoadException(
                    "Неизвестный признак предмета: " + feature
            );
        }
    }

    // Останавливает загрузку мира при нарушении условия
    private void require(boolean condition, String message) {

        if (!condition) {
            throw new WorldLoadException(message);
        }
    }
}