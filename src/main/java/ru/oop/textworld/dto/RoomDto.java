package ru.oop.textworld.dto;

import java.util.List;
import java.util.Map;

/**
 * Хранит описание комнаты из JSON.
 *
 * @param id идентификатор комнаты
 * @param name название комнаты
 * @param description описание комнаты
 * @param items идентификаторы предметов в комнате
 * @param exits выходы в другие комнаты
 */
public record RoomDto(
        String id,
        String name,
        String description,
        List<String> items,
        Map<String, ExitDto> exits
) {
}