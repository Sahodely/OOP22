package ru.oop.textworld.parser;

import ru.oop.textworld.command.Command;
import ru.oop.textworld.command.DropCommand;
import ru.oop.textworld.command.InventoryCommand;
import ru.oop.textworld.command.LookCommand;
import ru.oop.textworld.command.MoveCommand;
import ru.oop.textworld.command.TakeCommand;
import ru.oop.textworld.command.UndoCommand;
import ru.oop.textworld.command.UseCommand;
import ru.oop.textworld.exception.InvalidCommandException;
import ru.oop.textworld.model.Direction;
import ru.oop.textworld.service.CommandHistory;

import java.util.Locale;

public class CommandParser {

    private final CommandHistory history;

    public CommandParser(CommandHistory history) {

        if (history == null) {
            throw new IllegalArgumentException(
                    "История команд обязательна"
            );
        }

        this.history = history;
    }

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

        // Преобразуем введённый текст в конкретный объект Command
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

            case "use" ->
                    parseUseCommand(argument);

            case "look" ->
                    new LookCommand();

            case "inventory", "inv" ->
                    new InventoryCommand();

            case "undo" ->
                    new UndoCommand(history);

            default ->
                    throw new InvalidCommandException(
                            "Неизвестная команда: "
                                    + commandName
                    );
        };
    }

    private Command parseUseCommand(
            String argument) {

        String value =
                requireArgument(
                        argument,
                        "Укажите предмет и направление"
                );

        String[] parts =
                value.split("\\s+", 2);

        if (parts.length < 2) {
            throw new InvalidCommandException(
                    "Формат команды: use <предмет> <направление>"
            );
        }

        String itemName = parts[0];

        Direction direction =
                parseDirection(parts[1]);

        return new UseCommand(
                itemName,
                direction
        );
    }

    private Direction parseDirection(
            String value) {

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