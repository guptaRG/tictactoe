package entity;

import constants.StringConstants;
import model.enums.Piece;

import java.util.Objects;

public class TileEntity extends BaseEntity {
    private final int row;
    private final int col;
    private final GameEntity game;
    private Piece piece;

    public TileEntity(int row, int col, GameEntity game) {
        super();
        this.row = row;
        this.col = col;
        this.game = game;
        this.piece = null;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public GameEntity getGame() {
        return game;
    }

    public Piece getPiece() {
        return piece;
    }

    public void setPiece(Piece piece) {
        this.piece = piece;
    }

    public boolean isEmpty() {
        return Objects.isNull(piece);
    }

    @Override
    public String toString() {
        if (Objects.isNull(piece)) {
            return StringConstants.EMPTY_TILE_REPRESENTATION;
        }
        return piece.toString();
    }
}
