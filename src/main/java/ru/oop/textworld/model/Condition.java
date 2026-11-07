package ru.oop.textworld.model;

@FunctionalInterface
public interface Condition {

    boolean test(GameState state);
}