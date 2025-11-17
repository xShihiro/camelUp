package cameldown.camelup.client.engine.dev;

import cameldown.camelup.client.core.api.Api;
import cameldown.camelup.interfacedefinition.game.v3.*;
import com.google.gson.Gson;
import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simulates a game engine client for development purposes.
 * Provides methods to connect to a server, join a game, play turns, and interact with the game API.
 */
public class DevEngineClient {

    private static final Logger logger = LoggerFactory.getLogger(DevEngineClient.class);
    private final AtomicInteger ownTurnNumber = new AtomicInteger(0);
    private final Random random = new Random();
    private final Set<Integer> placedFinalBets = new HashSet<>();
    private Integer clientId = null; // TODO: this could also be saved in the API
    private Api api = null;

    /**
     * Starts the client, connecting to the server, registering as a player, and joining a game.
     *
     * @param ip   the IP address of the server
     * @param port the port number of the server
     * @param name the name of the player
     */
    public void play(String ip, int port, String name, Boolean waitForLobby) {
        if (api != null) {
            throw new IllegalStateException("Engine is are already playing");
        }

        api = new Api(new Gson());
        api.addOnGameStateEventHandler(this::onGameStateReceived);
        api.addOnGameEndEventHandler(this::onGameEndReceived);
        api.addOnAssignedToLobbyEventHandler(this::onLobbyAssigned);

        clientId = connectToServer(ip, port);

        registerAsPlayer(name);
        if (waitForLobby) {
            logger.info("Waiting for lobby assignment...");
        } else {
            joinFirstAvailableGame();
        }
    }

    @SneakyThrows
    void onLobbyAssigned(final JoinLobby assignedToLobby) {
        logger.info("Assigned to lobby {}", assignedToLobby.getLobbyId());
        if (assignedToLobby.getJoinAsPlayer()) {
            logger.info("Joined game {}", assignedToLobby.getLobbyId());
        } else {
            logger.error("Engine does not support being assigned as observer");
        }
    }

    void onGameEndReceived(final GameEnd gameEnd) {
        logger.info("Game has ENDED ####################################################");
        if (gameEnd.getLeaderboard().isEmpty()) {
            logger.error("Leader board is empty");
            return;
        }
        int i = 0;
        for (var playerID : gameEnd.getLeaderboard()) {
            i++;
            if (playerID.intValue() == this.clientId) {
                String text = switch (i) {
                    case 1 -> "I am first.";
                    case 2 -> "I am second.";
                    case 3 -> "I am third.";
                    default -> "I am on place " + i + ".";
                };
                logger.info(text);
            } else {
                logger.info("On place {} is player number {}", i, playerID);
            }
        }
    }

    /**
     * Attempts to join the first available game lobby. Retries until a joinable game is found.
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
                break;
            }

            Thread.sleep(5_000); // Wait before retrying
        }
    }

    /**
     * Connects to the game server.
     *
     * @param ip   the server's IP address
     * @param port the server's port
     * @return the client ID assigned by the server
     * @throws IllegalStateException if the server returns a null client ID
     */
    @SneakyThrows
    private Integer connectToServer(final String ip, final int port) {

        CompletableFuture<ClientAck> clientAckFuture = null;
        for (int i = 0; i < 5; i++) {
            if (i != 0) {
                Thread.sleep(1500 * (i + 3));
            }
            try {
                clientAckFuture = api.connect(ip, port);
                break;
            } catch (IOException e) {
                logger.warn("failed to connect");
            }
        }
        if (clientAckFuture == null) {
            logger.error("Failed to connect to server");
            System.exit(-1);
        }
        var clientAck = clientAckFuture.get();
        logger.trace("Connected to server!");

        if (clientAck.getClientId() == null) {
            throw new IllegalStateException("Client ID is null");
        }

        return clientAck.getClientId();
    }

