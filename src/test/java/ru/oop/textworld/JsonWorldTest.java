package ru.oop.textworld;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import ru.oop.textworld.dto.WorldDto;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class JsonWorldTest {

    // Проверяет правильность чтения игрового мира из JSON-файла
    @Test
    void readsWorldFromJson() throws IOException {

        // Создаём объект Jackson для работы с JSON
        ObjectMapper mapper =
                new ObjectMapper();

        // Читаем внешний файл и преобразуем его в объект WorldDto
        WorldDto world = mapper.readValue(
                Path.of("src/main/resources/world.json")
                        .toFile(),
                WorldDto.class
        );

        // Проверяем стартовую комнату игрока
        assertEquals(
                "hall",
                world.startRoomId()
        );

        // Проверяем количество комнат
        assertEquals(
                3,
                world.rooms().size()
        );

        // Проверяем количество предметов
        assertEquals(
                2,
                world.items().size()
        );

        // Проверяем количество триггеров
        assertEquals(
                1,
                world.triggers().size()
        );

        // Проверяем, что триггер является победным
        assertTrue(
                world.triggers().get(0).victory()
        );
    }
}