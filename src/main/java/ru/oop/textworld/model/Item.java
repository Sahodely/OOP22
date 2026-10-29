package ru.oop.textworld.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public class Item {

    private final String id;
    private final String name;
    private final String description;
    private final Set<ItemFeature> features;

    public Item(String id,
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
                description == null ? "" : description.trim();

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

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Set<ItemFeature> getFeatures() {
        return features;
    }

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