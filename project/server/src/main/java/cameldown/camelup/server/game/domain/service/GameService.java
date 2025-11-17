package cameldown.camelup.server.game.domain.service;

import cameldown.camelup.server.application.EventHandlerAlreadySetException;
import cameldown.camelup.server.application.IdGenerator;
import cameldown.camelup.server.game.domain.*;
import cameldown.camelup.server.game.handler.GameUpdateSender.GameUpdate;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static cameldown.camelup.server.game.domain.GamePhase.FINISHED;
import static cameldown.camelup.server.game.domain.GamePhase.VISUALIZING;
import static java.util.Collections.emptyList;

/**
 * Service class responsible for managing and modifying the game state.
 * <p>
 * This class provides a central mechanism to create, update, and manage games,
 * including player actions, event notifications, and game state transitions.
 * It maintains game instances, maps clients to their games, and handles events
 * such as game creation, state changes, and client interactions.
 * <p>
 * Features:
 * - Game creation and lifecycle management
 * - Event handling and notifications
 * - Managing player and observer participation in games
 * - Supporting player actions like rolling dice, placing bets, and playing cards
 */
@RequiredArgsConstructor
public class GameService {
    private static final Logger logger = LoggerFactory.getLogger(GameService.class);
    private final IdGenerator idGenerator = new IdGenerator();
    private final Map<Integer, Game> games = Collections.synchronizedMap(new LinkedHashMap<>()); // keep sorting order
    private final ConcurrentMap<Integer, Game> clientsInGame = new ConcurrentHashMap<>();
    public Consumer<GameUpdate> onGameChangedHandler;
    private final Map<EventType, Consumer<?>> eventHandlers = new ConcurrentHashMap<>();

    /**
     * Enumeration representing types of events that can occur within a game.
     */
    public enum EventType {
        PLAYER_JOINED_GAME,
        PLAYER_LEFT_GAME,
    }

    /**
     * Helper method to notify an event handler, if it's set.
     *
     * @param eventHandler the event handler to notify
     * @param obj          the object to pass to the handler
     * @param <T>          the type of the object being passed
     */
    private static <T> void notifyEventHandler(final Consumer<T> eventHandler, final T obj) {
        if (eventHandler != null) {
            eventHandler.accept(obj);
        }
    }

    /**
     * Sets the global game change event handler. Throws an exception if it's already set.
     *
     * @param onGameChangedHandler the handler to invoke when a game changes
     */
    public void addOnGameChangedEventHandler(final Consumer<GameUpdate> onGameChangedHandler) {
        if (this.onGameChangedHandler != null) {
            throw new EventHandlerAlreadySetException();
        }
        this.onGameChangedHandler = onGameChangedHandler;
    }

    /**
     * Triggers a specific event and notifies the registered handler, if any.
     *
     * @param eventType the type of event
     * @param obj       the event data
     * @param <T>       the type of the event data
     */
    public <T> void notifyEvent(EventType eventType, final T obj) {
        Consumer<T> handler = (Consumer<T>) eventHandlers.get(eventType);
        if (handler != null) {
            handler.accept(obj);
        }
    }

    /**
     * Registers a handler for a specific event type. Throws an exception if a handler
     * is already registered for the event type.
     *
     * @param eventType the type of event
     * @param handler   the event handler
     * @param <T>       the type of event data
     */
    public <T> void addEventHandler(EventType eventType, final Consumer<T> handler) {
        if (eventHandlers.containsKey(eventType)) {
            throw new EventHandlerAlreadySetException();
        }
        eventHandlers.put(eventType, handler);
    }

    /**
     * Retrieves the game a specific client is participating in, if any.
     *
     * @param clientId the client's ID
     * @return an optional containing the game or empty if the client is not in a game
     */
    public Optional<Game> getGameForClientId(final int clientId) {
        return Optional.ofNullable(clientsInGame.get(clientId));
    }

    public boolean isClientInGame(final int clientId) {
        return clientsInGame.containsKey(clientId);
    }

    /**
     * Retrieves the game a specific client is participating in, or throws an exception if none exists.
     *
     * @param clientId the client's ID
     * @return the game the client is participating in
     * @throws DomainException if the client is not in a game
     */
    public Game getRequiredGameForClientId(final int clientId) {
        var game = getGameForClientId(clientId);
        if (game.isEmpty()) {
            throw new DomainException("Game for client " + clientId + " does not exist. The participant is probably not in the game anymore.");
        }

        return game.orElseThrow();
    }

    /**
     * Lists a specified number of the most recent games, sorted in reverse order of creation.
     *
     * @param amount the number of recent games to list
     * @return a list of recent games
     */
    public List<Game> listRecentGames(int amount) {
        if (amount < 1 || amount > 100) {
            throw new DomainException("Number of games must be between 1 and 100");
        }
        final var games = new ArrayList<>(this.games.values());
        Collections.reverse(games);
        return games.stream()
            .filter(game -> FINISHED.equals(game.getGamePhase()) && !game.isCancelledInCreationGamePhase())
            .limit(amount)
            .toList();
    }

