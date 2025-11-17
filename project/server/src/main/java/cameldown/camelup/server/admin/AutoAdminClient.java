package cameldown.camelup.server.admin;

import cameldown.camelup.server.game.domain.GameConfiguration;
import cameldown.camelup.server.game.domain.IllegalMovePenalty;
import cameldown.camelup.server.game.domain.service.GameService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicInteger;

import static cameldown.camelup.server.game.domain.GamePhase.CREATED;
import static java.lang.Integer.MAX_VALUE;

/**
 * Minimalistic automatic admin client which automatically creates empty lobbies and
 * starts games when the max player count is reached. This allows the server to run headless
 * without the need of an Admin GUI.
 */
@RequiredArgsConstructor
public class AutoAdminClient {
    private static final Logger logger = LoggerFactory.getLogger(AutoAdminClient.class);
    private static final int POLL_RATE_MS = 5_000;
    private final GameService gameService;
    private final AtomicInteger idCounter = new AtomicInteger(0);

    /**
     * Helper to let the Thread sleep
     * @param ms the milliseconds to sleep
     */
    @SneakyThrows
    private static void sleep(int ms) {
        Thread.sleep(ms);
    }

    /**
     * Start the automatic admin client
     */
    @SneakyThrows
    public void start(final int maxPlayers) {
        createGames(maxPlayers);
        startFullGames();
    }

    /**
     * Automatically checks and creates at least one joinable, empty game
     */
    @SneakyThrows
    private void createGames(int maxPlayers) {
        var config = createSimpleConfig(maxPlayers);

        new Thread(() -> {
            Thread.currentThread().setName("GameCreator");

            while (true) {
                var games = this.gameService.listCurrentGames();
                if (games.isEmpty()) {
                    this.gameService.createGame(config, "Duel of the Fates: " + createGameNameId());
                }

                sleep(POLL_RATE_MS);
            }
        }).start();
    }

    /**
     * Creates a simple config using balanced values with a max player amount
     * @param maxPlayers the maximum of players a game should have
     * @return the game configuration
     */
    private static GameConfiguration createSimpleConfig(final int maxPlayers) {
        return new GameConfiguration(
            30, 7, 4, 7, 10_000,
            IllegalMovePenalty.FORFEIT_CURRENT_STAGE, 1000 * 60 * 60 * 2 /* 2h */, 200, 10_000, maxPlayers);
    }

    /**
     * Automatically starts all games which have the max player amount and aren't started yet
     */
    private void startFullGames() {
        new Thread(() -> {
            Thread.currentThread().setName("GameStarter");
            while (true) {
                var games = this.gameService.listCurrentGames();
                for (var game : games) {
                    if (CREATED.equals(game.getGamePhase()) && game.isFull()) {
                        logger.info("Starting game {}...", game.getId());
                        this.gameService.startGame(game.getId());
                    }
                }
                sleep(POLL_RATE_MS);
            }
        }).start();
    }

    /**
     * Creates an incremented id which will be used for the game name
     *
     * @return id
     */
    private synchronized int createGameNameId() {
        return idCounter.getAndUpdate(current -> current == MAX_VALUE ? 0 : current + 1);
    }
}
