package ru.oop.textworld;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.oop.textworld.dto.GameSaveDto;
import ru.oop.textworld.exception.GameException;
import ru.oop.textworld.loader.JsonWorldLoader;
import ru.oop.textworld.model.Direction;
import ru.oop.textworld.service.GameSaveService;
import ru.oop.textworld.service.GameSession;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameSaveTest {

    @TempDir
    Path tempDir;

    private final GameSaveService service =
            new GameSaveService();

    // Проверяет создание файла сохранения
    @Test
    void createsSaveFile() {

        GameSession session = createSession();

        Path path = tempDir.resolve("save.json");

        // Сохраняем игру во временный файл
        service.save(session, path);

        // Проверяем существование файла
        assertTrue(Files.exists(path));
    }

    // Проверяет сохранение изменённого состояния игры
    @Test
    void savesGameState() throws IOException {

        GameSession session = createSession();

        // Берём ключ, открываем дверь и переходим в кладовую
        session.execute("take old_key");
        session.execute("use old_key north");
        session.execute("go north");

        Path path = tempDir.resolve("save.json");

        service.save(session, path);

        // Читаем записанные данные
        GameSaveDto saved = new ObjectMapper().readValue(
                path.toFile(),
                GameSaveDto.class
        );

        // Проверяем текущую комнату игрока
        assertEquals(
                "storage",
                saved.state().currentRoomId()
        );

        // Проверяем наличие ключа в инвентаре
        assertTrue(
                saved.state().inventory().contains("old_key")
        );

        // Проверяем, что северная дверь открыта
        assertFalse(
                saved.state().lockedExits()
                        .get("hall").get("NORTH")
        );

        // Проверяем отсутствие ключа в холле
        assertFalse(
                saved.state().roomItems()
                        .get("hall").contains("old_key")
        );
    }

    // Проверяет сохранение журнала выполненных команд
    @Test
    void savesCommandHistory() throws IOException {

        GameSession session = createSession();

        // Берём предмет и отменяем действие
        session.execute("take old_key");
        session.execute("undo");

        Path path = tempDir.resolve("save.json");

        service.save(session, path);

        GameSaveDto saved = new ObjectMapper().readValue(
                path.toFile(),
                GameSaveDto.class
        );

        // Проверяем сохранение обеих команд
        assertEquals(
                List.of("take old_key", "undo"),
                saved.commands()
        );

        // После отмены инвентарь должен быть пустым
        assertTrue(
                saved.state().inventory().isEmpty()
        );
    }

    // Проверяет восстановление полного состояния игры
    @Test
    void restoresGameState() {

        GameSession original = createSession();

        // Изменяем начальное состояние игрового мира
        original.execute("take old_key");
        original.execute("use old_key north");
        original.execute("go north");

        Path path = tempDir.resolve("save.json");

        // Сохраняем игру и создаём восстановленную сессию
        service.save(original, path);

        GameSession restored = service.load(path);

        // Сравниваем состояния до и после загрузки
        assertEquals(
                service.createSnapshot(original.getState()),
                service.createSnapshot(restored.getState())
        );

        // Проверяем восстановление журнала команд
        assertEquals(
                original.getCommands(),
                restored.getCommands()
        );

        // Проверяем текущую комнату игрока
        assertEquals(
                "storage",
                restored.getState()
                        .getPlayer()
                        .getCurrentRoomId()
        );

        // Продолжаем игру после загрузки
        restored.execute("go east");
        restored.execute("take artifact");

        assertTrue(restored.getState().isVictory());
    }

    // Проверяет восстановление истории отменяемых действий
    @Test
    void restoresUndoHistory() {

        GameSession original = createSession();

        original.execute("take old_key");
        original.execute("use old_key north");
        original.execute("go north");

        Path path = tempDir.resolve("save.json");

        service.save(original, path);

        GameSession restored = service.load(path);

        // Отменяем перемещение игрока после загрузки
        restored.execute("undo");

        assertEquals(
                "hall",
                restored.getState()
                        .getPlayer()
                        .getCurrentRoomId()
        );

        // Отменяем открытие двери
        restored.execute("undo");

        assertTrue(
                restored.getState()
                        .getRoom("hall")
                        .getExit(Direction.NORTH)
                        .isLocked()
        );

        // Отменяем взятие ключа
        restored.execute("undo");

        assertFalse(
                restored.getState()
                        .getPlayer()
                        .hasItem("old_key")
        );

        // Проверяем возвращение ключа в комнату
        assertNotNull(
                restored.getState()
                        .getRoom("hall")
                        .findItem("old_key")
        );
    }

    // Проверяет восстановление завершённой победой игры
    @Test
    void restoresVictory() {

        GameSession original = createSession();

        // Выполняем полное прохождение игры
        original.execute("take old_key");
        original.execute("use old_key north");
        original.execute("go north");
        original.execute("go east");
        original.execute("take artifact");

        Path path = tempDir.resolve("save.json");

        service.save(original, path);

        GameSession restored = service.load(path);

        // Проверяем сохранение состояния победы
        assertTrue(restored.getState().isFinished());
        assertTrue(restored.getState().isVictory());

        // Проверяем состояние победного триггера
        assertTrue(
                restored.getState()
                        .getTriggers()
                        .get(0)
                        .isTriggered()
        );

        // Сравниваем полные состояния игры
        assertEquals(
                service.createSnapshot(original.getState()),
                service.createSnapshot(restored.getState())
        );
    }

    // Проверяет обнаружение неправильного состояния в сохранении
    @Test
    void rejectsChangedSnapshot() throws IOException {

        GameSession session = createSession();

        Path path = tempDir.resolve("save.json");

        service.save(session, path);

        ObjectMapper mapper = new ObjectMapper();

        ObjectNode saved =
                (ObjectNode) mapper.readTree(path.toFile());

        ObjectNode state =
                (ObjectNode) saved.get("state");

        // Изменяем комнату игрока непосредственно в файле
        state.put("currentRoomId", "treasure");

        mapper.writeValue(path.toFile(), saved);

        // Проверяем обнаружение несоответствия состояний
        GameException exception = assertThrows(
                GameException.class,
                () -> service.load(path)
        );

        assertTrue(
                exception.getMessage().contains("не совпадает")
        );
    }

    // Проверяет обработку повреждённого файла сохранения
    @Test
    void rejectsMalformedSave() throws IOException {

        Path path = tempDir.resolve("broken-save.json");

        // Записываем данные с неправильным синтаксисом JSON
        Files.writeString(path, "{ broken save");

        // Проверяем возникновение исключения при загрузке
        assertThrows(
                GameException.class,
                () -> service.load(path)
        );
    }

    // Создаёт новую игровую сессию для тестирования
    private GameSession createSession() {

        return new GameSession(
                new JsonWorldLoader().readWorld(
                        Path.of("src/main/resources/world.json")
                )
        );
    }
}