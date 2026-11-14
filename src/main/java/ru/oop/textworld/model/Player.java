package ru.oop.textworld.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Игрок текстового мира.
 * Хранит текущую комнату и инвентарь.
 */
public class Player {

    private String currentRoomId;

    private final List<Item> inventory =
            new ArrayList<>();

    /**
     * Создаёт игрока в указанной комнате.
     *
     * @param currentRoomId стартовая комната
     */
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

    /**
     * Возвращает ID текущей комнаты игрока.
     *
     * @return ID комнаты
     */
    public String getCurrentRoomId() {
        return currentRoomId;
    }

    /**
     * Изменяет текущую комнату игрока.
     *
     * @param currentRoomId новый ID комнаты
     */
    public void setCurrentRoomId(
            String currentRoomId) {

        if (currentRoomId == null
                || currentRoomId.isBlank()) {

            throw new IllegalArgumentException(
                    "ID комнаты не может быть пустым"
            );
        }

        this.currentRoomId =
                currentRoomId.trim();
    }

    /**
     * Добавляет предмет в инвентарь.
     *
     * @param item предмет
     */
    public void addItem(Item item) {

        if (item == null) {
            throw new IllegalArgumentException(
                    "Предмет обязателен"
            );
        }

        inventory.add(item);
    }

    /**
     * Удаляет предмет из инвентаря.
     *
     * @param item предмет
     * @return true, если предмет был удалён
     */
    public boolean removeItem(Item item) {
        return inventory.remove(item);
    }

    /**
     * Проверяет наличие предмета по его ID.
     *
     * @param itemId ID предмета
     * @return true, если предмет находится в инвентаре
     */
    public boolean hasItem(String itemId) {

        if (itemId == null) {
            return false;
        }

        // Проверяем наличие предмета в инвентаре по его ID
        return inventory.stream()
                .anyMatch(item ->
                        item.getId()
                                .equalsIgnoreCase(itemId));
    }

    /**
     * Ищет предмет в инвентаре по ID или названию.
     *
     * @param itemName название или ID предмета
     * @return найденный предмет или null
     */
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

    /**
     * Возвращает инвентарь игрока.
     *
     * @return неизменяемый список предметов
     */
    public List<Item> getInventory() {
        return Collections.unmodifiableList(
                inventory
        );
    }

    /**
     * Возвращает инвентарь,
     * отсортированный по названию предметов.
     *
     * @return отсортированный список предметов
     */
    public List<Item> getSortedInventory() {

        // Сортируем инвентарь по названию предметов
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