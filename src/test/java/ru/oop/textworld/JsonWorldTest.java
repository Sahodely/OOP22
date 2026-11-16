package ru.oop.textworld;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import ru.oop.textworld.dto.WorldDto;
import ru.oop.textworld.loader.JsonWorldLoader;
import ru.oop.textworld.model.Direction;
import ru.oop.textworld.model.GameState;
import ru.oop.textworld.model.ItemFeature;
import ru.oop.textworld.parser.CommandParser;
import ru.oop.textworld.service.CommandHistory;
import ru.oop.textworld.service.GameEngine;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class JsonWorldTest {

    private final Path worldPath =
            Path.of("src/main/resources/world.json");

    // Проверяет чтение описания мира из JSON
    @Test
    void readsWorldFromJson() throws IOException {

        ObjectMapper mapper = new ObjectMapper();

        // Читаем JSON-файл в объект WorldDto
        WorldDto world = mapper.readValue(
                worldPath.toFile(),
                WorldDto.class
        );

        // Проверяем основные данные игрового мира
        assertEquals("hall", world.startRoomId());
        assertEquals(3, world.rooms().size());
        assertEquals(2, world.items().size());
        assertEquals(1, world.triggers().size());

        assertTrue(world.triggers().get(0).victory());
    }

    // Проверяет создание комнат из JSON-файла
    @Test
    void loadsRoomsFromJson() {

        GameState state = loadWorld();

        // Все три комнаты должны существовать
        assertNotNull(state.getRoom("hall"));
        assertNotNull(state.getRoom("storage"));
        assertNotNull(state.getRoom("treasure"));

        assertEquals(3, state.getRooms().size());
    }

    // Проверяет стартовое положение игрока
    @Test
    void loadsPlayerStartRoom() {

        GameState state = loadWorld();

        // Игрок должен начинать игру в холле
        assertEquals(
                "hall",
                state.getPlayer().getCurrentRoomId()
        );
    }

    // Проверяет загрузку предметов и их признаков
    @Test
    void loadsItemsFromJson() {

        GameState state = loadWorld();

        var key = state.getRoom("hall")
                .findItem("old_key");

        // Проверяем наличие ключа и его признаки
        assertNotNull(key);
        assertTrue(key.hasFeature(ItemFeature.KEY));
        assertTrue(key.hasFeature(ItemFeature.TAKEABLE));

        assertNotNull(
                state.getRoom("treasure")
                        .findItem("artifact")
        );
    }

    // Проверяет загрузку запертой двери
    @Test
    void loadsLockedDoorFromJson() {

        GameState state = loadWorld();

        var exit = state.getRoom("hall")
                .getExit(Direction.NORTH);

        // Проверяем направление, состояние двери и ключ
        assertNotNull(exit);
        assertTrue(exit.isLocked());
        assertEquals("storage", exit.getTargetRoomId());
        assertEquals("old_key", exit.getRequiredKeyId());
    }

    // Проверяет полное прохождение мира, загруженного из JSON
    @Test
    void completesJsonWorld() {

        GameState state = loadWorld();

        CommandHistory history = new CommandHistory();
        CommandParser parser = new CommandParser(history);
        GameEngine engine = new GameEngine(history);

        // Выполняем последовательность команд до победы
        engine.execute(parser.parse("take old_key"), state);
        engine.execute(parser.parse("use old_key north"), state);
        engine.execute(parser.parse("go north"), state);
        engine.execute(parser.parse("go east"), state);
        engine.execute(parser.parse("take artifact"), state);

        // Проверяем итоговое состояние игры
        assertTrue(state.isFinished());
        assertTrue(state.isVictory());

        assertEquals(
                "treasure",
                state.getPlayer().getCurrentRoomId()
        );

        assertTrue(
                state.getPlayer().hasItem("artifact")
        );
    }

    // Загружает игровой мир для тестов
    private GameState loadWorld() {
        return new JsonWorldLoader().load(worldPath);
    }
}