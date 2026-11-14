package ru.oop.textworld.model;

/**
 * Условие, которое может проверяться
 * относительно текущего состояния игры.
 */
@FunctionalInterface
public interface Condition {

    /**
     * Проверяет выполнение условия.
     *
     * @param state текущее состояние игры
     * @return true, если условие выполнено
     */
    boolean test(GameState state);
}