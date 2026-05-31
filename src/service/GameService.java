package service;

import entity.GameEntity;
import model.enums.GameStatus;
import model.request.CreateGameRequest;

public interface GameService {
    GameEntity create(CreateGameRequest createGameRequest);
    void show(GameEntity gameEntity);
    boolean hasWonGame(GameEntity gameEntity);
    boolean isGameOver(GameEntity gameEntity);
    GameEntity updateStatus(GameEntity gameEntity, GameStatus gameStatus);
}
