package entity;

import model.enums.Piece;

public class GamePlayerEntity extends BaseEntity implements Cloneable {
    private final PlayerEntity player;
    private final GameEntity game;
    private final Piece piece;
    private boolean turn;
    private boolean winner;

    public GamePlayerEntity(PlayerEntity player, GameEntity game, boolean turn) {
        this.player = player;
        this.game = game;
        this.turn = turn;
        this.winner = false;
        if (turn) {
            piece = Piece.X;
        } else {
            piece = Piece.O;
        }
    }

    public PlayerEntity getPlayer() {
        return player;
    }

    public GameEntity getGame() {
        return game;
    }

    public boolean isTurn() {
        return turn;
    }

    public GamePlayerEntity setTurn(boolean turn) throws CloneNotSupportedException {
        GamePlayerEntity newGamePlayer = this.clone();
        newGamePlayer.turn = turn;
        return newGamePlayer;
    }

    public boolean isWinner() {
        return winner;
    }

    public void setWinner(boolean winner) {
        this.winner = winner;
    }

    public Piece getPiece() {
        return piece;
    }

    @Override
    public GamePlayerEntity clone() throws CloneNotSupportedException {
        return (GamePlayerEntity) super.clone();
    }
}
