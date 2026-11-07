package ru.oop.textworld.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GameState {

    private final Map<String, Room> rooms =
            new LinkedHashMap<>();

    private final List<Trigger> triggers =
            new ArrayList<>();

    private final Player player;

    private boolean finished;
    private boolean victory;

    public GameState(Player player) {

        if (player == null) {
            throw new IllegalArgumentException(
                    "Игрок обязателен"
            );
        }

        this.player = player;
    }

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

        rooms.put(room.getId(), room);
    }

    public Room getRoom(String roomId) {
        return rooms.get(roomId);
    }

    public Room getCurrentRoom() {

        // Получаем комнату по текущему положению игрока
        return rooms.get(
                player.getCurrentRoomId()
        );
    }

    public Map<String, Room> getRooms() {
        return Collections.unmodifiableMap(
                rooms
        );
    }

    public void addTrigger(Trigger trigger) {

        if (trigger == null) {
            throw new IllegalArgumentException(
                    "Триггер обязателен"
            );
        }

        triggers.add(trigger);
    }

    public List<Trigger> getTriggers() {
        return Collections.unmodifiableList(
                triggers
        );
    }

    public Player getPlayer() {
        return player;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isVictory() {
        return victory;
    }

    public void finishWithVictory() {

        // Победный триггер переводит игру в завершённое состояние
        finished = true;
        victory = true;
    }

    public void finishWithoutVictory() {
        finished = true;
        victory = false;
    }
}