package ru.oop.textworld.parser;

import ru.oop.textworld.command.Command;
import ru.oop.textworld.command.DropCommand;
import ru.oop.textworld.command.InventoryCommand;
import ru.oop.textworld.command.LookCommand;
import ru.oop.textworld.command.MoveCommand;
import ru.oop.textworld.command.TakeCommand;
import ru.oop.textworld.exception.InvalidCommandException;
import ru.oop.textworld.model.Direction;

import java.util.Locale;

public class CommandParser {

    public Command parse(String input) {

        if (input == null || input.isBlank()) {
            throw new InvalidCommandException(
                    "Команда не может быть пустой"
            );
        }

        String normalized =
                input.trim()
                        .toLowerCase(Locale.ROOT);

        String[] parts =
                normalized.split("\\s+", 2);

        String commandName = parts[0];

        String argument =
                parts.length > 1
                        ? parts[1].trim()
                        : null;

        // Преобразуем текстовую команду в объект паттерна Command
        return switch (commandName) {

            case "go" ->
                    new MoveCommand(
                            parseDirection(argument)
                    );

            case "take" ->
                    new TakeCommand(
                            requireArgument(
                                    argument,
                                    "Укажите предмет"
                            )
                    );

            case "drop" ->
                    new DropCommand(
                            requireArgument(
                                    argument,
                                    "Укажите предмет"
                            )
                    );

            case "look" ->
                    new LookCommand();

            case "inventory", "inv" ->
                    new InventoryCommand();

            default ->
                    throw new InvalidCommandException(
                            "Неизвестная команда: "
                                    + commandName
                    );
        };
    }

    private Direction parseDirection(String value) {

        String direction =
                requireArgument(
                        value,
                        "Укажите направление"
                );

        return switch (direction) {

            case "north", "n" ->
                    Direction.NORTH;

            case "south", "s" ->
                    Direction.SOUTH;

            case "east", "e" ->
                    Direction.EAST;

            case "west", "w" ->
                    Direction.WEST;

            case "up", "u" ->
                    Direction.UP;

            case "down", "d" ->
                    Direction.DOWN;

            default ->
                    throw new InvalidCommandException(
                            "Неизвестное направление: "
                                    + direction
                    );
        };
    }

    private String requireArgument(
            String argument,
            String message) {

        if (argument == null
                || argument.isBlank()) {

            throw new InvalidCommandException(
                    message
            );
        }

        return argument;
    }
}