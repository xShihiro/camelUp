package cameldown.camelup.client.engine;

import cameldown.camelup.client.core.api.Api;
import cameldown.camelup.interfacedefinition.game.v3.*;
import lombok.Getter;
import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Handles the communication with the server and parses the game state.
 **/

public class EngineController {
    private static final Logger logger = LoggerFactory.getLogger(EngineController.class);
    private final Api api;
    private final EngineCompute compute;
    private final int clientID;
    private final boolean waitForLobby;
    private final Lock threadLock = new ReentrantLock();
    private final AtomicBoolean isGameOver = new AtomicBoolean(true);

    @Getter
    private HashMap<Integer, Camel> camels;
    @Getter
    private GameConfig gameConfig;
    @Getter
    private GameState.GamePhase gamePhase;
    @Getter
    private HashMap<Integer, BoardSpace> boardSpaces;
    @Getter
    private Set<RolledDice> rolledDice;
    @Getter
    private HashMap<Integer, BettingCard> bettingCards;
    @Getter
    private HashMap<Integer, Player> players;
    @Getter
    private Player currentPlayer;
    @Getter
    private Integer turns;
    @Getter
    private Integer gameDuration; // in ms
    @Getter
    private Integer moveTimeRemaining; // in ms
    @Getter
    private FinalBets finalBets; //TODO: change type

    /**
     * Constructor for EngineController
     *
     * @param ip           the ip address of the server
     * @param port         the port of the server
     * @param name         the name of the engine
     * @param api          the api to use for communication
     * @param compute      the EngineCompute to use for computing the next move
     * @param waitForLobby whether to wait for a lobby assignment
     */
    @SneakyThrows
    public EngineController(String ip, int port, String name, Api api, EngineCompute compute, Boolean waitForLobby) { // api and compute are injected for testing
        this.compute = compute;
        this.waitForLobby = waitForLobby;

        this.api = api;
        api.addOnAssignedToLobbyEventHandler(this::onLobbyAssigned);
        api.addOnGameStateEventHandler(this::onGameStateReceived);
        api.addOnGameEndEventHandler(this::onGameEndReceived);

        clientID = connect(ip, port);
        api.registerPlayer(name).get();

        if (!waitForLobby) {
            joinFirstAvailableGame();
        } else {
            logger.info("Waiting for lobby assignment...");
        }
    }

    // testing section

    /**
     * Connects to the server
     *
     * @param ip   the ip address of the server
     * @param port the port of the server
     * @return the clientID
     */
    @SneakyThrows
    private Integer connect(String ip, int port) {
        CompletableFuture<ClientAck> clientAckFuture = api.connect(ip, port);
        var clientAck = clientAckFuture.get();
        if (clientAck.getClientId() == null) {
            throw new IllegalStateException("ClientID is null");
        }
        return clientAck.getClientId();
    }

    /**
     * Called when the engine is assigned to a lobby
     *
     * @param assignedToLobby the lobby the engine is assigned to
     */
    @SneakyThrows
    void onLobbyAssigned(final JoinLobby assignedToLobby) {
        logger.info("Assigned to lobby {}", assignedToLobby.getLobbyId());
        if (assignedToLobby.getLobbyId() == -1) {
            logger.info("Removed from lobby by server");
            leaveLobby();
        } else if (assignedToLobby.getJoinAsPlayer()) {
            logger.info("Joined game {}", assignedToLobby.getLobbyId());
            play();
        } else {
            logger.error("Engine does not support being assigned as observer");
        }
    }

    /**
     * Joins the first available game
     */
    @SneakyThrows
    private void joinFirstAvailableGame() {
        logger.trace("Trying to find joinable games...");
        while (true) {
            final LobbyList lobbyList = api.listLobbies().get();
            logger.info("Received lobbies: {}", lobbyList);
            var lobby = lobbyList.getLobbies().stream()
                .findFirst();

            if (lobby.isPresent() && lobby.get().getGameState().getPlayers().size() < lobby.get().getGameState().getGameConfig().getPlayerCount()) {
                api.joinLobby(lobby.get().getLobbyId(), true).get();
                logger.info("Joined game {}", lobby.get().getLobbyId());
                play();
                break;
            }

            Thread.sleep(5_000); // Wait before retrying
        }
    }

    /**
     * Depending on the game phase, the engine will make an appropriate move
     */
    @SneakyThrows
    private void play() {
        threadLock.lock();
        try {
            switch (gamePhase) {
                case CREATED -> {
                    if (!isGameOver.getAndSet(false)) {
                        logger.error("Game is not over yet.");
                    }
                    logger.info("Game has not started yet. Waiting for game start...");
                }
                case VISUALIZING -> {
                    logger.info("Game is visualizing. Waiting for game start...");
                    api.moveVisualized().get();
                }
                case PAUSED -> {
                    logger.info("Game is paused. Waiting for game start...");
                }
                case PLAYING -> {
                    logger.info("Game is playing. Starting to play...");
                    if (currentPlayer.getPlayerId() == clientID) {
                        logger.info("It's my turn.");
                        getNextMove();
                    }
                }
                case FINISHED -> {
                    if (isGameOver.getAndSet(true)) {
                        logger.error("Game has already finished.");
                    }
                    logger.info("Game has finished. Exiting...");
                }
                case null, default -> {
                    logger.error("Unknown game phase: {}", gamePhase);
                }
            }
        } finally {
            threadLock.unlock();
        }
    }