    /**
     * Registers the client as a player with the given name.
     *
     * @param name the player's name
     * @throws RuntimeException if registration fails
     */
    @SneakyThrows
    private void registerAsPlayer(final String name) {
        var result = api.registerPlayer(name).get();
        if (!result.getSuccess()) {
            throw new RuntimeException("Failed to register as Player: " + result.getError());
        }
        logger.trace("Registered as player!");
    }

    /**
     * Handles game state updates received from the server. Responds based on the current game phase.
     *
     * @param gameState the updated game state
     */
    @SneakyThrows
    private void onGameStateReceived(final GameState gameState) {
        new Thread(() -> {
            logger.trace("GameState received: {}", gameState);
            logger.trace("Game is in phase: {}", gameState.getGamePhase());
            sleep(500);

            if (gameState.getPlayers().isEmpty()) {
                logger.warn("No players in game");
                return;
            }

            switch (gameState.getGamePhase()) {
                case FINISHED -> {
                    leaveGame();
                    joinNewGame();
                }
                case VISUALIZING -> {
                    visualizeMove();
                }
                case PLAYING -> {
                    if (itsMyTurn(gameState)) {
                        logger.trace("It's my turn");
                        if (gameState.getTurns() == 5 || random.nextInt(20)==0){
                            // Sleep longer to trigger over-time event
                            int remainingMilliseconds = gameState.getMoveTimeRemaining();
                            if (remainingMilliseconds < 0 || remainingMilliseconds <= 2_000) {
                                sleep(2_500);
                            }
                            else {
                                int sleepMilliseconds = remainingMilliseconds + remainingMilliseconds / 100;
                                logger.info("Sleeping longer (for {} seconds)", sleepMilliseconds / 1000);
                                sleep(sleepMilliseconds);
                            }
                        }
                        else {
                            sleep(2_000);
                        }
                        int whatAction = random.nextInt(10);
                        //to determine what bot should do, 0=placeFinalBet, 1&2=BetOnStage, 3=SpectatorCard, Rest=rollDice

                        if (whatAction == 0) {
                            if (placeFinalBet(gameState)) {
                                return;
                            }
                        }
                        if (whatAction == 1 || whatAction == 2) {
                            if (betOnStage(gameState)) {
                                return;
                            }
                        }
                        if (whatAction == 3) {
                            if (tryToPlaceSpectatorCard(gameState)) {
                                // return, if we send a packet to the server. Otherwise, do another action.
                                return;
                            }
                        }
                        rollDice();
                        return;
                    }
                    logger.trace("It's not my turn");
                }
            }
        }).start();
    }

    /**
     * Checks if it's the client's turn to play.
     *
     * @param gameState the current game state
     * @return true if it's the client's turn, false otherwise
     */
    private boolean itsMyTurn(final GameState gameState) {
        return gameState.getPlayers().getFirst().getPlayerId().equals(clientId);
    }

    /**
     * Joins a new game after leaving the current one.
     */
    private void joinNewGame() {
        new Thread(() -> {
            Thread.currentThread().setName("Engine " + clientId);
            joinFirstAvailableGame();
        }).start();
    }

    /**
     * Leaves the current game.
     */
    @SneakyThrows
    private void leaveGame() {
        logger.info("Game is over. Leaving game...");
        api.leaveLobby().get();
    }

    /**
     * Rolls the dice during the client's turn.
     */
    @SneakyThrows
    private void rollDice() {
        logger.trace("Rolling dice!");
        var rollDiceFeedback = api.rollDice().get();

        if (!rollDiceFeedback.getSuccess()) {
            logger.warn("Rolling dice failed: {}", rollDiceFeedback.getError());
        }
        logger.trace("Rolled dice successfully.");
    }

