package ru.oop.textworld.model;

public class HasItemCondition implements Condition {

    private final String requiredItemId;

    public HasItemCondition(String requiredItemId) {

        if (requiredItemId == null || requiredItemId.isBlank()) {
            throw new IllegalArgumentException(
                    "ID предмета обязателен"
            );
        }

        this.requiredItemId = requiredItemId.trim();
    }

    @Override
    public boolean test(GameState state) {

        // Условие выполнено, если нужный предмет есть в инвентаре
        return state.getPlayer()
                .hasItem(requiredItemId);
    }

    public String getRequiredItemId() {
        return requiredItemId;
    }
}