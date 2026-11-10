package ru.oop.textworld.exception;

public class WorldLoadException extends GameException {

    public WorldLoadException(String message) {
        super(message);
    }

    public WorldLoadException(String message, Throwable cause) {
        super(message + ": " + cause.getMessage());
    }
}