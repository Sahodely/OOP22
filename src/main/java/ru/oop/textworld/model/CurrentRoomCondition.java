package ru.oop.textworld.model;

/**
 * Условие нахождения игрока
 * в определённой комнате.
 */
public class CurrentRoomCondition
        implements Condition {

    private final String requiredRoomId;

    /**
     * Создаёт условие для указанной комнаты.
     *
     * @param requiredRoomId ID требуемой комнаты
     */
    public CurrentRoomCondition(
            String requiredRoomId) {

        if (requiredRoomId == null
                || requiredRoomId.isBlank()) {

            throw new IllegalArgumentException(
                    "ID комнаты обязателен"
            );
        }

        this.requiredRoomId =
                requiredRoomId.trim();
    }

    /**
     * Проверяет, находится ли игрок
     * в требуемой комнате.
     *
     * @param state состояние игры
     * @return true, если игрок находится в нужной комнате
     */
    @Override
    public boolean test(GameState state) {

        // Проверяем текущую комнату игрока
        return state.getPlayer()
                .getCurrentRoomId()
                .equalsIgnoreCase(requiredRoomId);
    }

    /**
     * Возвращает ID требуемой комнаты.
     *
     * @return ID комнаты
     */
    public String getRequiredRoomId() {
        return requiredRoomId;
    }
}