package ru.oop.textworld.model;

import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.event.GameEventType;

import java.util.List;

public class Trigger {

    private final String id;
    private final List<Condition> conditions;
    private final String message;
    private final boolean victory;

    private boolean triggered;

    public Trigger(String id,
                   List<Condition> conditions,
                   String message,
                   boolean victory) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "ID триггера обязателен"
            );
        }

        if (conditions == null || conditions.isEmpty()) {
            throw new IllegalArgumentException(
                    "У триггера должно быть хотя бы одно условие"
            );
        }

        this.id = id.trim();
        this.conditions = List.copyOf(conditions);
        this.message =
                message == null ? "" : message.trim();
        this.victory = victory;
    }

    public boolean isSatisfied(GameState state) {

        // Триггер срабатывает только тогда, когда выполнены все условия
        return conditions.stream()
                .allMatch(condition ->
                        condition.test(state));
    }

    public GameEvent fire(GameState state) {

        if (triggered) {
            return null;
        }

        triggered = true;

        // Победный триггер завершает игру
        if (victory) {
            state.finishWithVictory();

            return new GameEvent(
                    GameEventType.VICTORY,
                    message
            );
        }

        return new GameEvent(
                GameEventType.TRIGGERED,
                message
        );
    }

    public String getId() {
        return id;
    }

    public List<Condition> getConditions() {
        return conditions;
    }

    public boolean isVictory() {
        return victory;
    }

    public boolean isTriggered() {
        return triggered;
    }

    public String getMessage() {
        return message;
    }
}