package service;

import constants.IntegerConstants;
import entity.GameEntity;
import entity.GamePlayerEntity;
import entity.TileEntity;
import exception.EntityNotFoundException;
import exception.InvalidRequestException;
import model.enums.GameStatus;
import model.request.CreateGameRequest;
import repository.inmemory.GamePlayerRepository;
import repository.inmemory.GameRepository;
import repository.inmemory.PlayerRepository;
import repository.inmemory.TileRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class GameServiceImplV1 implements GameService {
    private final GameRepository gameRepository;
    private final TileRepository tileRepository;
    private final PlayerRepository playerRepository;
    private final GamePlayerRepository gamePlayerRepository;

    public GameServiceImplV1(GameRepository gameRepository, TileRepository tileRepository,
                             PlayerRepository playerRepository, GamePlayerRepository gamePlayerRepository) {
        this.gameRepository = gameRepository;
        this.tileRepository = tileRepository;
        this.playerRepository = playerRepository;
        this.gamePlayerRepository = gamePlayerRepository;
    }

    @Override
    public GameEntity create(CreateGameRequest createGameRequest) {
        if (!createGameRequest.isValid()) {
            throw new InvalidRequestException("Invalid create game request");
        }
        if (playerRepository.getById(createGameRequest.player1().getId()).isEmpty() ||
                playerRepository.getById(createGameRequest.player2().getId()).isEmpty()) {
            throw new InvalidRequestException("Players don't exist");
        }
        GameEntity game = gameRepository.save(new GameEntity());
        gamePlayerRepository.save(new GamePlayerEntity(createGameRequest.player1(), game, true));
        gamePlayerRepository.save(new GamePlayerEntity(createGameRequest.player2(), game, false));

        // create tiles
        List<TileEntity> tiles = new ArrayList<>();
        for (int i = 0; i < IntegerConstants.MAX_GAME_ROWS; i++) {
            for (int j = 0; j < IntegerConstants.MAX_GAME_COLS; j++) {
                tiles.add(new TileEntity(i, j, game));
            }
        }
        tileRepository.saveAll(tiles);
        return game;
    }

    @Override
    public void show(GameEntity gameEntity) {
        System.out.println();
        for (int i = 0; i < IntegerConstants.MAX_GAME_ROWS; i++) {
            for (int j = 0; j < IntegerConstants.MAX_GAME_COLS; j++) {
                tileRepository.getByGameRowCol(gameEntity, i, j).ifPresentOrElse(tile -> System.out.print(tile + "\t"),
                        () -> {
                    throw new EntityNotFoundException(TileEntity.class);
                });
            }
            System.out.println();
        }
    }

    @Override
    public boolean hasWonGame(GameEntity gameEntity) {
        // row wise
        for (int i = 0; i < IntegerConstants.MAX_GAME_ROWS; i++) {
            boolean won = true;
            for (int j = 1; j < IntegerConstants.MAX_GAME_COLS; j++) {
                Optional<TileEntity> tile1 = tileRepository.getByGameRowCol(gameEntity, i, j);
                Optional<TileEntity> tile2 = tileRepository.getByGameRowCol(gameEntity, i, j - 1);
                if (tile1.isEmpty() || tile2.isEmpty()) {
                    throw new EntityNotFoundException(TileEntity.class);
                }
                if (Objects.isNull(tile1.get().getPiece()) ||
                        !Objects.equals(tile1.get().getPiece(), tile2.get().getPiece())) {
                    won = false;
                    break;
                }
            }
            if (won) {
                updateStatus(gameEntity, GameStatus.WON);
                return true;
            }
        }
        // col wise
        for (int i = 0; i < IntegerConstants.MAX_GAME_COLS; i++) {
            boolean won = true;
            for (int j = 1; j < IntegerConstants.MAX_GAME_ROWS; j++) {
                Optional<TileEntity> tile1 = tileRepository.getByGameRowCol(gameEntity, j, i);
                Optional<TileEntity> tile2 = tileRepository.getByGameRowCol(gameEntity, j - 1, i);
                if (tile1.isEmpty() || tile2.isEmpty()) {
                    throw new EntityNotFoundException(TileEntity.class);
                }
                if (Objects.isNull(tile1.get().getPiece()) ||
                        !Objects.equals(tile1.get().getPiece(), tile2.get().getPiece())) {
                    won = false;
                    break;
                }
            }
            if (won) {
                updateStatus(gameEntity, GameStatus.WON);
                return true;
            }
        }
        // diagonals
        boolean won = true;
        for (int j = 1; j < IntegerConstants.MAX_GAME_ROWS; j++) {
            Optional<TileEntity> tile1 = tileRepository.getByGameRowCol(gameEntity,
                    IntegerConstants.LEFT_DIAGONAL_COORDS.get(j).get(0),
                    IntegerConstants.LEFT_DIAGONAL_COORDS.get(j).get(1));
            Optional<TileEntity> tile2 = tileRepository.getByGameRowCol(gameEntity,
                    IntegerConstants.LEFT_DIAGONAL_COORDS.get(j - 1).get(0),
                    IntegerConstants.LEFT_DIAGONAL_COORDS.get(j - 1).get(1));
            if (tile1.isEmpty() || tile2.isEmpty()) {
                throw new EntityNotFoundException(TileEntity.class);
            }
            if (Objects.isNull(tile1.get().getPiece()) ||
                    !Objects.equals(tile1.get().getPiece(), tile2.get().getPiece())) {
                won = false;
                break;
            }
        }
        if (won) {
            updateStatus(gameEntity, GameStatus.WON);
            return true;
        }

        won = true;
        for (int j = 1; j < IntegerConstants.MAX_GAME_ROWS; j++) {
            Optional<TileEntity> tile1 = tileRepository.getByGameRowCol(gameEntity,
                    IntegerConstants.RIGHT_DIAGONAL_COORDS.get(j).get(0),
                    IntegerConstants.RIGHT_DIAGONAL_COORDS.get(j).get(1));
            Optional<TileEntity> tile2 = tileRepository.getByGameRowCol(gameEntity,
                    IntegerConstants.RIGHT_DIAGONAL_COORDS.get(j - 1).get(0),
                    IntegerConstants.RIGHT_DIAGONAL_COORDS.get(j - 1).get(1));
            if (tile1.isEmpty() || tile2.isEmpty()) {
                throw new EntityNotFoundException(TileEntity.class);
            }
            if (Objects.isNull(tile1.get().getPiece()) ||
                    !Objects.equals(tile1.get().getPiece(), tile2.get().getPiece())) {
                won = false;
                break;
            }
        }
        if (won) {
            updateStatus(gameEntity, GameStatus.WON);
        }
        return won;
    }

    @Override
    public boolean isGameOver(GameEntity gameEntity) {
        boolean gameOver = tileRepository.getAllByGame(gameEntity)
                .stream()
                .allMatch(tile -> Objects.nonNull(tile.getPiece()));
        if (gameOver) {
            updateStatus(gameEntity, GameStatus.NO_RESULT);
        }
        return gameOver;
    }

    @Override
    public GameEntity updateStatus(GameEntity gameEntity, GameStatus gameStatus) {
        if (!gameEntity.getStatus().isValidStatusUpdate(gameStatus)) {
            throw new InvalidRequestException("Invalid status update");
        }
        gameEntity.setStatus(gameStatus);
        return gameRepository.update(gameEntity);
    }
}
