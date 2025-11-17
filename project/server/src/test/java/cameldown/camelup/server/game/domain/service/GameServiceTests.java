
package cameldown.camelup.server.game.domain.service;


import cameldown.camelup.server.game.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GameServiceTests {

    private GameService gameService;
    private Game game;

    @BeforeEach
    void setUp() {
        gameService = new GameService();
        var gameConfig = new GameConfiguration(10, 5, 3, 3, 60, IllegalMovePenalty.FORFEIT_GAME, 120, 5, 30, 2);
        game = gameService.createGame(gameConfig, "TestGame");
    }

    @Test
    void joinGamesAsPlayer_shouldAddPlayerToGame() {
        int gameID = game.getId();
        gameService.joinGameAsPlayer(1, "TestPlayer", gameID);
        assertEquals(1, game.getPlayers().size());
    }

    @Test
    void joinGamesAsPlayer_shouldThrowExceptionWhenPlayerIsAlreadyInAGame() {
        int gameID = game.getId();
        gameService.joinGameAsPlayer(1, "TestPlayer", gameID);
        assertThrows(DomainException.class, () -> gameService.joinGameAsPlayer(1, "TestPlayer", gameID));
    }

    @Test
    void joinGamesAsObserver_shouldAddObserverToGame() {
        int gameID = game.getId();
        gameService.joinGameAsObserver(1, gameID);
        assertTrue(game.getObserverIds().contains(1));
    }

    @Test
    void joinGamesAsObserver_shouldThrowExceptionWhenObserverIsAlreadyInAGame() {
        int gameID = game.getId();
        gameService.joinGameAsObserver(1, gameID);
        assertThrows(DomainException.class, () -> gameService.joinGameAsObserver(1, gameID));
    }

    @Test
    void moveVisualized() {
        gameService.joinGameAsPlayer(1, "TestPlayer", game.getId());
        gameService.joinGameAsPlayer(2, "TestPlayer2", game.getId());
        gameService.startGame(game.getId());
        assertEquals(GamePhase.PLAYING, game.getGamePhase());
        game.rollDiceAndMoveCamel(game.currentPlayer().getId());
        assertFalse(gameService.moveVisualized(1));
        assertEquals(GamePhase.VISUALIZING, game.getGamePhase());
        assertTrue(gameService.moveVisualized(2));
        assertEquals(GamePhase.PLAYING, game.getGamePhase());
    }
/*
    @Test
    void rollDice() {
        gameService.joinGameAsPlayer(1, "TestPlayer", game.getId());
        gameService.joinGameAsPlayer(2, "TestPlayer2", game.getId());
        var list = new ArrayList<Integer>();
        list.add(1);
        list.add(2);
        gameService.startGame(game.getId(),list);
        gameService.moveVisualized(1);
        gameService.moveVisualized(2);
        gameService.rollDice(1);
        assertEquals(GamePhase.PLAYING, game.getGamePhase());
    }
*/
}
