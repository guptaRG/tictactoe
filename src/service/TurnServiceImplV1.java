package service;

import entity.GamePlayerEntity;
import exception.EntityNotFoundException;
import exception.InvalidRequestException;
import repository.inmemory.GamePlayerRepository;

public class TurnServiceImplV1 implements TurnService {
    private final GamePlayerRepository gamePlayerRepository;

    public TurnServiceImplV1(GamePlayerRepository gamePlayerRepository) {
        this.gamePlayerRepository = gamePlayerRepository;
    }


    @Override
    public void changeTurn(GamePlayerEntity currentTurnPlayer) throws CloneNotSupportedException {
        gamePlayerRepository.getByGameByTurn(currentTurnPlayer.getGame(), false)
                .ifPresentOrElse(gamePlayerEntity -> {
                    try {
                        gamePlayerRepository.update(gamePlayerEntity.setTurn(true));
                    } catch (CloneNotSupportedException e) {
                        throw new InvalidRequestException(e.getMessage());
                    }
                }, () -> {
                    throw new EntityNotFoundException(GamePlayerEntity.class);
                });
        gamePlayerRepository.update(currentTurnPlayer.setTurn(false));
    }
}
