package ru.oop.textworld.dto;

import java.util.List;
import java.util.Map;

/**
 * Хранит данные сохранённого прохождения.
 *
 * @param world исходное описание мира
 * @param commands история выполненных команд
 * @param state текущее состояние игры
 */
public record GameSaveDto(
        WorldDto world,
        List<String> commands,
        StateSnapshot state
) {

    /**
     * Хранит снимок текущего состояния игрового мира.
     *
     * @param currentRoomId текущая комната игрока
     * @param inventory инвентарь игрока
     * @param roomItems предметы в комнатах
     * @param lockedExits состояние дверей
     * @param triggeredIds сработавшие триггеры
     * @param finished завершена ли игра
     * @param victory достигнута ли победа
     */
    public record StateSnapshot(
            String currentRoomId,
            List<String> inventory,
            Map<String, List<String>> roomItems,
            Map<String, Map<String, Boolean>> lockedExits,
            List<String> triggeredIds,
            boolean finished,
            boolean victory
    ) {
    }
}