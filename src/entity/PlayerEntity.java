package entity;

import java.util.Objects;

public class PlayerEntity extends BaseEntity {
    private final String name;

    public PlayerEntity(String name) {
        super();
        if (Objects.isNull(name) || name.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be null or blank");
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "PlayerEntity{" +
                "name='" + name + '\'' +
                '}';
    }
}
