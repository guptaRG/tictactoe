package model.enums;

import java.util.*;

public enum GameStatus {
    NO_RESULT,
    WON,
    CREATED,
    IN_PROGRESS;

    private static Map<GameStatus, Set<GameStatus>> fromToStatusMap = new EnumMap<>(GameStatus.class);
    static {
        fromToStatusMap.put(CREATED, Set.of(GameStatus.IN_PROGRESS));
        fromToStatusMap.put(IN_PROGRESS, Set.of(GameStatus.WON,  GameStatus.NO_RESULT));
    }

    public boolean isValidStatusUpdate(GameStatus newGameStatus) {
        return fromToStatusMap.getOrDefault(this, new HashSet<>()).contains(newGameStatus);
    }
}
