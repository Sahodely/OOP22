package ru.oop.textworld.dto;

import java.util.List;

/**
 * Хранит полное описание игрового мира из JSON.
 *
 * @param startRoomId ID стартовой комнаты
 * @param rooms список комнат
 * @param items список предметов
 * @param triggers список триггеров
 */
public record WorldDto(
        String startRoomId,
        List<RoomDto> rooms,
        List<ItemDto> items,
        List<TriggerDto> triggers
) {
}