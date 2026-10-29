package ru.oop.textworld.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class Room {

    private final String id;
    private final String name;
    private final String description;

    private final Map<Direction, Exit> exits =
            new EnumMap<>(Direction.class);

    private final List<Item> items =
            new ArrayList<>();

    public Room(String id,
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

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void addExit(Direction direction,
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

    public Exit getExit(Direction direction) {
        return exits.get(direction);
    }

    public Map<Direction, Exit> getExits() {
        return Collections.unmodifiableMap(exits);
    }

    public void addItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException(
                    "Предмет обязателен"
            );
        }

        items.add(item);
    }

    public boolean removeItem(Item item) {
        return items.remove(item);
    }

    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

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