    /**
     * Retrieves a game by its ID.
     *
     * @param gameId the game's ID
     * @return the game
     * @throws DomainException if the game does not exist
     */
    public Game getGame(int gameId) {
        var game = games.get(gameId);
        if (game == null) {
            throw new DomainException("Game with id " + gameId + "does not exist.");
        }

        return game;
    }

    /**
     * Creates a new game with the specified configuration and name.
     *
     * @param config the configuration for the game
     * @param name   the name of the game
     * @return the newly created game
     */
    public Game createGame(GameConfiguration config, String name) {
        var gameId = idGenerator.createId();
        final var game = new Game(gameId, name, config, this::onTimeExpiredHandler);
        games.put(gameId, game);
        logger.info("Created game with id {}", gameId);
        return game;
    }

    /**
     * Handles the expiration of a timer in the game and raises a game change event.
     *
     * @param game   the game where the timer expired
     * @param reason the reason the timer expired
     */
    public void onTimeExpiredHandler(final Game game, final TimerExpiredReason reason) {
        logger.trace("Raising game changed event because a timer for game {} expired with reason {}", game.getId(), reason.name());
        raiseGameChangedEventForAllParticipantsForGame(game.getId());
    }

    /**
     * Handles the client action of rolling the dice, which also moves a camel in the game.
     *
     * @param clientId the ID of the client performing the action
     */
    public void rollDice(final int clientId) {
        var game = getRequiredGameForClientId(clientId);
        game.rollDiceAndMoveCamel(clientId);
    }

    /**
     * Raises a game change event for the game with the corresponding id
     *
     * @param gameId the game to raise the event for
     */
    public void raiseGameChangedEventForAllParticipantsForGame(int gameId) {
        final var game = getGame(gameId);
        this.raiseGameChangedEventForAllParticipants(game, new TreeSet<>(game.getParticipantIds()));
    }

    /**
     * Raises a game change event for the game associated with the given player.
     *
     * @param clientId the ID of the client
     */
    public void raiseGameChangedEventForAllParticipants(int clientId) {
        final var game = getRequiredGameForClientId(clientId);
        this.raiseGameChangedEventForAllParticipants(game, new TreeSet<>(game.getParticipantIds()));
    }

    /**
     * Raises a game change event for the game associated with the given player.
     *
     * @param gameId    the game to raise the event for
     * @param clientIds the clients to notify
     */
    public void raiseGameChangedEventForParticipants(final int gameId, Integer... clientIds) {
        final var game = getGame(gameId);
        this.raiseGameChangedEventForAllParticipants(game, Set.of(clientIds));
    }

    /**
     * Raises a game change event for the specified game.
     *
     * @param game the game that has changed
     */
    private void raiseGameChangedEventForAllParticipants(final Game game, final Set<Integer> clientIds) {
        notifyEventHandler(onGameChangedHandler, new GameUpdate(game, clientIds));
    }

    /**
     * Allows a player to place a final bet on the game outcome.
     *
     * @param clientId the ID of the client making the bet
     * @param camelId  the ID of the camel being bet on
     * @param isFirst  true if the bet is on the camel finishing first, false otherwise
     */
    public void finalBet(final int clientId, final int camelId, boolean isFirst) {
        var game = getRequiredGameForClientId(clientId);
        game.playFinishCard(clientId, camelId, isFirst);
    }

    /**
     * Allows a player to place a card affecting the game board.
     *
     * @param clientId the ID of the client placing the card
     * @param spaceId  the ID of the space where the card will be placed
     * @param forward  true if the card moves forward, false if backward
     */
    public void placePlayerCard(final int clientId, final int spaceId, final boolean forward) {
        var game = getRequiredGameForClientId(clientId);
        game.playSpectatorCard(clientId, spaceId, forward ? Direction.FORWARD : Direction.BACKWARD);
    }

    /**
     * Allows a player to place a bet on the stage outcome.
     *
     * @param clientId the ID of the client making the bet
     * @param camelId  the ID of the camel being bet on
     */
    public void stageBet(final int clientId, final int camelId) {
        var game = getRequiredGameForClientId(clientId);
        game.drawBettingSlip(clientId, camelId);
    }

    /**
     * Marks a visualization of a move as complete for the client.
     *
     * @param clientId the ID of the client
     * @return true, if all clients have visualized
     */
    public boolean moveVisualized(final int clientId) {
        var game = getRequiredGameForClientId(clientId);
        if (!List.of(VISUALIZING, FINISHED).contains(game.getGamePhase())) {
            logger.warn("Client " + clientId + " was visualizing during game phase " + game.getGamePhase());
        }
        return game.moveVisualizedFor(clientId);
    }

