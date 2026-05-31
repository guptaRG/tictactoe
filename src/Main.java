import entity.GameEntity;
import entity.PlayerEntity;
import model.enums.GameStatus;
import model.request.CreateGameRequest;
import repository.inmemory.GamePlayerRepository;
import repository.inmemory.GameRepository;
import repository.inmemory.PlayerRepository;
import repository.inmemory.TileRepository;
import service.*;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try {
            // Repository init
            TileRepository tileRepository = new TileRepository();
            PlayerRepository  playerRepository = new PlayerRepository();
            GameRepository gameRepository = new GameRepository();
            GamePlayerRepository gamePlayerRepository = new GamePlayerRepository();

            // Service init
            GameService gameService = new GameServiceImplV1(gameRepository, tileRepository, playerRepository,
                    gamePlayerRepository);
            TurnService turnService = new TurnServiceImplV1(gamePlayerRepository);
            MoveService moveService = new MoveServiceImplV1(tileRepository, gamePlayerRepository, gameService,
                    turnService);
            // Entity init
            PlayerEntity player1 = playerRepository.save(new PlayerEntity("Gaurav"));
            PlayerEntity player2 = playerRepository.save(new PlayerEntity("Sagar"));
            GameEntity game = gameService.create(new CreateGameRequest(player1, player2));

            System.out.println();
            while (game.isActive() &&
                    (game.getStatus() == GameStatus.CREATED || game.getStatus() == GameStatus.IN_PROGRESS)) {
                gameService.show(game);
                game = moveService.makeMove(game, sc.nextInt(), sc.nextInt());
                game = gameRepository.getById(game.getId()).get();
            }
            if (game.getStatus() == GameStatus.WON) {
                System.out.println(gamePlayerRepository.getGameWinner(game).get().getPlayer() + " has won!");
            } else if (game.getStatus() == GameStatus.NO_RESULT) {
                System.out.println("No result");
            }
        } catch (Exception e) {
            System.out.printf("Failed: %s\n", e.getMessage());
        }
    }
}
