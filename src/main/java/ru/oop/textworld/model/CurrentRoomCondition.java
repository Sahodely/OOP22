package ru.oop.textworld.model;

public class CurrentRoomCondition implements Condition {

    private final String requiredRoomId;

    public CurrentRoomCondition(String requiredRoomId) {

        if (requiredRoomId == null || requiredRoomId.isBlank()) {
            throw new IllegalArgumentException(
                    "ID комнаты обязателен"
            );
        }

        this.requiredRoomId = requiredRoomId.trim();
    }

    @Override
    public boolean test(GameState state) {

        // Проверяем, находится ли игрок в нужной комнате
        return state.getPlayer()
                .getCurrentRoomId()
                .equalsIgnoreCase(requiredRoomId);
    }

    public String getRequiredRoomId() {
        return requiredRoomId;
    }
}