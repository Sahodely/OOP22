package ru.oop.textworld.model;

import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.event.GameEventType;

import java.util.List;

/**
 * Игровой триггер, который срабатывает
 * при выполнении всех заданных условий.
 */
public class Trigger {

    private final String id;
    private final List<Condition> conditions;
    private final String message;
    private final boolean victory;

    private boolean triggered;

    /**
     * Создаёт игровой триггер.
     *
     * @param id ID триггера
     * @param conditions условия срабатывания
     * @param message сообщение события
     * @param victory является ли триггер победным
     */
    public Trigger(
            String id,
            List<Condition> conditions,
            String message,
            boolean victory) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "ID триггера обязателен"
            );
        }

        if (conditions == null
                || conditions.isEmpty()) {

            throw new IllegalArgumentException(
                    "У триггера должно быть хотя бы одно условие"
            );
        }

        this.id = id.trim();
        this.conditions =
                List.copyOf(conditions);

        this.message =
                message == null
                        ? ""
                        : message.trim();

        this.victory = victory;
    }

    /**
     * Проверяет выполнение всех условий триггера.
     *
     * @param state состояние игры
     * @return true, если все условия выполнены
     */
    public boolean isSatisfied(
            GameState state) {

        // Все условия должны выполняться одновременно
        return conditions.stream()
                .allMatch(condition ->
                        condition.test(state));
    }

    /**
     * Запускает триггер.
     *
     * @param state состояние игры
     * @return созданное игровое событие или null
     */
    public GameEvent fire(
            GameState state) {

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

    /**
     * Возвращает ID триггера.
     *
     * @return ID триггера
     */
    public String getId() {
        return id;
    }

    /**
     * Возвращает условия триггера.
     *
     * @return список условий
     */
    public List<Condition> getConditions() {
        return conditions;
    }

    /**
     * Проверяет, является ли триггер победным.
     *
     * @return true для победного триггера
     */
    public boolean isVictory() {
        return victory;
    }

    /**
     * Проверяет, срабатывал ли триггер ранее.
     *
     * @return true, если триггер уже сработал
     */
    public boolean isTriggered() {
        return triggered;
    }

    /**
     * Возвращает сообщение триггера.
     *
     * @return сообщение
     */
    public String getMessage() {
        return message;
    }
}