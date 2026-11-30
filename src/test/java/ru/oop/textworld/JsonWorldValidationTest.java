package ru.oop.textworld;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.oop.textworld.exception.WorldLoadException;
import ru.oop.textworld.loader.JsonWorldLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class JsonWorldValidationTest {

    @TempDir
    Path tempDir;

    private final ObjectMapper mapper = new ObjectMapper();

    // Проверяет ошибку при отсутствии комнаты назначения
    @Test
    void rejectsMissingTargetRoom() throws IOException {

        ObjectNode world = readWorld();

        ObjectNode exit = (ObjectNode) world
                .get("rooms").get(0)
                .get("exits").get("NORTH");

        // Указываем несуществующую комнату
        exit.put("targetRoomId", "basement");

        WorldLoadException exception = loadInvalidWorld(world);

        // Проверяем наличие ID комнаты в сообщении об ошибке
        assertTrue(
                exception.getMessage().contains("basement")
        );
    }

    // Проверяет ошибку при отсутствии стартовой комнаты
    @Test
    void rejectsMissingStartRoom() throws IOException {

        ObjectNode world = readWorld();

        // Указываем неправильную стартовую комнату
        world.put("startRoomId", "unknown");

        WorldLoadException exception = loadInvalidWorld(world);

        // Проверяем сообщение об ошибке
        assertTrue(
                exception.getMessage().contains("unknown")
        );
    }

    // Проверяет ошибку при указании несуществующего ключа
    @Test
    void rejectsMissingKey() throws IOException {

        ObjectNode world = readWorld();

        ObjectNode exit = (ObjectNode) world
                .get("rooms").get(0)
                .get("exits").get("NORTH");

        // Заменяем правильный ключ на несуществующий
        exit.put("requiredKeyId", "unknown_key");

        WorldLoadException exception = loadInvalidWorld(world);

        // Проверяем наличие ID отсутствующего ключа
        assertTrue(
                exception.getMessage().contains("unknown_key")
        );
    }

    // Проверяет ссылку на отсутствующий предмет
    @Test
    void rejectsMissingItem() throws IOException {

        ObjectNode world = readWorld();

        ObjectNode room =
                (ObjectNode) world.get("rooms").get(0);

        // Добавляем в комнату несуществующий предмет
        room.putArray("items").add("unknown_item");

        WorldLoadException exception = loadInvalidWorld(world);

        // Проверяем сообщение об отсутствующем предмете
        assertTrue(
                exception.getMessage().contains("unknown_item")
        );
    }

    // Проверяет запрет размещения одного предмета дважды
    @Test
    void rejectsDuplicateItemPlacement() throws IOException {

        ObjectNode world = readWorld();

        ObjectNode room =
                (ObjectNode) world.get("rooms").get(1);

        // Помещаем один и тот же ключ ещё в одну комнату
        room.putArray("items").add("old_key");

        WorldLoadException exception = loadInvalidWorld(world);

        // Проверяем обнаружение повторного размещения
        assertTrue(
                exception.getMessage().contains("несколько раз")
        );
    }

    // Проверяет ссылку на несуществующую комнату в триггере
    @Test
    void rejectsInvalidTriggerCondition() throws IOException {

        ObjectNode world = readWorld();

        ObjectNode condition = (ObjectNode) world
                .get("triggers").get(0)
                .get("conditions").get(0);

        // Изменяем комнату в условии победы
        condition.put("targetId", "unknown_room");

        WorldLoadException exception = loadInvalidWorld(world);

        // Проверяем обнаружение неправильного условия
        assertTrue(
                exception.getMessage().contains("unknown_room")
        );
    }

    // Проверяет обработку повреждённого JSON-файла
    @Test
    void rejectsMalformedJson() throws IOException {

        Path path = tempDir.resolve("broken.json");

        // Создаём файл с неправильным синтаксисом JSON
        Files.writeString(path, "{ invalid json");

        // Проверяем возникновение исключения при загрузке
        assertThrows(
                WorldLoadException.class,
                () -> new JsonWorldLoader().load(path)
        );
    }

    // Читает правильный JSON для подготовки тестовых данных
    private ObjectNode readWorld() throws IOException {

        return (ObjectNode) mapper.readTree(
                Path.of("src/main/resources/world.json")
                        .toFile()
        );
    }

    // Записывает изменённый мир и проверяет ошибку загрузки
    private WorldLoadException loadInvalidWorld(
            ObjectNode world) throws IOException {

        Path path = tempDir.resolve("invalid-world.json");

        // Записываем неправильный мир во временный файл
        mapper.writeValue(path.toFile(), world);

        // Проверяем возникновение исключения
        return assertThrows(
                WorldLoadException.class,
                () -> new JsonWorldLoader().load(path)
        );
    }
}