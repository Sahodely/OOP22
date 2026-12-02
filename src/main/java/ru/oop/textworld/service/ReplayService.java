package ru.oop.textworld.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.oop.textworld.dto.WorldDto;
import ru.oop.textworld.exception.GameException;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Выполняет запись и воспроизведение
 * последовательности игровых команд.
 */
public class ReplayService {

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Записывает выполненные игровые команды в JSON-файл.
     *
     * @param session текущая игровая сессия
     * @param path путь к файлу прохождения
     */
    public void record(GameSession session, Path path) {

        try {

            // Записываем журнал выполненных команд
            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(
                            path.toFile(),
                            session.getCommands()
                    );

        } catch (IOException exception) {

            throw new GameException(
                    "Не удалось записать прохождение: "
                            + exception.getMessage()
            );
        }
    }

    /**
     * Воспроизводит записанное прохождение с начала игры.
     *
     * @param world исходное описание игрового мира
     * @param path путь к файлу прохождения
     * @return игровая сессия после выполнения всех команд
     */
    public GameSession replay(WorldDto world, Path path) {

        JsonNode commands;

        try {

            // Читаем записанную последовательность команд
            commands = mapper.readTree(path.toFile());

        } catch (IOException exception) {

            throw new GameException(
                    "Не удалось прочитать прохождение: "
                            + exception.getMessage()
            );
        }

        // Проверяем правильность структуры файла
        if (commands == null || !commands.isArray()) {

            throw new GameException(
                    "Файл прохождения должен содержать массив команд"
            );
        }

        // Создаём новую игру в начальном состоянии
        GameSession session = new GameSession(world);

        int commandNumber = 0;

        // Последовательно выполняем записанные команды
        for (JsonNode command : commands) {

            commandNumber++;

            // Проверяем, что команда является строкой
            if (!command.isTextual()) {

                throw new GameException(
                        "Некорректная команда №" + commandNumber
                );
            }

            try {

                session.execute(command.asText());

            } catch (GameException
                     | IllegalArgumentException exception) {

                throw new GameException(
                        "Ошибка команды №" + commandNumber
                                + ": " + command.asText()
                                + ". " + exception.getMessage()
                );
            }
        }

        return session;
    }
}