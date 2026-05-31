package entity;

import model.enums.GameStatus;

public class GameEntity extends BaseEntity {
    private GameStatus status;

    public GameEntity() {
        super();
        this.status = GameStatus.CREATED;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }
}
