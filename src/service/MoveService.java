package service;

import entity.GameEntity;
import model.request.CreateGameRequest;

public interface MoveService {
    GameEntity makeMove(GameEntity gameEntity, int r, int c);
}
