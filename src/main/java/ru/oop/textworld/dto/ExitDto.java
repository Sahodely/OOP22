package ru.oop.textworld.dto;

/**
 * Хранит описание выхода из комнаты.
 *
 * @param targetRoomId ID комнаты назначения
 * @param locked состояние двери
 * @param requiredKeyId ID ключа для открытия двери
 */
public record ExitDto(
        String targetRoomId,
        boolean locked,
        String requiredKeyId
) {
}