package ru.oop.textworld.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Комната игрового мира.
 * Содержит выходы и предметы.
 */
public class Room {

    private final String id;
    private final String name;
    private final String description;

    private final Map<Direction, Exit> exits =
            new EnumMap<>(Direction.class);

    private final List<Item> items =
            new ArrayList<>();

    /**
     * Создаёт комнату.
     *
     * @param id уникальный ID комнаты
     * @param name название комнаты
     * @param description описание комнаты
     */
    public Room(
            String id,
            String name,
            String description) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "ID комнаты не может быть пустым"
            );
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Название комнаты не может быть пустым"
            );
        }

        this.id = id.trim();
        this.name = name.trim();
        this.description =
                description == null
                        ? ""
                        : description.trim();
    }

    /**
     * Возвращает ID комнаты.
     *
     * @return ID комнаты
     */
    public String getId() {
        return id;
    }

    /**
     * Возвращает название комнаты.
     *
     * @return название комнаты
     */
    public String getName() {
        return name;
    }

    /**
     * Возвращает описание комнаты.
     *
     * @return описание комнаты
     */
    public String getDescription() {
        return description;
    }

    /**
     * Добавляет выход из комнаты.
     *
     * @param direction направление
     * @param exit описание выхода
     */
    public void addExit(
            Direction direction,
            Exit exit) {

        if (direction == null) {
            throw new IllegalArgumentException(
                    "Направление обязательно"
            );
        }

        if (exit == null) {
            throw new IllegalArgumentException(
                    "Выход обязателен"
            );
        }

        exits.put(direction, exit);
    }

    /**
     * Возвращает выход в указанном направлении.
     *
     * @param direction направление
     * @return выход или null, если его нет
     */
    public Exit getExit(Direction direction) {
        return exits.get(direction);
    }

    /**
     * Возвращает все выходы комнаты.
     *
     * @return неизменяемая карта выходов
     */
    public Map<Direction, Exit> getExits() {
        return Collections.unmodifiableMap(exits);
    }

    /**
     * Добавляет предмет в комнату.
     *
     * @param item предмет
     */
    public void addItem(Item item) {

        if (item == null) {
            throw new IllegalArgumentException(
                    "Предмет обязателен"
            );
        }

        items.add(item);
    }

    /**
     * Удаляет предмет из комнаты.
     *
     * @param item удаляемый предмет
     * @return true, если предмет был удалён
     */
    public boolean removeItem(Item item) {
        return items.remove(item);
    }

    /**
     * Возвращает предметы комнаты.
     *
     * @return неизменяемый список предметов
     */
    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Ищет предмет по ID или названию.
     *
     * @param itemName название или ID предмета
     * @return найденный предмет или null
     */
    public Item findItem(String itemName) {

        if (itemName == null) {
            return null;
        }

        return items.stream()
                .filter(item ->
                        item.getName()
                                .equalsIgnoreCase(itemName)
                                || item.getId()
                                .equalsIgnoreCase(itemName))
                .findFirst()
                .orElse(null);
    }

    @Override
    public String toString() {
        return name;
    }
}