package ru.oop.textworld.model;

public class Exit {

    private final String targetRoomId;
    private boolean locked;
    private final String requiredKeyId;

    public Exit(String targetRoomId) {
        this(targetRoomId, false, null);
    }

    public Exit(String targetRoomId,
                boolean locked,
                String requiredKeyId) {

        if (targetRoomId == null || targetRoomId.isBlank()) {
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

        this.targetRoomId = targetRoomId.trim();
        this.locked = locked;

        this.requiredKeyId =
                requiredKeyId == null
                        ? null
                        : requiredKeyId.trim();
    }

    public String getTargetRoomId() {
        return targetRoomId;
    }

    public boolean isLocked() {
        return locked;
    }

    public String getRequiredKeyId() {
        return requiredKeyId;
    }

    public void unlock() {
        locked = false;
    }

    public void lock() {
        locked = true;
    }
}