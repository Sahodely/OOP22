package ru.oop.textworld.loader;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.oop.textworld.dto.*;
import ru.oop.textworld.exception.WorldLoadException;
import ru.oop.textworld.model.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/**
 * Выполняет загрузку игрового мира из JSON-файла
 * и преобразование данных в объекты игровой модели.
 */
public class JsonWorldLoader {

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Читает описание игрового мира из JSON-файла.
     *
     * @param path путь к JSON-файлу
     * @return описание игрового мира
     * @throws WorldLoadException при ошибке чтения файла
     */
    public WorldDto readWorld(Path path) {

        try {
            return mapper.readValue(
                    path.toFile(),
                    WorldDto.class
            );
        } catch (IOException exception) {
            throw new WorldLoadException(
                    "Не удалось прочитать JSON-файл мира",
                    exception
            );
        }
    }

    /**
     * Загружает игровой мир из JSON-файла.
     *
     * @param path путь к JSON-файлу
     * @return начальное состояние игры
     * @throws WorldLoadException при неправильном описании мира
     */
    public GameState load(Path path) {
        return createState(readWorld(path));
    }

    /**
     * Проверяет описание мира и создаёт игровое состояние.
     *
     * @param world описание игрового мира
     * @return созданное состояние игры
     * @throws WorldLoadException при нарушении целостности данных
     */
    public GameState createState(WorldDto world) {

        // Проверяем все ссылки перед созданием игрового мира
        new WorldValidator().validate(world);

        Map<String, Room> rooms = new LinkedHashMap<>();
        Map<String, Item> items = new LinkedHashMap<>();

        // Создаём комнаты из JSON
        for (RoomDto dto : world.rooms()) {

            Room room = new Room(
                    dto.id(),
                    dto.name(),
                    dto.description()
            );

            rooms.put(room.getId(), room);
        }

        // Создаём предметы и устанавливаем их признаки
        for (ItemDto dto : world.items()) {

            Set<ItemFeature> features =
                    EnumSet.noneOf(ItemFeature.class);

            for (String feature : dto.features()) {
                features.add(
                        ItemFeature.valueOf(feature)
                );
            }

            Item item = new Item(
                    dto.id(),
                    dto.name(),
                    dto.description(),
                    features
            );

            items.put(item.getId(), item);
        }

        // Размещаем предметы и создаём выходы между комнатами
        for (RoomDto dto : world.rooms()) {

            Room room = rooms.get(dto.id());

            for (String itemId : dto.items()) {
                room.addItem(items.get(itemId));
            }

            for (Map.Entry<String, ExitDto> entry
                    : dto.exits().entrySet()) {

                Direction direction =
                        Direction.valueOf(entry.getKey());

                ExitDto exitDto = entry.getValue();

                Exit exit = new Exit(
                        exitDto.targetRoomId(),
                        exitDto.locked(),
                        exitDto.requiredKeyId()
                );

                room.addExit(direction, exit);
            }
        }

        // Создаём игрока в стартовой комнате
        Player player = new Player(world.startRoomId());

        GameState state = new GameState(player);

        rooms.values().forEach(state::addRoom);

        // Преобразуем условия и триггеры из JSON
        for (TriggerDto dto : world.triggers()) {

            List<Condition> conditions = new ArrayList<>();

            for (TriggerDto.ConditionDto condition
                    : dto.conditions()) {

                conditions.add(
                        createCondition(condition)
                );
            }

            Trigger trigger = new Trigger(
                    dto.id(),
                    conditions,
                    dto.message(),
                    dto.victory()
            );

            state.addTrigger(trigger);
        }

        return state;
    }

    // Создаёт нужное условие в зависимости от его типа
    private Condition createCondition(
            TriggerDto.ConditionDto dto) {

        return switch (dto.type()) {

            case "CURRENT_ROOM" ->
                    new CurrentRoomCondition(dto.targetId());

            case "HAS_ITEM" ->
                    new HasItemCondition(dto.targetId());

            default ->
                    throw new WorldLoadException(
                            "Неизвестный тип условия: "
                                    + dto.type()
                    );
        };
    }
}
