package ru.oop.textworld.dto;

import java.util.List;

/**
 * Хранит описание игрового предмета из JSON.
 *
 * @param id идентификатор предмета
 * @param name название предмета
 * @param description описание предмета
 * @param features признаки предмета
 */
public record ItemDto(
        String id,
        String name,
        String description,
        List<String> features
) {
}