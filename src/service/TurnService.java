package service;

import entity.GamePlayerEntity;

public interface TurnService {
    void changeTurn(GamePlayerEntity currentTurnPlayer) throws CloneNotSupportedException;
}
