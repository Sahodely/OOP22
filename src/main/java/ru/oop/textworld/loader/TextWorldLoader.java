package ru.oop.textworld.loader;

import ru.oop.textworld.exception.WorldLoadException;
import ru.oop.textworld.model.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class TextWorldLoader {

    public GameState load(Path path) {

        if (path == null) {
            throw new IllegalArgumentException(
                    "Путь к файлу мира обязателен"
            );
        }

        List<String> lines;

        try {
            lines = Files.readAllLines(
                    path,
                    StandardCharsets.UTF_8
            );
        } catch (IOException exception) {
            throw new WorldLoadException(
                    "Не удалось прочитать файл мира",
                    exception
            );
        }

        String startRoomId = null;

        List<RoomDefinition> roomDefinitions =
                new ArrayList<>();

        List<ItemDefinition> itemDefinitions =
                new ArrayList<>();

        List<PlaceDefinition> placeDefinitions =
                new ArrayList<>();

        List<ExitDefinition> exitDefinitions =
                new ArrayList<>();

        List<VictoryDefinition> victoryDefinitions =
                new ArrayList<>();

        // Сначала читаем описание мира, не создавая связи между объектами
        for (int i = 0; i < lines.size(); i++) {

            String line = lines.get(i).trim();

            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts =
                    line.split("\\|", -1);

            String type =
                    parts[0]
                            .trim()
                            .toUpperCase(Locale.ROOT);

            try {

                switch (type) {

                    case "START" -> {

                        requireParts(parts, 2, i);

                        startRoomId =
                                parts[1].trim();
                    }

                    case "ROOM" -> {

                        requireParts(parts, 4, i);

                        roomDefinitions.add(
                                new RoomDefinition(
                                        parts[1].trim(),
                                        parts[2].trim(),
                                        parts[3].trim()
                                )
                        );
                    }

                    case "ITEM" -> {

                        requireParts(parts, 5, i);

                        itemDefinitions.add(
                                new ItemDefinition(
                                        parts[1].trim(),
                                        parts[2].trim(),
                                        parts[3].trim(),
                                        parseFeatures(parts[4])
                                )
                        );
                    }

                    case "PLACE" -> {

                        requireParts(parts, 3, i);

                        placeDefinitions.add(
                                new PlaceDefinition(
                                        parts[1].trim(),
                                        parts[2].trim()
                                )
                        );
                    }

                    case "EXIT" -> {

                        requireParts(parts, 6, i);

                        Direction direction =
                                Direction.valueOf(
                                        parts[2]
                                                .trim()
                                                .toUpperCase(Locale.ROOT)
                                );

                        boolean locked =
                                parts[4]
                                        .trim()
                                        .equalsIgnoreCase("LOCKED");

                        String keyId =
                                parts[5].trim();

                        exitDefinitions.add(
                                new ExitDefinition(
                                        parts[1].trim(),
                                        direction,
                                        parts[3].trim(),
                                        locked,
                                        keyId
                                )
                        );
                    }

                    case "VICTORY" -> {

                        requireParts(parts, 4, i);

                        victoryDefinitions.add(
                                new VictoryDefinition(
                                        parts[1].trim(),
                                        parts[2].trim(),
                                        parts[3].trim()
                                )
                        );
                    }

                    default ->
                            throw new WorldLoadException(
                                    "Неизвестная строка мира: "
                                            + type
                            );
                }

            } catch (IllegalArgumentException exception) {

                throw new WorldLoadException(
                        "Ошибка в строке "
                                + (i + 1)
                                + ": "
                                + line
                );
            }
        }

        if (startRoomId == null
                || startRoomId.isBlank()) {

            throw new WorldLoadException(
                    "В файле не указана стартовая комната"
            );
        }

        // Создаём комнаты
        Map<String, Room> rooms =
                new LinkedHashMap<>();

        for (RoomDefinition definition
                : roomDefinitions) {

            if (rooms.containsKey(definition.id())) {
                throw new WorldLoadException(
                        "Повторяется ID комнаты: "
                                + definition.id()
                );
            }

            rooms.put(
                    definition.id(),
                    new Room(
                            definition.id(),
                            definition.name(),
                            definition.description()
                    )
            );
        }

        if (!rooms.containsKey(startRoomId)) {
            throw new WorldLoadException(
                    "Стартовая комната не существует: "
                            + startRoomId
            );
        }

        // Создаём предметы
        Map<String, Item> items =
                new LinkedHashMap<>();

        for (ItemDefinition definition
                : itemDefinitions) {

            if (items.containsKey(definition.id())) {
                throw new WorldLoadException(
                        "Повторяется ID предмета: "
                                + definition.id()
                );
            }

            items.put(
                    definition.id(),
                    new Item(
                            definition.id(),
                            definition.name(),
                            definition.description(),
                            definition.features()
                    )
            );
        }

        Set<String> placedItems =
                new HashSet<>();

        // Раскладываем предметы по комнатам
        for (PlaceDefinition definition
                : placeDefinitions) {

            Item item =
                    items.get(definition.itemId());

            Room room =
                    rooms.get(definition.roomId());

            if (item == null) {
                throw new WorldLoadException(
                        "Не существует предмета: "
                                + definition.itemId()
                );
            }

            if (room == null) {
                throw new WorldLoadException(
                        "Не существует комнаты: "
                                + definition.roomId()
                );
            }

            if (!placedItems.add(definition.itemId())) {
                throw new WorldLoadException(
                        "Предмет уже размещён: "
                                + definition.itemId()
                );
            }

            room.addItem(item);
        }

        // Создаём переходы и проверяем ссылки между комнатами
        for (ExitDefinition definition
                : exitDefinitions) {

            Room source =
                    rooms.get(definition.sourceRoomId());

            Room target =
                    rooms.get(definition.targetRoomId());

            if (source == null) {
                throw new WorldLoadException(
                        "Не существует исходной комнаты: "
                                + definition.sourceRoomId()
                );
            }

            if (target == null) {
                throw new WorldLoadException(
                        "Выход ведёт в несуществующую комнату: "
                                + definition.targetRoomId()
                );
            }

            if (source.getExit(definition.direction())
                    != null) {

                throw new WorldLoadException(
                        "Повторяется выход "
                                + definition.direction()
                                + " из комнаты "
                                + definition.sourceRoomId()
                );
            }

            if (definition.locked()) {

                Item key =
                        items.get(
                                definition.requiredKeyId()
                        );

                if (key == null) {
                    throw new WorldLoadException(
                            "Для двери указан несуществующий ключ: "
                                    + definition.requiredKeyId()
                    );
                }

                if (!key.hasFeature(ItemFeature.KEY)) {
                    throw new WorldLoadException(
                            "Предмет "
                                    + definition.requiredKeyId()
                                    + " не является ключом"
                    );
                }
            }

            source.addExit(
                    definition.direction(),
                    new Exit(
                            definition.targetRoomId(),
                            definition.locked(),
                            definition.locked()
                                    ? definition.requiredKeyId()
                                    : null
                    )
            );
        }

        Player player =
                new Player(startRoomId);

        GameState state =
                new GameState(player);

        rooms.values()
                .forEach(state::addRoom);

        // Создаём условия победы из описания мира
        for (VictoryDefinition definition
                : victoryDefinitions) {

            if (!rooms.containsKey(
                    definition.roomId())) {

                throw new WorldLoadException(
                        "В условии победы нет комнаты: "
                                + definition.roomId()
                );
            }

            if (!items.containsKey(
                    definition.itemId())) {

                throw new WorldLoadException(
                        "В условии победы нет предмета: "
                                + definition.itemId()
                );
            }

            Trigger trigger =
                    new Trigger(
                            "victory_"
                                    + definition.roomId(),
                            List.of(
                                    new CurrentRoomCondition(
                                            definition.roomId()
                                    ),
                                    new HasItemCondition(
                                            definition.itemId()
                                    )
                            ),
                            definition.message(),
                            true
                    );

            state.addTrigger(trigger);
        }

        return state;
    }

    private Set<ItemFeature> parseFeatures(
            String value) {

        EnumSet<ItemFeature> features =
                EnumSet.noneOf(ItemFeature.class);

        if (value == null || value.isBlank()) {
            return features;
        }

        for (String feature
                : value.split(",")) {

            features.add(
                    ItemFeature.valueOf(
                            feature.trim()
                                    .toUpperCase(Locale.ROOT)
                    )
            );
        }

        return features;
    }

    private void requireParts(
            String[] parts,
            int expected,
            int lineIndex) {

        if (parts.length != expected) {

            throw new WorldLoadException(
                    "Неверный формат строки "
                            + (lineIndex + 1)
            );
        }
    }

    private record RoomDefinition(
            String id,
            String name,
            String description) {
    }

    private record ItemDefinition(
            String id,
            String name,
            String description,
            Set<ItemFeature> features) {
    }

    private record PlaceDefinition(
            String itemId,
            String roomId) {
    }

    private record ExitDefinition(
            String sourceRoomId,
            Direction direction,
            String targetRoomId,
            boolean locked,
            String requiredKeyId) {
    }

    private record VictoryDefinition(
            String roomId,
            String itemId,
            String message) {
    }
}