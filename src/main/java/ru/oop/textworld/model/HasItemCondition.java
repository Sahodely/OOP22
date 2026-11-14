package ru.oop.textworld.model;

/**
 * Условие наличия определённого предмета
 * в инвентаре игрока.
 */
public class HasItemCondition
        implements Condition {

    private final String requiredItemId;

    /**
     * Создаёт условие наличия предмета.
     *
     * @param requiredItemId ID требуемого предмета
     */
    public HasItemCondition(
            String requiredItemId) {

        if (requiredItemId == null
                || requiredItemId.isBlank()) {

            throw new IllegalArgumentException(
                    "ID предмета обязателен"
            );
        }

        this.requiredItemId =
                requiredItemId.trim();
    }

    /**
     * Проверяет наличие предмета
     * в инвентаре игрока.
     *
     * @param state состояние игры
     * @return true, если предмет есть у игрока
     */
    @Override
    public boolean test(GameState state) {

        // Проверяем инвентарь игрока
        return state.getPlayer()
                .hasItem(requiredItemId);
    }

    /**
     * Возвращает ID требуемого предмета.
     *
     * @return ID предмета
     */
    public String getRequiredItemId() {
        return requiredItemId;
    }
}