    /**
     * Gets the next move from the EngineCompute and handles timeouts
     * If a timeout occurs, the engine will roll the dice
     */
    @SneakyThrows
    private void getNextMove() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CompletableFuture<Void> future = CompletableFuture.runAsync(() -> compute.computeNextMove(this), executor);
        try {
            future.get(moveTimeRemaining - 100, java.util.concurrent.TimeUnit.MILLISECONDS); // Subtract 100ms to be safe
        } catch (TimeoutException e) {
            logger.error("Timeout while waiting for next move", e);
            this.rollDice();
        } finally {
            executor.shutdown();
        }
    }

    @SneakyThrows
    private void leaveLobby() {
        if (gameConfig != null) {
            clearGameState();
            api.leaveLobby().get();
            logger.info("Game has finished. Exiting...");
            if (!this.waitForLobby) {
                joinFirstAvailableGame();
            }
        }
    }

    // Engine compute section

    /**
     * Rolls the dice
     */
    @SneakyThrows
    public void rollDice() {
        if (isGameOver.get()) {
            logger.error("Game is over. Cannot roll dice.");
            return;
        }
        SuccessFeedback feedback = api.rollDice().get();
        if (feedback.getSuccess()) {
            logger.info("Rolled dice");
        } else {
            logger.error("Failed to roll dice: {}", feedback.getError());
        }
    }

    /**
     * Places a spectator card on a field
     *
     * @param fieldID   the field to place the card on
     * @param direction the direction of the card, 1 for forward, -1 for backward
     */
    @SneakyThrows
    public void placeSpectatorCard(int fieldID, int direction) {
        if (isGameOver.get()) {
            logger.error("Game is over. Cannot place spectator card.");
            return;
        }
        SuccessFeedback feedback = api.placePlayerCard(fieldID, direction).get();
        if (feedback.getSuccess()) {
            logger.info("Placed spectator card on field {} with direction {}", fieldID, direction);
        } else {
            logger.error("Failed to place spectator card: {}", feedback.getError());
        }
    }

    /**
     * Places a bet on a camel
     *
     * @param camelID the camel to bet on
     */
    @SneakyThrows
    public void placeCamelBet(int camelID) {
        if (isGameOver.get()) {
            logger.error("Game is over. Cannot place camel bet.");
            return;
        }
        SuccessFeedback feedback = api.betOnStage(camelID).get();
        if (feedback.getSuccess()) {
            logger.info("Placed bet on camel {}", camelID);
        } else {
            logger.error("Failed to place bet on camel {}: {}", camelID, feedback.getError());
        }
    }

    /**
     * Places a final bet on a camel
     *
     * @param camelID  the camel to bet on
     * @param isWinner true if the camel is the winner, false if the camel is the loser
     */
    @SneakyThrows
    public void placeFinalBet(int camelID, boolean isWinner) {
        if (isGameOver.get()) {
            logger.error("Game is over. Cannot place final bet.");
            return;
        }
        SuccessFeedback feedback = api.placeFinalBet(camelID, isWinner).get();
        if (feedback.getSuccess()) {
            logger.info("Placed final bet on camel {} with isWinner {}", camelID, isWinner);
        } else {
            logger.error("Failed to place final bet on camel {}: {}", camelID, feedback.getError());
        }
    }

    // API communication section

    /**
     * Called when a game state is received
     *
     * @param gameState the game state
     */
    private void onGameStateReceived(GameState gameState) {
        new Thread(() -> {
            logger.info("Game state received: {}", gameState);
            parseGameState(gameState);
            play();
        }).start();
    }

    /**
     * Parses the game state and updates the variables
     *
     * @param gameState the game state
     */
    private void parseGameState(final GameState gameState) {
        threadLock.lock();
        try {
            this.gameConfig = gameState.getGameConfig();
            this.gamePhase = gameState.getGamePhase();
            this.boardSpaces = listToMap(gameState.getBoardSpaces(), BoardSpace::getSpaceId);
            this.rolledDice = gameState.getRolledDice();
            this.bettingCards = listToMap(gameState.getBettingCards(), BettingCard::getCamelId);
            List<Player> players = gameState.getPlayers();
            this.players = listToMap(players, Player::getPlayerId);
            this.currentPlayer = players.getFirst();
            this.turns = gameState.getTurns();
            this.gameDuration = gameState.getGameDuration();
            this.moveTimeRemaining = gameState.getMoveTimeRemaining();
            this.finalBets = gameState.getFinalBets();
        } finally {
            threadLock.unlock();
        }

    }

    /**
     * Converts a list to a HashMap
     *
     * @param list      the list to convert
     * @param keyMapper the function to map the key
     * @param <T>       the type of the list
     * @param <K>       the type of the key
     * @return the map
     */
    private <T, K> HashMap<K, T> listToMap(List<T> list, Function<? super T, ? extends K> keyMapper) {
        return list.stream()
            .collect(Collectors.toMap(keyMapper, item -> item, (oldValue, newValue) -> oldValue, HashMap::new));
    }

    /**
     * Clears the game information
     */
    private void clearGameState() {
        this.gameConfig = null;
        this.gamePhase = null;
        this.boardSpaces = null;
        this.rolledDice = null;
        this.bettingCards = null;
        this.players = null;
        this.currentPlayer = null;
        this.turns = null;
        this.gameDuration = null;
        this.moveTimeRemaining = null;
        this.finalBets = null;
    }

    /**
     * Called when the game ends
     * Logs the result
     *
     * @param gameEnd the game end
     */
    private void onGameEndReceived(GameEnd gameEnd) {
        new Thread(() -> {
            isGameOver.set(true);
            logger.info("Game ended: {}", gameEnd);
            leaveLobby();
        }).start();
    }
}