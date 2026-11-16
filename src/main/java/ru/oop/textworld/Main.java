package ru.oop.textworld;

import ru.oop.textworld.command.Command;
import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.exception.GameException;
import ru.oop.textworld.loader.JsonWorldLoader;
import ru.oop.textworld.model.GameState;
import ru.oop.textworld.parser.CommandParser;
import ru.oop.textworld.service.CommandHistory;
import ru.oop.textworld.service.GameEngine;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        JsonWorldLoader loader =
                new JsonWorldLoader();

        GameState state =
                loader.load(
                        Path.of(
                                "src/main/resources/world.json"
                        )
                );

        CommandHistory history =
                new CommandHistory();

        CommandParser parser =
                new CommandParser(history);

        GameEngine engine =
                new GameEngine(history);

        Scanner scanner =
                new Scanner(System.in);

        System.out.println(
                "========== ТЕКСТОВЫЙ МИР =========="
        );

        System.out.println(
                "Команды:"
        );

        System.out.println(
                "look"
        );

        System.out.println(
                "go north / south / east / west"
        );

        System.out.println(
                "take <предмет>"
        );

        System.out.println(
                "drop <предмет>"
        );

        System.out.println(
                "use <предмет> <направление>"
        );

        System.out.println(
                "inventory"
        );

        System.out.println(
                "undo"
        );

        System.out.println(
                "quit"
        );

        System.out.println();

        // Main отвечает только за ввод и вывод,
        // вся игровая логика остаётся в GameEngine и командах
        while (!state.isFinished()) {

            System.out.print("> ");

            String input =
                    scanner.nextLine();

            if (input.equalsIgnoreCase("quit")) {
                System.out.println(
                        "Игра завершена."
                );

                break;
            }

            try {

                Command command =
                        parser.parse(input);

                List<GameEvent> events =
                        engine.execute(
                                command,
                                state
                        );

                for (GameEvent event : events) {
                    System.out.println(
                            event.message()
                    );
                }

            } catch (GameException
                     | IllegalArgumentException exception) {

                System.out.println(
                        "Ошибка: "
                                + exception.getMessage()
                );
            }
        }

        if (state.isVictory()) {
            System.out.println();
            System.out.println(
                    "========== ПОБЕДА =========="
            );
        }
    }
}