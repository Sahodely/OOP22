package ru.oop.textworld.exception;

public class InvalidCommandException extends GameException {

    public InvalidCommandException(String message) {
        super(message);
    }
}