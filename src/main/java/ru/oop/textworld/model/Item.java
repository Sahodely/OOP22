package ru.oop.textworld.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Игровой предмет с названием, описанием и набором признаков.
 */
public class Item {

    private final String id;
    private final String name;
    private final String description;
    private final Set<ItemFeature> features;

    /**
     * Создаёт игровой предмет.
     *
     * @param id уникальный идентификатор предмета
     * @param name название предмета
     * @param description описание предмета
     * @param features признаки предмета
     */
    public Item(
            String id,
            String name,
            String description,
            Set<ItemFeature> features) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "ID предмета не может быть пустым"
            );
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Название предмета не может быть пустым"
            );
        }

        this.id = id.trim();
        this.name = name.trim();
        this.description =
                description == null
                        ? ""
                        : description.trim();

        if (features == null || features.isEmpty()) {
            this.features =
                    Collections.unmodifiableSet(
                            EnumSet.noneOf(ItemFeature.class)
                    );
        } else {
            this.features =
                    Collections.unmodifiableSet(
                            EnumSet.copyOf(features)
                    );
        }
    }

    /**
     * Возвращает идентификатор предмета.
     *
     * @return ID предмета
     */
    public String getId() {
        return id;
    }

    /**
     * Возвращает название предмета.
     *
     * @return название предмета
     */
    public String getName() {
        return name;
    }

    /**
     * Возвращает описание предмета.
     *
     * @return описание предмета
     */
    public String getDescription() {
        return description;
    }

    /**
     * Возвращает признаки предмета.
     *
     * @return неизменяемый набор признаков
     */
    public Set<ItemFeature> getFeatures() {
        return features;
    }

    /**
     * Проверяет наличие указанного признака у предмета.
     *
     * @param feature проверяемый признак
     * @return true, если предмет имеет этот признак
     */
    public boolean hasFeature(ItemFeature feature) {
        return features.contains(feature);
    }

    @Override
    public boolean equals(Object object) {

        if (this == object) {
            return true;
        }

        if (!(object instanceof Item item)) {
            return false;
        }

        return id.equals(item.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name;
    }
}