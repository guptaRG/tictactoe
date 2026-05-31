package repository.inmemory;

import entity.GameEntity;
import entity.GamePlayerEntity;
import exception.EntityNotFoundException;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class GamePlayerRepository extends AbstractInMemoryRepository<GamePlayerEntity> {
    private final Map<GameEntity, Map<Boolean, GamePlayerEntity>> gameTurnMap;
    private final Map<GameEntity, GamePlayerEntity> gameWinnerMap;

    public GamePlayerRepository() {
        super();
        this.gameTurnMap = new HashMap<>();
        this.gameWinnerMap = new HashMap<>();
    }

    @Override
    public GamePlayerEntity update(GamePlayerEntity obj) {
        Optional<GamePlayerEntity> oldObj = getById(obj.getId());
        if (oldObj.isEmpty()) {
            throw new EntityNotFoundException(GamePlayerEntity.class);
        }
        if (!gameTurnMap.containsKey(obj.getGame())) {
            throw new EntityNotFoundException(GameEntity.class);
        }
        obj = super.update(obj);
        if (obj.isTurn() != oldObj.get().isTurn()) {
            if (gameTurnMap.get(obj.getGame()).containsKey(oldObj.get().isTurn()) &&
                    Objects.equals(gameTurnMap.get(obj.getGame()).get(oldObj.get().isTurn()).getId(),
                            oldObj.get().getId())) {
                gameTurnMap.get(obj.getGame()).remove(oldObj.get().isTurn());
            }
        }
        gameTurnMap.get(obj.getGame()).put(obj.isTurn(), obj);
        if (obj.isWinner()) {
            gameWinnerMap.put(obj.getGame(), obj);
        }
        return obj;
    }

    @Override
    public GamePlayerEntity save(GamePlayerEntity obj) {
        obj = super.save(obj);
        gameTurnMap.putIfAbsent(obj.getGame(), new HashMap<>());
        gameTurnMap.getOrDefault(obj.getGame(), new HashMap<>()).put(obj.isTurn(), obj);
        return obj;
    }

    @Override
    public GamePlayerEntity delete(GamePlayerEntity obj) {
        obj = super.delete(obj);
        gameTurnMap.getOrDefault(obj.getGame(), new HashMap<>()).remove(obj.isTurn());
        return obj;
    }

    public Optional<GamePlayerEntity> getByGameByTurn(GameEntity gameEntity, boolean turn) {
        return Optional.ofNullable(gameTurnMap.getOrDefault(gameEntity, new HashMap<>()).get(turn));
    }

    public Optional<GamePlayerEntity> getGameWinner(GameEntity gameEntity) {
        return Optional.ofNullable(gameWinnerMap.get(gameEntity));
    }
}
