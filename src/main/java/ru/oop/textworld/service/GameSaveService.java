package ru.oop.textworld.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.oop.textworld.dto.GameSaveDto;
import ru.oop.textworld.exception.GameException;
import ru.oop.textworld.model.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Выполняет сохранение и восстановление
 * игрового прохождения из JSON-файла.
 */
public class GameSaveService {

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Сохраняет игровую сессию в файл.
     *
     * @param session текущая игровая сессия
     * @param path путь к файлу сохранения
     */
    public void save(GameSession session, Path path) {

        // Собираем все необходимые данные для сохранения
        GameSaveDto data = new GameSaveDto(
                session.getWorld(),
                session.getCommands(),
                createSnapshot(session.getState())
        );

        try {

            // Записываем данные в JSON-файл
            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(path.toFile(), data);

        } catch (IOException exception) {

            throw new GameException(
                    "Не удалось сохранить игру: "
                            + exception.getMessage()
            );
        }
    }

    /**
     * Загружает ранее сохранённое прохождение.
     *
     * @param path путь к файлу сохранения
     * @return восстановленная игровая сессия
     */
    public GameSession load(Path path) {

        GameSaveDto data;

        try {

            // Читаем сохранённые данные из JSON
            data = mapper.readValue(
                    path.toFile(),
                    GameSaveDto.class
            );

        } catch (IOException exception) {

            throw new GameException(
                    "Не удалось загрузить сохранение: "
                            + exception.getMessage()
            );
        }

        // Проверяем наличие необходимых данных
        if (data == null
                || data.world() == null
                || data.commands() == null
                || data.state() == null) {

            throw new GameException(
                    "Файл сохранения содержит неполные данные"
            );
        }

        GameSession session;

        try {

            // Создаём игру из исходного описания мира
            session = new GameSession(data.world());

            // Повторяем команды для восстановления состояния
            // и истории отменяемых действий
            for (String command : data.commands()) {
                session.execute(command);
            }

        } catch (GameException | IllegalArgumentException exception) {

            throw new GameException(
                    "Не удалось восстановить прохождение: "
                            + exception.getMessage()
            );
        }

        // Получаем восстановленное состояние
        GameSaveDto.StateSnapshot restored =
                createSnapshot(session.getState());

        // Проверяем совпадение с сохранённым состоянием
        if (!restored.equals(data.state())) {

            throw new GameException(
                    "Восстановленное состояние не совпадает с сохранением"
            );
        }

        return session;
    }

    /**
     * Создаёт снимок текущего состояния игры.
     *
     * @param state текущее состояние игры
     * @return снимок игрового состояния
     */
    public GameSaveDto.StateSnapshot createSnapshot(
            GameState state) {

        Map<String, List<String>> roomItems =
                new LinkedHashMap<>();

        Map<String, Map<String, Boolean>> lockedExits =
                new LinkedHashMap<>();

        // Получаем состояние всех комнат
        for (Room room : state.getRooms().values()) {

            // Сохраняем идентификаторы предметов в комнате
            List<String> items = room.getItems()
                    .stream()
                    .map(Item::getId)
                    .toList();

            roomItems.put(room.getId(), items);

            Map<String, Boolean> exits =
                    new LinkedHashMap<>();

            // Сохраняем состояние каждого выхода
            for (Map.Entry<Direction, Exit> entry
                    : room.getExits().entrySet()) {

                exits.put(
                        entry.getKey().name(),
                        entry.getValue().isLocked()
                );
            }

            lockedExits.put(room.getId(), exits);
        }

        // Сохраняем предметы из инвентаря игрока
        List<String> inventory = state.getPlayer()
                .getInventory()
                .stream()
                .map(Item::getId)
                .toList();

        // Получаем идентификаторы сработавших триггеров
        List<String> triggeredIds = state.getTriggers()
                .stream()
                .filter(Trigger::isTriggered)
                .map(Trigger::getId)
                .toList();

        // Формируем итоговый снимок состояния игры
        return new GameSaveDto.StateSnapshot(
                state.getPlayer().getCurrentRoomId(),
                inventory,
                roomItems,
                lockedExits,
                triggeredIds,
                state.isFinished(),
                state.isVictory()
        );
    }
}