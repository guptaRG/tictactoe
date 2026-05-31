package service;

import entity.GameEntity;
import entity.GamePlayerEntity;
import exception.EntityNotFoundException;
import exception.InvalidRequestException;
import model.enums.GameStatus;
import repository.inmemory.GamePlayerRepository;
import repository.inmemory.GameRepository;
import repository.inmemory.TileRepository;

import java.util.Optional;

public class MoveServiceImplV1 implements MoveService {
    private final TileRepository tileRepository;
    private final GamePlayerRepository gamePlayerRepository;
    private final GameService gameService;
    private final TurnService turnService;

    public MoveServiceImplV1(TileRepository tileRepository, GamePlayerRepository gamePlayerRepository,
                             GameService gameService, TurnService turnService) {
        this.tileRepository = tileRepository;
        this.gamePlayerRepository = gamePlayerRepository;
        this.gameService = gameService;
        this.turnService = turnService;
    }

    @Override
    public GameEntity makeMove(GameEntity gameEntity, int r, int c) {
        Optional<GamePlayerEntity> optionalGamePlayerEntity = gamePlayerRepository.getByGameByTurn(gameEntity, true);
        if (optionalGamePlayerEntity.isEmpty()) {
            throw new EntityNotFoundException(GamePlayerEntity.class);
        }
        if (gameEntity.getStatus() != GameStatus.IN_PROGRESS) {
            gameService.updateStatus(gameEntity, GameStatus.IN_PROGRESS);
        }
        tileRepository.getByGameRowCol(gameEntity, r, c).ifPresentOrElse(tile -> {
            if (!tile.isEmpty()) {
                throw new InvalidRequestException("Can't place piece on non empty tile");
            }
            tile.setPiece(optionalGamePlayerEntity.get().getPiece());
            tileRepository.update(tile);
            if (gameService.hasWonGame(gameEntity)) {
                optionalGamePlayerEntity.get().setWinner(true);
                gamePlayerRepository.update(optionalGamePlayerEntity.get());
            } else if (!gameService.isGameOver(gameEntity)) {
                try {
                    turnService.changeTurn(optionalGamePlayerEntity.get());
                } catch (CloneNotSupportedException e) {
                    throw new InvalidRequestException(e.getMessage());
                }
            }
        }, () -> {
            throw new EntityNotFoundException(TileRepository.class);
        });
        return gameEntity;
    }
}
