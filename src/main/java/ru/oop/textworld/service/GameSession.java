package ru.oop.textworld.service;

import ru.oop.textworld.dto.WorldDto;
import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.loader.JsonWorldLoader;
import ru.oop.textworld.model.GameState;
import ru.oop.textworld.parser.CommandParser;

import java.util.ArrayList;
import java.util.List;

/**
 * Объединяет состояние игры, обработку команд
 * и журнал прохождения.
 */
public class GameSession {

    private final WorldDto world;
    private final GameState state;

    private final CommandHistory history;
    private final CommandParser parser;
    private final GameEngine engine;

    private final List<String> commands = new ArrayList<>();

    /**
     * Создаёт новую игровую сессию.
     *
     * @param world исходное описание игрового мира
     */
    public GameSession(WorldDto world) {

        this.world = world;

        // Создаём начальное состояние игрового мира
        this.state = new JsonWorldLoader().createState(world);

        // Создаём компоненты для выполнения команд
        this.history = new CommandHistory();
        this.parser = new CommandParser(history);
        this.engine = new GameEngine(history);
    }

    /**
     * Выполняет команду игрока и записывает её в журнал.
     *
     * @param input текст команды
     * @return список произошедших игровых событий
     */
    public List<GameEvent> execute(String input) {

        // Выполняем команду через игровой движок
        List<GameEvent> events = engine.execute(
                parser.parse(input),
                state
        );

        // Записываем только успешно выполненные команды
        commands.add(input.trim());

        return events;
    }

    /**
     * Возвращает текущее состояние игры.
     *
     * @return состояние игры
     */
    public GameState getState() {
        return state;
    }

    /**
     * Возвращает исходное описание игрового мира.
     *
     * @return описание мира
     */
    public WorldDto getWorld() {
        return world;
    }

    /**
     * Возвращает журнал выполненных команд.
     *
     * @return неизменяемый список команд
     */
    public List<String> getCommands() {
        return List.copyOf(commands);
    }
}
