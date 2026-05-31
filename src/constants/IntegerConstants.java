package constants;

import java.util.ArrayList;
import java.util.List;

public interface IntegerConstants {
    int MAX_GAME_ROWS = 3;
    int MAX_GAME_COLS = 3;
    List<List<Integer>> LEFT_DIAGONAL_COORDS = List.of(List.of(0, 0), List.of(1, 1), List.of(2, 2));
    List<List<Integer>> RIGHT_DIAGONAL_COORDS = List.of(List.of(0, 2), List.of(1, 1), List.of(2, 0));
}
