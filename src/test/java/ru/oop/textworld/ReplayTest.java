package ru.oop.textworld;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.oop.textworld.dto.WorldDto;
import ru.oop.textworld.exception.GameException;
import ru.oop.textworld.loader.JsonWorldLoader;
import ru.oop.textworld.service.GameSaveService;
import ru.oop.textworld.service.GameSession;
import ru.oop.textworld.service.ReplayService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ReplayTest {

    @TempDir
    Path tempDir;

    private final ReplayService service =
            new ReplayService();

    // Проверяет полное прохождение игры из внешнего файла
    @Test
    void replaysWinningWalkthrough() {

        WorldDto world = loadWorld();

        Path path = Path.of(
                "src/test/resources/winning-walkthrough.json"
        );

        // Автоматически выполняем записанные команды
        GameSession session = service.replay(world, path);

        // Проверяем достижение победы
        assertTrue(session.getState().isFinished());
        assertTrue(session.getState().isVictory());

        // Проверяем итоговое положение игрока
        assertEquals(
                "treasure",
                session.getState()
                        .getPlayer()
                        .getCurrentRoomId()
        );

        // Артефакт должен находиться в инвентаре
        assertTrue(
                session.getState()
                        .getPlayer()
                        .hasItem("artifact")
        );

        // Проверяем количество выполненных команд
        assertEquals(8, session.getCommands().size());
    }

    // Проверяет запись только успешно выполненных команд
    @Test
    void recordsOnlySuccessfulCommands() throws IOException {

        GameSession session = new GameSession(loadWorld());

        // Пытаемся пройти через запертую дверь
        assertThrows(
                GameException.class,
                () -> session.execute("go north")
        );

        // Выполняем две правильные команды
        session.execute("take old_key");
        session.execute("undo");

        Path path = tempDir.resolve("walkthrough.json");

        // Записываем журнал прохождения
        service.record(session, path);

        assertTrue(Files.exists(path));

        // Читаем сохранённую последовательность
        String[] commands = new ObjectMapper().readValue(
                path.toFile(),
                String[].class
        );

        // Неудачная команда не должна попасть в файл
        assertArrayEquals(
                new String[]{"take old_key", "undo"},
                commands
        );
    }

    // Проверяет запись и повторное воспроизведение игры
    @Test
    void replaysRecordedWalkthrough() {

        WorldDto world = loadWorld();

        GameSession original = new GameSession(world);

        // Выполняем прохождение с отменой перемещения
        original.execute("take old_key");
        original.execute("use old_key north");
        original.execute("go north");
        original.execute("undo");
        original.execute("go north");
        original.execute("go east");
        original.execute("take artifact");

        Path path = tempDir.resolve("walkthrough.json");

        // Записываем и повторяем прохождение
        service.record(original, path);

        GameSession restored = service.replay(world, path);

        GameSaveService saveService = new GameSaveService();

        // Сравниваем состояния двух игровых сессий
        assertEquals(
                saveService.createSnapshot(original.getState()),
                saveService.createSnapshot(restored.getState())
        );

        // Проверяем совпадение последовательностей команд
        assertEquals(
                original.getCommands(),
                restored.getCommands()
        );

        assertTrue(restored.getState().isVictory());
    }

    // Проверяет воспроизведение пустого прохождения
    @Test
    void replaysEmptyWalkthrough() throws IOException {

        Path path = writeCommands(List.of());

        // Воспроизводим файл без команд
        GameSession session = service.replay(
                loadWorld(),
                path
        );

        // Игра должна остаться в начальном состоянии
        assertEquals(
                "hall",
                session.getState()
                        .getPlayer()
                        .getCurrentRoomId()
        );

        assertTrue(
                session.getState()
                        .getPlayer()
                        .getInventory()
                        .isEmpty()
        );

        assertFalse(session.getState().isFinished());
    }

    // Проверяет ошибку при выполнении невозможной команды
    @Test
    void rejectsInvalidCommand() throws IOException {

        Path path = writeCommands(
                List.of("take old_key", "go north")
        );

        // Вторая команда невозможна без открытия двери
        GameException exception = assertThrows(
                GameException.class,
                () -> service.replay(loadWorld(), path)
        );

        // Проверяем номер ошибочной команды
        assertTrue(
                exception.getMessage().contains("№2")
        );
    }

    // Проверяет обработку повреждённого JSON-файла
    @Test
    void rejectsMalformedWalkthrough() throws IOException {

        Path path = tempDir.resolve("broken.json");

        // Создаём файл с неправильным синтаксисом
        Files.writeString(path, "[ broken json");

        // Воспроизведение должно завершиться исключением
        assertThrows(
                GameException.class,
                () -> service.replay(loadWorld(), path)
        );
    }

    // Проверяет запрет неправильного типа команды
    @Test
    void rejectsNonTextCommand() throws IOException {

        Path path = tempDir.resolve("wrong-command.json");

        // Вместо текста команды записываем число
        Files.writeString(path, "[\"look\", 123]");

        GameException exception = assertThrows(
                GameException.class,
                () -> service.replay(loadWorld(), path)
        );

        // Проверяем обнаружение неправильной команды
        assertTrue(
                exception.getMessage().contains("№2")
        );
    }

    // Проверяет правильность структуры файла прохождения
    @Test
    void rejectsInvalidWalkthroughStructure() throws IOException {

        Path path = tempDir.resolve("wrong-structure.json");

        // Вместо массива команд записываем объект
        Files.writeString(
                path,
                "{\"command\": \"look\"}"
        );

        GameException exception = assertThrows(
                GameException.class,
                () -> service.replay(loadWorld(), path)
        );

        // Проверяем сообщение о неправильной структуре
        assertTrue(
                exception.getMessage().contains("массив")
        );
    }

    // Загружает исходное описание игрового мира
    private WorldDto loadWorld() {

        return new JsonWorldLoader().readWorld(
                Path.of("src/main/resources/world.json")
        );
    }

    // Записывает тестовую последовательность команд
    private Path writeCommands(
            List<String> commands) throws IOException {

        Path path = tempDir.resolve("walkthrough.json");

        new ObjectMapper().writeValue(
                path.toFile(),
                commands
        );

        return path;
    }
}