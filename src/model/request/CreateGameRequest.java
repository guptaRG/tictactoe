package model.request;

import entity.PlayerEntity;

import java.util.Objects;

public record CreateGameRequest(PlayerEntity player1, PlayerEntity player2) {

    public boolean isValid() {
        return Objects.nonNull(player1) && Objects.nonNull(player2);
    }
}