    /**
     * Attempts to place a spectator card on the game board.
     *
     * @param gameState the current game state
     * @return true, if a packet is send to the server (via api.placePlayerCard)
     */
    @SneakyThrows
    private boolean tryToPlaceSpectatorCard(final GameState gameState) {
        logger.trace("Trying to place spectator card...");
        var fields = gameState.getBoardSpaces();
        // find own playerCard
        for (var field : fields) {
            if (field.getPlayerCard() == null)
                continue;
            if (field.getPlayerCard().getPlayerId().equals(clientId)) {
                logger.trace("Already placed spectator card");
                return false;
            }
        }

        // Find a suitable space for placing a card
        Integer fieldId = null;
        ArrayList<Integer> fieldNumbers = new ArrayList<Integer>(fields.size());
        for (int i = 1; i < fields.size() - 1; i++) {
            fieldNumbers.add(i);
        }

        while (!fieldNumbers.isEmpty()) {
            var i = fieldNumbers.remove(random.nextInt(fieldNumbers.size()));
            var prev = i == 0 ? null : fields.get(i - 1);
            var field = fields.get(i);
            var next = i == fields.size() - 1 ? null : fields.get(i + 1);

            if (field.getPlayerCard() == null
                && (next != null && next.getPlayerCard() == null)
                && (prev != null && prev.getPlayerCard() == null)
                && field.getCamelIds().isEmpty()) {
                fieldId = field.getSpaceId();
                break;
            }
        }

        if (fieldId == null) {
            logger.trace("No suitable field found for placing spectator card.");
            return false;
        }

        int direction = random.nextBoolean() ? 1 : -1;

        var feedback = api.placePlayerCard(fieldId, direction).get();
        if (!feedback.getSuccess()) {
            logger.warn("Failed to place spectator card");
            // Should return true, to signal the caller, that we called api.placePlayerCard
            return true;
        }

        logger.trace("Spectator card placed successfully.");
        return true;
    }

    /**
     * The action to place a final bet on a Camel. On which and if on winning or losing is
     * decided randomly
     *
     * @param gameState used to acced the number of forward camels in the game
     * @return is true when package to the server was sent
     */
    @SneakyThrows
    private boolean placeFinalBet(GameState gameState) {
        logger.trace("Playing finish card!");
        int numberOfForwardCamels = gameState.getGameConfig().getCamels().size() - 2;
        int randomNum = random.nextInt(0, numberOfForwardCamels); // random camelId
        boolean randomBoolean = Math.random() > 0.5;// random true or false

        if (placedFinalBets.contains(randomNum)) {
            return false;
        }

        var placeFinalBetFeedback = api.placeFinalBet(randomNum, randomBoolean).get();

        if (!placeFinalBetFeedback.getSuccess()) {
            logger.warn("Playing finish card failed: {}", placeFinalBetFeedback.getError());
        } else {
            logger.trace("Playing finish card successfully.");
            placedFinalBets.add(randomNum);
        }
        return true;
    }

    @SneakyThrows
    private boolean betOnStage(final GameState gameState) {
        logger.trace("Bet on stage!");

        var bettingCards = gameState.getBettingCards();
        ArrayList<Integer> camelIds = new ArrayList<Integer>(bettingCards.size());
        for (var card : bettingCards) {
            if (card.getAmount() > 0) {
                camelIds.add(card.getCamelId());
            }
        }

        if (camelIds.isEmpty()) {
            logger.trace("No suitable camel found with remaining betting slips");
            return false;
        }

        int chosenCamelId = camelIds.remove(random.nextInt(camelIds.size())); // random camelId

        var betOnStageFeedback = api.betOnStage(chosenCamelId).get();
        if (!betOnStageFeedback.getSuccess()) {
            logger.warn("Bet on stage failed: {}", betOnStageFeedback.getError());
            return true;
        }

        logger.trace("Bet on stage successfully.");
        return true;
    }

    /**
     * Sends a "move visualized" message to the server, indicating that a move has been processed visually.
     */
    @SneakyThrows
    private void visualizeMove() {
        var feedback = api.moveVisualized().get();
        if (!feedback.getSuccess()) {
            logger.warn("Failed to send \"moveVisualized\" to server.");
        }

        logger.trace("Successfully send \"moveVisualized\" to server.");
    }

    /**
     * Pauses the execution for a specified duration.
     *
     * @param ms the duration in milliseconds
     */
    @SneakyThrows
    private void sleep(int ms) {
        Thread.sleep(ms);
    }
}
