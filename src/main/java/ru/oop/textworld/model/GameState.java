package ru.oop.textworld.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Содержит текущее состояние игрового мира.
 */
public class GameState {

    private final Map<String, Room> rooms =
            new LinkedHashMap<>();

    private final List<Trigger> triggers =
            new ArrayList<>();

    private final Player player;

    private boolean finished;
    private boolean victory;

    /**
     * Создаёт состояние игры.
     *
     * @param player игрок
     */
    public GameState(Player player) {

        if (player == null) {
            throw new IllegalArgumentException(
                    "Игрок обязателен"
            );
        }

        this.player = player;
    }

    /**
     * Добавляет комнату в игровой мир.
     *
     * @param room комната
     */
    public void addRoom(Room room) {

        if (room == null) {
            throw new IllegalArgumentException(
                    "Комната обязательна"
            );
        }

        if (rooms.containsKey(room.getId())) {
            throw new IllegalArgumentException(
                    "Комната с ID "
                            + room.getId()
                            + " уже существует"
            );
        }

        rooms.put(
                room.getId(),
                room
        );
    }

    /**
     * Возвращает комнату по ID.
     *
     * @param roomId ID комнаты
     * @return комната или null
     */
    public Room getRoom(String roomId) {
        return rooms.get(roomId);
    }

    /**
     * Возвращает комнату,
     * в которой находится игрок.
     *
     * @return текущая комната игрока
     */
    public Room getCurrentRoom() {

        // Находим комнату по текущему ID игрока
        return rooms.get(
                player.getCurrentRoomId()
        );
    }

    /**
     * Возвращает все комнаты мира.
     *
     * @return неизменяемая карта комнат
     */
    public Map<String, Room> getRooms() {
        return Collections.unmodifiableMap(
                rooms
        );
    }

    /**
     * Добавляет триггер в игру.
     *
     * @param trigger триггер
     */
    public void addTrigger(
            Trigger trigger) {

        if (trigger == null) {
            throw new IllegalArgumentException(
                    "Триггер обязателен"
            );
        }

        triggers.add(trigger);
    }

    /**
     * Возвращает игровые триггеры.
     *
     * @return неизменяемый список триггеров
     */
    public List<Trigger> getTriggers() {
        return Collections.unmodifiableList(
                triggers
        );
    }

    /**
     * Возвращает игрока.
     *
     * @return игрок
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Проверяет завершение игры.
     *
     * @return true, если игра завершена
     */
    public boolean isFinished() {
        return finished;
    }

    /**
     * Проверяет, завершилась ли игра победой.
     *
     * @return true при победе
     */
    public boolean isVictory() {
        return victory;
    }

    /**
     * Завершает игру победой.
     */
    public void finishWithVictory() {

        // Сохраняем результат завершения игры
        finished = true;
        victory = true;
    }

    /**
     * Завершает игру без победы.
     */
    public void finishWithoutVictory() {

        finished = true;
        victory = false;
    }
}