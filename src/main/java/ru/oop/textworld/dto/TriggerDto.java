package ru.oop.textworld.dto;

import java.util.List;

/**
 * Хранит описание триггера из JSON.
 *
 * @param id идентификатор триггера
 * @param conditions условия срабатывания
 * @param message сообщение при срабатывании
 * @param victory является ли триггер победным
 */
public record TriggerDto(
        String id,
        List<ConditionDto> conditions,
        String message,
        boolean victory
) {

    /**
     * Хранит описание отдельного условия.
     *
     * @param type тип условия
     * @param targetId ID необходимой комнаты или предмета
     */
    public record ConditionDto(
            String type,
            String targetId
    ) {
    }
}