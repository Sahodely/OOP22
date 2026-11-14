package ru.oop.textworld.model;

/**
 * Выход из одной комнаты в другую.
 * Выход может быть заперт и требовать определённый ключ.
 */
public class Exit {

    private final String targetRoomId;
    private boolean locked;
    private final String requiredKeyId;

    /**
     * Создаёт обычный открытый выход.
     *
     * @param targetRoomId ID комнаты назначения
     */
    public Exit(String targetRoomId) {
        this(targetRoomId, false, null);
    }

    /**
     * Создаёт выход с возможностью запирания.
     *
     * @param targetRoomId ID комнаты назначения
     * @param locked true, если выход заперт
     * @param requiredKeyId ID необходимого ключа
     */
    public Exit(
            String targetRoomId,
            boolean locked,
            String requiredKeyId) {

        if (targetRoomId == null
                || targetRoomId.isBlank()) {

            throw new IllegalArgumentException(
                    "ID целевой комнаты не может быть пустым"
            );
        }

        if (locked
                && (requiredKeyId == null
                || requiredKeyId.isBlank())) {

            throw new IllegalArgumentException(
                    "Для запертого выхода должен быть указан ключ"
            );
        }

        this.targetRoomId =
                targetRoomId.trim();

        this.locked = locked;

        this.requiredKeyId =
                requiredKeyId == null
                        ? null
                        : requiredKeyId.trim();
    }

    /**
     * Возвращает ID комнаты назначения.
     *
     * @return ID комнаты
     */
    public String getTargetRoomId() {
        return targetRoomId;
    }

    /**
     * Проверяет, заперт ли выход.
     *
     * @return true, если выход заперт
     */
    public boolean isLocked() {
        return locked;
    }

    /**
     * Возвращает ID ключа, необходимого для открытия.
     *
     * @return ID ключа или null
     */
    public String getRequiredKeyId() {
        return requiredKeyId;
    }

    /**
     * Открывает выход.
     */
    public void unlock() {
        locked = false;
    }

    /**
     * Запирает выход.
     */
    public void lock() {
        locked = true;
    }
}