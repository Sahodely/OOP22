package ru.oop.textworld;

import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.exception.GameException;
import ru.oop.textworld.loader.JsonWorldLoader;
import ru.oop.textworld.service.GameSaveService;
import ru.oop.textworld.service.GameSession;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Точка входа в консольную игру.
 */
public class Main {

    public static void main(String[] args) {

        JsonWorldLoader loader = new JsonWorldLoader();

        GameSaveService saveService = new GameSaveService();

        Path worldPath =
                Path.of("src/main/resources/world.json");

        Path savePath = Path.of("save.json");

        GameSession session;

        // Загружаем мир и создаём игровую сессию
        try {

            session = new GameSession(
                    loader.readWorld(worldPath)
            );

        } catch (GameException exception) {

            System.out.println(
                    "Ошибка загрузки: " + exception.getMessage()
            );

            return;
        }

        printCommands();

        try (Scanner scanner = new Scanner(System.in)) {

            while (true) {

                System.out.print("> ");

                // Проверяем наличие пользовательского ввода
                if (!scanner.hasNextLine()) {
                    break;
                }

                String input = scanner.nextLine().trim();

                // Завершаем работу программы
                if (input.equalsIgnoreCase("quit")) {

                    System.out.println("Игра завершена.");
                    break;
                }

                try {

                    // Сохраняем текущее прохождение
                    if (input.equalsIgnoreCase("save")) {

                        saveService.save(session, savePath);

                        System.out.println("Игра сохранена.");

                        continue;
                    }

                    // Восстанавливаем сохранённое прохождение
                    if (input.equalsIgnoreCase("load")) {

                        session = saveService.load(savePath);

                        System.out.println("Игра загружена.");

                        System.out.println(
                                "Текущая комната: "
                                        + session.getState()
                                        .getCurrentRoom()
                                        .getName()
                        );

                        if (session.getState().isVictory()) {

                            System.out.println(
                                    "Игра уже завершена победой."
                            );
                        }

                        continue;
                    }

                    // Выполняем обычную игровую команду
                    List<GameEvent> events =
                            session.execute(input);

                    // Выводим произошедшие игровые события
                    for (GameEvent event : events) {
                        System.out.println(event.message());
                    }

                    // Проверяем достижение победы
                    if (session.getState().isVictory()) {

                        System.out.println(
                                "========== ПОБЕДА =========="
                        );

                        System.out.println(
                                "Введите save, load или quit."
                        );
                    }

                } catch (GameException
                         | IllegalArgumentException exception) {

                    System.out.println(
                            "Ошибка: " + exception.getMessage()
                    );
                }
            }
        }
    }

    // Выводит список доступных команд
    private static void printCommands() {

        System.out.println(
                "========== ТЕКСТОВЫЙ МИР =========="
        );

        System.out.println("Команды:");
        System.out.println("look");
        System.out.println("go <направление>");
        System.out.println("take <предмет>");
        System.out.println("drop <предмет>");
        System.out.println("use <предмет> <направление>");
        System.out.println("inventory");
        System.out.println("undo");
        System.out.println("save");
        System.out.println("load");
        System.out.println("quit");

        System.out.println();
    }
}