    /**
     * Starts a game, transitioning it to an active state using the provided player turn order.
     *
     * @param gameId          the ID of the game to start
     * @param playerTurnOrder the order in which the players will play
     */
    public void startGame(final int gameId, final List<Integer> playerTurnOrder) {
        var game = getGame(gameId);
        game.start(playerTurnOrder);
        logger.trace("Raising game changed event because game {} started", gameId);
        raiseGameChangedEventForAllParticipantsForGame(game.getId());
    }

    /**
     * Starts a game, transitioning it to an active state using a random player order.
     *
     * @param gameId the ID of the game to start
     */
    public void startGame(final int gameId) {
        var game = getGame(gameId);
        game.start();
        logger.trace("Raising game changed event because game {} started", gameId);
        raiseGameChangedEventForAllParticipantsForGame(game.getId());
    }

    /**
     * Requests to pause to game in the next available playing state.
     *
     * @param gameId the ID of the game to pause
     * @return the pause game request as future. When the game is paused, the future will be completed.
     */
    public CompletableFuture<Void> pauseGame(final int gameId) {
        var game = getGame(gameId);

        return game.pause().thenRun(() -> {
            logger.trace("Raising game changed event because game {} paused", gameId);
            raiseGameChangedEventForAllParticipantsForGame(game.getId());
        });
    }

    /**
     * Resumes a paused game.
     *
     * @param gameId the ID of the game to resume
     */
    public void resumeGame(final int gameId) {
        var game = getGame(gameId);

        game.resume();

        logger.trace("Raising game changed event because game {} resumed", gameId);
        raiseGameChangedEventForAllParticipantsForGame(game.getId());
    }

    /**
     * Cancels a created, not started game lobby
     *
     * @param gameId the ID of the game to cancel
     */
    public void cancelGameLobby(final int gameId) {
        cancelGame(gameId, emptyList());
    }

    /**
     * Cancels a game and removes it if it is still in the created phase.
     *
     * @param gameId            the ID of the game to cancel
     * @param playerWinnerOrder the order of players who won (if applicable)
     */
    public void cancelGame(final int gameId, final List<Integer> playerWinnerOrder) {
        var game = getGame(gameId);

        game.cancel(playerWinnerOrder);
        logger.trace("Raising game changed event because game {} got cancelled", game);
        raiseGameChangedEventForAllParticipantsForGame(game.getId());
    }

    /**
     * Allows a client to join a game as a player.
     *
     * @param clientId   the ID of the client joining
     * @param playerName the name of the player
     * @param gameId     the ID of the game to join
     */
    public void joinGameAsPlayer(final int clientId, final String playerName, final int gameId) {
        logger.trace("Client {}('{}') tries to join game {} as player", clientId, playerName, gameId);

        var gameClientIsAlreadyIn = clientsInGame.get(clientId);
        if (gameClientIsAlreadyIn != null) {
            throw new DomainException("Game client " + clientId + " already joined game " + gameClientIsAlreadyIn.getId());
        }

        var game = getGame(gameId);

        game.joinAsPlayer(clientId, playerName);
        clientsInGame.put(clientId, game);
        notifyEvent(EventType.PLAYER_JOINED_GAME, game);
    }

    /**
     * Allows a client to join a game as an observer.
     *
     * @param clientId the ID of the client joining
     * @param gameId   the ID of the game to join
     */
    public void joinGameAsObserver(final int clientId, final int gameId) {
        logger.trace("Client {} joins game {} as observer", clientId, gameId);

        var participant = clientsInGame.get(clientId);
        if (participant != null) {
            throw new DomainException("Game client " + clientId + " already joined game " + participant.getId());
        }
        var game = getGame(gameId);
        game.joinAsObserver(clientId);
        clientsInGame.put(clientId, game);
    }


    /**
     * Lists all currently active games (excluding finished games).
     *
     * @return a list of active games
     */
    public List<Game> listCurrentGames() {
        return this.games.values()
            .stream()
            .filter(game -> !FINISHED.equals(game.getGamePhase()))
            .collect(Collectors.toList());
    }


    /**
     * Attempts to remove a client from their current game, if they are participating in one.
     *
     * @param clientId the ID of the client to remove
     * @return true if the client got removed and false, if they are not participating in one
     */
    public boolean attemptRemoveClientFromGame(final int clientId) {
        var game = clientsInGame.get(clientId);
        if (game == null) {
            return false; // player was not in game
        }

        clientsInGame.remove(clientId);
        game.removeParticipant(clientId);

        notifyEvent(EventType.PLAYER_LEFT_GAME, game);
        return true;
    }
}
