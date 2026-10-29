package ru.oop.textworld.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Player {

    private String currentRoomId;

    private final List<Item> inventory =
            new ArrayList<>();

    public Player(String currentRoomId) {

        if (currentRoomId == null
                || currentRoomId.isBlank()) {

            throw new IllegalArgumentException(
                    "Текущая комната игрока не может быть пустой"
            );
        }

        this.currentRoomId =
                currentRoomId.trim();
    }

    public String getCurrentRoomId() {
        return currentRoomId;
    }

    public void setCurrentRoomId(String currentRoomId) {

        if (currentRoomId == null
                || currentRoomId.isBlank()) {

            throw new IllegalArgumentException(
                    "ID комнаты не может быть пустым"
            );
        }

        this.currentRoomId =
                currentRoomId.trim();
    }

    public void addItem(Item item) {

        if (item == null) {
            throw new IllegalArgumentException(
                    "Предмет обязателен"
            );
        }

        inventory.add(item);
    }

    public boolean removeItem(Item item) {
        return inventory.remove(item);
    }

    public boolean hasItem(String itemId) {

        if (itemId == null) {
            return false;
        }

        return inventory.stream()
                .anyMatch(item ->
                        item.getId()
                                .equalsIgnoreCase(itemId));
    }

    public Item findItem(String itemName) {

        if (itemName == null) {
            return null;
        }

        return inventory.stream()
                .filter(item ->
                        item.getName()
                                .equalsIgnoreCase(itemName)
                                || item.getId()
                                .equalsIgnoreCase(itemName))
                .findFirst()
                .orElse(null);
    }

    public List<Item> getInventory() {
        return Collections.unmodifiableList(
                inventory
        );
    }

    public List<Item> getSortedInventory() {

        return inventory.stream()
                .sorted(
                        Comparator.comparing(
                                Item::getName,
                                String.CASE_INSENSITIVE_ORDER
                        )
                )
                .toList();
    }
}