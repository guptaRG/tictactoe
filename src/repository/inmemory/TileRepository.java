package repository.inmemory;

import entity.GameEntity;
import entity.TileEntity;
import exception.EntityNotFoundException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TileRepository extends AbstractInMemoryRepository<TileEntity> {
    private final Map<GameEntity, Map<Integer, Map<Integer, TileEntity>>> tileByGameRowColMap;

    public TileRepository() {
        this.tileByGameRowColMap = new HashMap<>();
    }

    @Override
    public TileEntity save(TileEntity t) {
        t = super.save(t);
        tileByGameRowColMap.putIfAbsent(t.getGame(), new HashMap<>());
        tileByGameRowColMap.get(t.getGame()).putIfAbsent(t.getRow(), new HashMap<>());
        tileByGameRowColMap.get(t.getGame()).get(t.getRow()).put(t.getCol(), t);
        return t;
    }

    public Optional<TileEntity> getByGameRowCol(GameEntity game, int row, int col) {
        return Optional.ofNullable(tileByGameRowColMap
                .getOrDefault(game, new HashMap<>())
                .getOrDefault(row, new HashMap<>())
                .get(col));
    }

    public List<TileEntity> getAllByGame(GameEntity game) {
        if (!tileByGameRowColMap.containsKey(game)) {
            throw new EntityNotFoundException(GameEntity.class);
        }
        return tileByGameRowColMap.get(game)
                .values()
                .stream()
                .flatMap(map -> map.values().stream())
                .toList();
    }
}
