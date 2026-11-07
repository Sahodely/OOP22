package ru.oop.textworld.service;

import ru.oop.textworld.event.GameEvent;
import ru.oop.textworld.model.GameState;
import ru.oop.textworld.model.Trigger;

import java.util.ArrayList;
import java.util.List;

public class TriggerService {

    public List<GameEvent> checkTriggers(
            GameState state) {

        List<GameEvent> events =
                new ArrayList<>();

        for (Trigger trigger : state.getTriggers()) {

            if (trigger.isTriggered()) {
                continue;
            }

            // После каждого действия проверяем условия всех активных триггеров
            if (trigger.isSatisfied(state)) {

                GameEvent event =
                        trigger.fire(state);

                if (event != null) {
                    events.add(event);
                }
            }
        }

        return List.copyOf(events);
    }
}