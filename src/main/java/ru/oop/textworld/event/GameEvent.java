package ru.oop.textworld.event;

public record GameEvent(
        GameEventType type,
        String message
) {
}