package cameldown.camelup.client.core.api;

import cameldown.camelup.interfacedefinition.game.v3.ClientAck;
import cameldown.camelup.interfacedefinition.game.v3.LobbyList;
import cameldown.camelup.interfacedefinition.game.v3.RecentGames;
import cameldown.camelup.interfacedefinition.game.v3.SuccessFeedback;
import cameldown.camelup.server.application.IoC;
import cameldown.camelup.server.application.Server;
import cameldown.camelup.server.game.domain.GameConfiguration;
import cameldown.camelup.server.game.domain.service.GameService;
import com.google.gson.Gson;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static cameldown.camelup.interfacedefinition.Constants.DEFAULT_SERVER_PORT;
import static cameldown.camelup.server.game.domain.IllegalMovePenalty.FORFEIT_CURRENT_STAGE;
import static java.lang.Thread.sleep;
import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration Tests for Client Server Communication
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ClientServerIntegrationTests {

    static final Server server = IoC.getInstance().server;
    static final GameService gameService = IoC.getInstance().gameService;
    static final Api api = new Api(new Gson());
    static final Api api2 = new Api(new Gson());

    @BeforeAll
    static void setup() throws IOException {
        new Thread(() -> server.start(DEFAULT_SERVER_PORT)).start();
        gameService.createGame(new GameConfiguration(50, 13, 4, 5, 120_000, FORFEIT_CURRENT_STAGE, 1000 * 60 * 60 * 2, 7, 10_000, 2), "test");
        // setup, register second player to start legal game
        try {
            api2.connect(null, DEFAULT_SERVER_PORT);
        } catch (IOException e) {
            System.out.println("Server Failure, could not connect to server");
            throw e;
        }
        api2.registerPlayer("test2");
        api2.joinLobby(0, true);
    }

    @AfterAll
    static void cleanup() {
        if (server.getIsRunning().get()) {
            server.stop();
        }
    }

    // pre game tests
    @Test
    @Order(1)
    void connect_connectsToValidServer() throws ExecutionException, InterruptedException, IOException { // test logger?
        CompletableFuture<ClientAck> ack = api.connect(null, DEFAULT_SERVER_PORT);
        //check if future is completed
        assertEquals(1, ack.get().getClientId()); // second client
    }

    @Test
    @Order(2)
    void connect_doesThrowWhenAlreadyConnected()  {
        assertThrows(IllegalStateException.class, () -> api.connect(null, DEFAULT_SERVER_PORT));
    }

    @Test
    @Order(3)
    void listLobby_listsLobby() throws InterruptedException, ExecutionException {
        CompletableFuture<LobbyList> lobbyList = api.listLobbies();
        assertEquals(lobbyList.get().getLobbies().size(), 1);
    }

    @Test
    @Order(5)
    void registerPlayer_registersPlayer() throws InterruptedException, ExecutionException {
        //connect api to server
        //register player
        CompletableFuture<SuccessFeedback> feedback = api.registerPlayer("test");
        assertTrue(feedback.get().getSuccess());
    }

    // in game tests
    @Test
    @Order(7)
    void joinLobby_joinsLobby() throws InterruptedException, ExecutionException {
        // ensure lobby with id 0 exists
        CompletableFuture<SuccessFeedback> feedback = api.joinLobby(0, true);
        assertTrue(feedback.get().getSuccess());
    }

    @Test
    @Order(8)
    void rollDice_rollsDice() throws InterruptedException, ExecutionException {
        // test
        gameService.startGame(0, List.of(0, 1));
        sleep(100); // wait for server to react
        CompletableFuture<SuccessFeedback> feedback = api2.rollDice();
        assertTrue(feedback.get().getSuccess());
    }

    @Test
    @Order(9)
    void moveVisualized_sends() throws InterruptedException, ExecutionException {
        assertTrue(api.moveVisualized().get().getSuccess());
        // set gamestate for next test
        assertTrue(api2.moveVisualized().get().getSuccess());
    }

    @Test
    @Order(10)
    void placeFinalBet_placesFinalBet() throws InterruptedException, ExecutionException {
        assertTrue(api.placeFinalBet(0, true).get().getSuccess());
        // set gamestate for next test
        api.moveVisualized().get();
        api2.moveVisualized().get();
    }

    @Test
    @Order(11)
    void betOnStage_placesStageBet() throws InterruptedException, ExecutionException {
        assertTrue(api2.betOnStage(0).get().getSuccess());
        // set gamestate for next test
        api.moveVisualized().get();
        api2.moveVisualized().get();
    }

    @Test
    @Order(12)
    void placePlayerCard_placesPlayerCard() throws InterruptedException, ExecutionException {
        assertTrue(api.placePlayerCard(20, 1).get().getSuccess());
        // set gamestate for next test
        api.moveVisualized().get();
        api2.moveVisualized().get();
    }

    // post game tests
    @Test
    @Order(13)
    void leaveLobby_leavesLobby() throws InterruptedException, ExecutionException {
        CompletableFuture<SuccessFeedback> feedback = api.leaveLobby();
        assertTrue(feedback.get().getSuccess());
    }

    @Test
    @Order(14)
    void listRecentGames_listsRecentGames() throws InterruptedException, ExecutionException {
        final var gameId = 0;
        gameService.cancelGame(gameId, emptyList());
        CompletableFuture<RecentGames> lobbyList = api.listRecentGames(1);
        assertEquals(lobbyList.get().getLobbies().size(), 1);
        assertEquals(lobbyList.get().getLobbies().get(0).getLobby().getLobbyId(), gameId);
    }

    @Test
    @Order(15)
    void handleDisconnect_doesNotThrow() {
        assertDoesNotThrow(server::stop);
    }
}
