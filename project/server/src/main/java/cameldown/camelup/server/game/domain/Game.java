package cameldown.camelup.server.game.domain;

import cameldown.camelup.server.application.CloseableReentrantLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

import org.apache.commons.lang3.time.StopWatch;

import static cameldown.camelup.server.game.domain.FinishReason.ADMIN;
import static cameldown.camelup.server.game.domain.FinishReason.NO_PLAYER_LEFT;
import static cameldown.camelup.server.game.domain.GamePhase.*;
import static cameldown.camelup.server.game.domain.Player.State.CURRENT_STAGE_FORFEIT;
import static cameldown.camelup.server.game.domain.Player.State.DISCONNECTED;
import static cameldown.camelup.server.game.domain.TimerExpiredReason.*;

enum FinishReason {
    REGULAR,
    NO_PLAYER_LEFT,
    TIMER,
    ADMIN,
    MAX_TURN_COUNT
}

/**
 * A game consists of multiple players, follows specific game phases and manages timing, turns, and completion conditions.
 */

public class Game {
    private static final Logger logger = LoggerFactory.getLogger(Game.class);

    // A game has [2, 6] participants
    // LinkedHashMap to keep insertion order
    private final LinkedHashMap<Integer, Player> players = new LinkedHashMap<>();
    private final Queue<Player> playersQueue = new ConcurrentLinkedQueue<>();
    private final Map<Integer, Observer> observers = new HashMap<>();
    private final Map<Integer, Participant> participants = new HashMap<>();

    // A game field has [3, 32768] fields
    private final ArrayList<Field> fields = new ArrayList<>();

    private final Camels camels;

    private final List<Camel> forwardCamelsNotYetRolled = new ArrayList<>();
    private final Random random = new Random();
    private final ArrayList<CamelAction> camelActions = new ArrayList<>();
    private final GameConfiguration config;
    private final CamelStack finishLineStack = new CamelStack();
    private final ArrayList<FinishCard> winnerFinishCardsStack = new ArrayList<>();
    private final ArrayList<FinishCard> loserFinishCardsStack = new ArrayList<>();
    private final BiConsumer<Game, TimerExpiredReason> onTimeExpiredHandler;
    private final Timer timer = new Timer();
    private final int id;
    private final String name;
    private final CloseableReentrantLock closableLock = new CloseableReentrantLock();
    private final List<Player> leaderboard = new ArrayList<>();
    private TimerTask thinkingTimerTask;
    private TimerTask visualizationTimerTask;
    private TimerTask gameTimerTask;
    private GamePhase gamePhase;
    private int turns;
    private boolean backwardCamelDiceRolled = false;
    private final StopWatch playerTimeStopWatch = new StopWatch();
    private final StopWatch gameTimeStopWatch = new StopWatch(); // https://commons.apache.org/proper/commons-lang/javadocs/api-release/index.html
    private Instant pausedPlayerTime;
    private boolean visualizeTwice = false; // this should be only set and reset by playerTurnFinished()
    private CompletableFuture<Void> pauseRequest;
    private boolean cancelledInCreationGamePhase;
    private boolean lastPlayerRanOutOfTime = false;

    public Game(final int id, final String name, GameConfiguration config, final BiConsumer<Game, TimerExpiredReason> onTimeExpiredHandler) {
        this.id = id;
        if (name.length() > 20 || name.isEmpty()) {
            throw new IllegalArgumentException("Name must not be longer than 20 characters and not empty");
        }
        this.name = name;
        this.config = config;
        this.onTimeExpiredHandler = onTimeExpiredHandler;
        this.camels = config.getCamels();
        gamePhase = CREATED;
    }

    public void lock() {
        closableLock.lock();
    }

    public void unlock() {
        closableLock.unlock();
    }

    public GamePhase getGamePhase() {
        return gamePhase;
    }

    public List<Field> getFields() {
        return Collections.unmodifiableList(fields);
    }

    public Collection<Camel> getForwardCamels() {
        return Collections.unmodifiableCollection(camels.getForwardCamels());
    }

    public Collection<Camel> getCamels() {
        return Collections.unmodifiableCollection(camels.getAllCamels());
    }

    public GameConfiguration getConfig() {
        return config;
    }

    public int getTurns() {
        return turns;
    }

    public ArrayList<CamelAction> getCamelActions() {
        return camelActions;
    }

    public ArrayList<FinishCard> getWinnerFinishCardsStack() {
        return winnerFinishCardsStack;
    }

    public ArrayList<FinishCard> getLoserFinishCardsStack() {
        return loserFinishCardsStack;
    }

    /**
     * @return the remaining time in milliseconds the active player has for their turn. Number is negativ in special cases.
     */
    public int getPlayerTime() {
        if (lastPlayerRanOutOfTime && gamePhase == VISUALIZING) {
            return -1;
        }
        if (gamePhase != PLAYING) {
            return -2;
        }
        if (playerTimeStopWatch.isStopped()) {
            return -3;
        }
        var restTime = config.getThinkingTime() - (int) playerTimeStopWatch.getTime(TimeUnit.MILLISECONDS);
        if (restTime < 0) {
            return -1;
        }
        return restTime;
    }

    /**
     * @return The duration in milliseconds the game is running minus the pause times
     */
    public int getGameTime() {
        return (int) gameTimeStopWatch.getTime(TimeUnit.MILLISECONDS);
    }

    /**
     * Starts the game using a random player turn order
     */
    public void start() {
        start(getRandomPlayerTurnOrder());
    }

    /**
     * Starts the game using the provided player turn order
     *
     * @param playerTurnOrder the order in which the players will play
     */
    public void start(final List<Integer> playerTurnOrder) {
        try (var lock = closableLock.acquireLock()) {
            if (playerTurnOrder == null || playerTurnOrder.isEmpty()) {
                throw new IllegalArgumentException("Player turn order must not be empty");
            }

            if (!CREATED.equals(this.gamePhase)) {
                throw new DomainException("Game is already running");
            }
            if (this.players.size() != this.getConfig().getMaxPlayerCount()) {
                throw new DomainException("Game must be full!");
            }

            createPlayerTurnQueue(playerTurnOrder);

            setupStartCoins();
            setupFields();
            setupCamelsOnFields();
            setupFinishCards();
            resetLap();

            startGameTimer();
            gamePhase = PLAYING;
            startOrResumePlayerTimer();
        }
    }

    /**
     * Initially creates the queue which represents the player order
     *
     * @param playerTurnOrder the turn order of the players
     */
    private void createPlayerTurnQueue(final List<Integer> playerTurnOrder) {
        for (var playerId : playerTurnOrder) {
            final var player = players.get(playerId);
            if (player == null) {
                playersQueue.clear();
                throw new RuntimeException("Player " + playerId + " is not in the game.");
            }

            playersQueue.add(player);
        }
    }

    /**
     * @return a random player turn order
     */
    private ArrayList<Integer> getRandomPlayerTurnOrder() {
        var playerTurnOrder = new ArrayList<>(players.keySet());
        Collections.shuffle(playerTurnOrder, random);
        return playerTurnOrder;
    }

    /**
     * This function is only public because of tests
     *
     * @return true if the all participants of the game finished visualization, false otherwise
     */
    public boolean isVisualizationFinished() {
        return this.participants.values().stream()
            .allMatch(Participant::isMoveVisualized);
    }

    /**
     * Tell the domain, that a client has finished visualizing
     *
     * @param clientId The ID of the client, that finsihed visualizing
     * @return true, if all clients have visualized
     */
    public boolean moveVisualizedFor(int clientId) {
        try (var lock = closableLock.acquireLock()) {
            if (!gamePhase.equals(VISUALIZING)) {
                return false;
            }
            var participant = participants.get(clientId);
            participant.setMoveVisualized(true);

            return evaluateVisualization();
        }
    }

    /**
     * @return true, if visualization is finished
     */
    private boolean evaluateVisualization() {
        if (this.isVisualizationFinished()) {
            if (visualizationTimerTask != null) {
                visualizationTimerTask.cancel();
            }
            visualizationFinished();
            return true;
        }
        return false;
    }

    /**
     * Sets the move visualized state of all participants to false
     */
    private void resetVisualization() {
        for (var participant : participants.values()) {
            participant.setMoveVisualized(false);
        }
    }

    /**
     * Starts or resumes the player timer
     */
    private void startOrResumePlayerTimer() {
        if (playerTimeStopWatch.isSuspended()) {
            playerTimeStopWatch.resume();
        } else {
            playerTimeStopWatch.start();
        }
        lastPlayerRanOutOfTime = false;

        int remainingTimeInMilliseconds = (int) (this.config.getThinkingTime() - this.playerTimeStopWatch.getTime(TimeUnit.MILLISECONDS));
        if (remainingTimeInMilliseconds < 0)
            remainingTimeInMilliseconds = 0;
        var currentPlayerAtTimeOfStartingTimer = currentPlayer();
        thinkingTimerTask = createTimerTask(() -> handlePlayerTimeIsUp(currentPlayerAtTimeOfStartingTimer), THINKING_TIME_OVER);
        startTimer(thinkingTimerTask, remainingTimeInMilliseconds);
    }


    /**
     * Punishes the player if the player timer is up
     *
     * @param player the player for whom the time has expired
     * @return true if the current player got punished, false otherwise
     */
    private boolean handlePlayerTimeIsUp(Player player) {
        try (var lock = closableLock.acquireLock()) {
            if (player != currentPlayer()) {
                logger.warn("Game {}: Time is up for player: {}, which is not the current player: {}", id, player, currentPlayer());
                return false;
            }
            lastPlayerRanOutOfTime = true;
            punishPlayer(player);

            return true;
        }
    }

    private void startGameTimerFor(int ms) {
        gameTimerTask = createTimerTask(this::finishViaGameTimer, GAME_TIME_OVER);
        startTimer(gameTimerTask, ms);
    }

    private void startGameTimer() {
        gameTimeStopWatch.reset();
        gameTimeStopWatch.start();
        startGameTimerFor(config.getMaxGameDuration());
    }

    private void resumeGameTimer() {
        final var passedGameTime_ms = gameTimeStopWatch.getTime(TimeUnit.MILLISECONDS);
        var remainingTime = this.config.getMaxGameDuration() - passedGameTime_ms;
        if (remainingTime < 0) {
            remainingTime = 0;
        }
        gameTimeStopWatch.resume();
        startGameTimerFor((int) remainingTime);
    }

    private void startTimer(TimerTask task, int ms) {
        timer.schedule(task, ms);
    }

    /**
     * @param action             The action returns a boolean. If the boolean is true, the onTimeExpiredHandler is called, else it is not.
     * @param timerExpiredReason
     * @return
     */
    private TimerTask createTimerTask(final BooleanSupplier action, final TimerExpiredReason timerExpiredReason) {
        return new TimerTask() {
            @Override
            public void run() {
                if (action.getAsBoolean()) {
                    onTimeExpiredHandler.accept(Game.this, timerExpiredReason);
                }
            }
        };
    }

    /**
     * Stops all timers
     */
    private void stopTimers() {
        if (!gameTimeStopWatch.isSuspended() && !gameTimeStopWatch.isStopped()) {
            gameTimeStopWatch.suspend();
        }

        if (!playerTimeStopWatch.isSuspended() && !playerTimeStopWatch.isStopped()) {
            playerTimeStopWatch.suspend();
        }

        if (thinkingTimerTask != null) {
            thinkingTimerTask.cancel();
        }
        if (visualizationTimerTask != null) {
            visualizationTimerTask.cancel();
        }

        if (gameTimerTask != null) {
            gameTimerTask.cancel();
        }
    }

    /**
     * Punished a player who performed an illegal action
     *
     * @param playerToBePunished the player to be punished
     */
    private synchronized void punishPlayer(Player playerToBePunished) {
        final var penalty = config.getIllegalMovePenalty();
        switch (penalty) {
            case FORFEIT_CURRENT_STAGE:
                playerToBePunished.setState(CURRENT_STAGE_FORFEIT);
                break;
            case FORFEIT_GAME:
                playerToBePunished.setState(Player.State.GAME_FORFEIT);
                if (allPlayersDisconnectedOrMustForfeitGame()) {
                    finish(NO_PLAYER_LEFT);
                }
                break;
            default:
                throw new RuntimeException("Unknown IllegalMovePenalty: " + penalty);
        }

        if (playerToBePunished == currentPlayer() && gamePhase != CREATED && gamePhase != FINISHED) {
            playerTurnFinished();
        }
    }

    /**
     * Should be called if all Players have visualized the turn,
     * or if the visualization time is up.
     */
    private void visualizationFinished() {
        try (var lock = closableLock.acquireLock()) {
            resetVisualization();
            if (visualizeTwice) {
                playerTurnFinished();
                return;
            }
            if (isGameOver()) {
                return;
            }

            if (this.pauseRequest != null) {
                completePauseRequest();
                return;
            }

            gamePhase = PLAYING;
            startOrResumePlayerTimer();
        }
    }

    /**
     * Ends a player turn.
     * Should be called at the end of the public action methods,
     * or if the player time is up,
     * or if the current player is removed.
     */
    private void playerTurnFinished() {
        playerTimeStopWatch.reset();

        // finishes the current lap if the lap is over, or no player is allowed to play anymore in the current lap
        if ((isLapOver() || noPlayerIsPlayingAndSomeMustForfeitStage()) && gamePhase != FINISHED) {
            if (!visualizeTwice) { // lap is over
                evaluateLap();
                visualizeTwice = true;
                startVisualization();
                return;
            } else {
                visualizeTwice = false;
                resetLap();
            }
        }
        if(gamePhase != FINISHED) {
            nextTurn();
        }


        if (isGameOver()) {
            finish(FinishReason.REGULAR);
            return;
        }

        advanceToNextPlayer();
        startVisualization();
    }

    /**
     * Cancels the game.
     *
     * @param playerWinnerOrder Sets the player winning order of the game.
     */
    public void cancel(List<Integer> playerWinnerOrder) {
        try (var lock = closableLock.acquireLock()) {
            finish(ADMIN, playerWinnerOrder);
        }
    }

    /**
     * Requests to pause to game in the next available playing state.
     *
     * @return the pause game request as future. When the game is paused, the future will be completed.
     */
    public CompletableFuture<Void> pause() {
        try (var lock = closableLock.acquireLock()) {
            switch (gamePhase) {
                case VISUALIZING -> {
                    this.pauseRequest = new CompletableFuture<>();
                    return pauseRequest;
                }
                case PLAYING -> {
                    this.pauseRequest = new CompletableFuture<>();
                    return completePauseRequest();
                }
                default -> throw new DomainException("Cannot pause game in phase: " + gamePhase);
            }
        }
    }

    /**
     * Completes the pending future when the game was paused
     *
     * @return the completed future
     */
    private CompletableFuture<Void> completePauseRequest() {
        stopTimers();
        gamePhase = PAUSED;
        var request = this.pauseRequest;
        this.pauseRequest = null;

        request.complete(null);
        return request;
    }

    /**
     * Resumes the game when it is paused.
     */
    public void resume() {
        try (var lock = closableLock.acquireLock()) {
            if (!PAUSED.equals(gamePhase)) {
                throw new DomainException("Cannot resume game because it is not paused. It is in phase: " + gamePhase);
            }
            // The player timer is resumed, when the viszualization is finished
            resumeGameTimer();
            startVisualization();
        }
    }

    /**
     * Ends the game with the reason that the game timer has expired
     */
    private boolean finishViaGameTimer() {
        try (var lock = closableLock.acquireLock()) {
            finish(FinishReason.TIMER);
            return true;
        }
    }

    /**
     * Finished the game when it ends normally
     *
     * @param reason the reason why the game ended
     */
    private void finish(FinishReason reason) {
        finish(reason, Collections.emptyList());
    }

    /**
     * Finishes the game
     *
     * @param reason        the reason why the game finished
     * @param playerRanking the winner ranking of the players
     */
    private synchronized void finish(FinishReason reason, List<Integer> playerRanking) {
        logger.info("Finishing game with reason {}", reason);
        if (this.gamePhase == FINISHED) {
            // Game already finished
            return;
        }
        stopTimers();

        if (ADMIN == reason) {
            createLeaderboardByRanking(playerRanking);
            if (CREATED.equals(gamePhase)) {
                this.cancelledInCreationGamePhase = true;
            }
        } else {
            evaluateGame();
            createLeaderboardByCoins();
        }

        this.gamePhase = FINISHED;
    }

    /**
     * Increments the turn number and checks if too many turns were made.
     * This function should only be called by playerTurnFinished().
     */
    private void nextTurn() {
        if (turns >= config.getMaxTurns()) {
            throw new RuntimeException("maximum number of turns is already reached. Cannot go to next turn.");
        }
        turns++;
        if (turns == config.getMaxTurns()) {
            finish(FinishReason.MAX_TURN_COUNT);
        }
    }

    /**
     * This method should be called in the beginning of all player Actions methods:
     * - drawBettingSlip()
     * - playSpectatorCard()
     * - playFinishCard()
     * - rollDiceAndMoveCamel()
     *
     * @param playerId The ID of the player, that wants to do an action
     */
    private void preparePlayerAction(int playerId) {
        // check if it is the players turn
        var player = players.get(playerId);
        var currentPlayer = currentPlayer();
        if (currentPlayer == null || currentPlayer != player) {
            handleIllegalMoveAndThrow(player, "Client " + player.getId() + " is not on the turn. Expected client: " + currentPlayer.getId());
        }
        if (PAUSED.equals(gamePhase)) {
            // no punishment, otherwise players / engines could be punished while they did a valid action on their client
            throw new DomainException("Client " + player.getId() + " can't play in gamephase: PAUSED");
        }
        if (!PLAYING.equals(gamePhase)) {
            handleIllegalMoveAndThrow(player, "Gamephase is not playing. Current gamephase: " + gamePhase);
        }

        // Stop timer
        this.thinkingTimerTask.cancel();
    }

    /**
     * Punish player, which did an illegal move.
     *
     * @param player  The player, who did an illegal move
     * @param message The message of the exception that is thrown
     * @throws IllegalMoveException
     */
    private void handleIllegalMoveAndThrow(final Player player, String message) {
        if (gamePhase != FINISHED) {
            punishPlayer(player);
        }
        throw new IllegalMoveException(message);
    }

    /**
     * Switches to the next player whose turn it is
     * Should only be called in playerTurnFinished()
     */
    private void advanceToNextPlayer() {
        if (isGameOver()) {
            return;
        }
        if (playersQueue.stream()
            .allMatch(player -> player.getState() != Player.State.PLAYING)) {
            throw new IllegalStateException("No player is in state PLAYING");
        }

        Runnable switchToNextPlayer = () -> {
            this.playersQueue.add(this.playersQueue.remove());
        };
        switchToNextPlayer.run();

        // iterate over players until a playing player is found
        while (currentPlayer().getState() != Player.State.PLAYING) {
            if (isGameOver()) {
                return;
            }

            switchToNextPlayer.run();
        }
    }

    /**
     * Initially creates the number of fields using the config
     */
    private void setupFields() {
        for (int i = 0; i < config.getNumberOfFields(); i++) {
            fields.add(new Field(i));
        }
    }

    private void setupCamelsOnFields() {
        // (21) At the beginning of the game, the starting position is determined for each camel: For each camel
        // a die is rolled and starting from the finish line the camel is moved in the corresponding direction
        // according to the number of eyes (see below).
        for (Camel fwCamel : camels.getForwardCamels()) {
            final int moves = rollDice();
            final Field field = fields.get(moves);
            fwCamel.setField(field);
            field.getCamelStack().putOnTop(new CamelStack(fwCamel));
        }
        for (Camel bwCamel : camels.getBackwardCamels()) {
            final int moves = rollDice();
            final Field field = fields.get(fields.size() - 1 - moves);
            bwCamel.setField(field);
            field.getCamelStack().putOnTop(new CamelStack(bwCamel));
        }
    }

    /**
     * Initially creates finish cards for each forward camel
     */
    private void setupFinishCards() {
        for (Player player : players.values()) {
            for (Camel fwCamel : camels.getForwardCamels()) {
                player.addFinishCard(fwCamel);
            }
        }
    }

    /**
     * Initially provides each player three coins
     */
    private void setupStartCoins() {
        for (Player player : players.values()) {
            player.setCoins(3);
        }
    }


    /**
     * Resets the lap to the initial state when a new lap begins
     */
    private void resetLap() {
        // (24) At the beginning of a lap, all dice are available, each spectator card is with the
        // corresponding player and all betting slips are on the corresponding tents (sorted in the order above).

        // Reset dice
        camelActions.clear();
        backwardCamelDiceRolled = false;
        forwardCamelsNotYetRolled.clear();
        forwardCamelsNotYetRolled.addAll(camels.getForwardCamels());

        // Reset spectator cards
        for (Field field : fields) {
            if (field.hasSpectatorCard()) {
                field.setSpectatorCard(null);
            }
        }
        for (Player player : players.values()) {
            player.setSpectatorCardUsed(false);
            if (player.getState() == CURRENT_STAGE_FORFEIT) {
                player.setState(Player.State.PLAYING);
            }
        }

        // Reset betting slips
        for (Player player : players.values()) {
            player.getBettingSlips().clear();
        }
        for (Camel fwCamel : camels.getForwardCamels()) {
            fwCamel.resetBettingSlips(this.config.getNumberOfBettingSlipsPerCamel());
        }
    }

    public boolean isGameOver() {
        return !finishLineStack.getCamels().isEmpty() || FINISHED.equals(gamePhase);
    }

    /**
     * Are there any more dice to roll
     *
     * @return true means that the lap is over and there aren't any more dice to roll
     */
    private boolean isLapOver() {
        if (FINISHED.equals(gamePhase)) {
            return true;
        }
        return forwardCamelsNotYetRolled.isEmpty() && backwardCamelDiceRolled;
    }

    /**
     * Randomly chose a number of moves a camel should move
     *
     * @return number of moves
     */
    private int rollDice() {
        return random.nextInt(1, this.config.getMaxDiceRollResult() + 1);
    }

    /**
     * Roll a dice to decide which camel should move, and how much.
     * The move count is always positive, even for backward camels.
     *
     * @return a CamelAction that informs which Camel should move how much
     */
    private CamelAction choseDiceAndRoll() {
        final int moves = rollDice();

        if (isLapOver()) {
            throw new RuntimeException("No more dice to roll");
        }
        int numberOfDiceInPyramid = forwardCamelsNotYetRolled.size();
        if (!backwardCamelDiceRolled) {
            numberOfDiceInPyramid++;
        }
        int camelNumber = random.nextInt(numberOfDiceInPyramid);
        if (!backwardCamelDiceRolled) {
            if (camelNumber == 0) {
                backwardCamelDiceRolled = true;
                // this means the dice for the backward camels was chosen
                var bwCamels = camels.getBackwardCamels();
                camelNumber = random.nextInt(bwCamels.size());
                Camel backwardCamel = bwCamels.get(camelNumber);
                return new CamelAction(backwardCamel, moves);
            }
            camelNumber--;
        }
        final Camel camel = forwardCamelsNotYetRolled.remove(camelNumber);
        return new CamelAction(camel, moves);
    }


    /**
     * Performs dice roll action by a player and moves the camel
     *
     * @param playerId the player who performs the action
     */
    public void rollDiceAndMoveCamel(int playerId) {
        try (var lock = closableLock.acquireLock()) {
            preparePlayerAction(playerId);

            final CamelAction action = choseDiceAndRoll();
            camelActions.add(action);
            final Camel camel = action.camel();
            final boolean backward = camel.getDirection().equals(Direction.BACKWARD);

            var field = camel.getField();
            var stackOnField = field.getCamelStack();
            if (stackOnField == null)
                throw new RuntimeException("No camel stack on field");

            // (33) Special Rule: If a backward-running camel is moved, which is part of a camel
            // stack in which the other backward-running camel is above it in the stack, then the upper
            // backward-running camel is moved instead.
            CamelStack stackOfCamel = backward ?
                stackOnField.moveOutStackOfUpperMostBackwardCamel()
                : stackOnField.moveOut(camel);

            if (stackOfCamel == null) {
                throw new RuntimeException("Camel not found on field");
            }
            if (field != fields.get(field.getFieldNumber())) {
                throw new RuntimeException("Field has wrong number");
            }

            if (action.moves() < 0) {
                throw new RuntimeException("moves should always be positive");
            }
            final int signedMoves = action.moves() * (backward ? -1 : 1);

            int newFieldNumber = field.getFieldNumber() + signedMoves;
            final boolean backwardFinish = backward && (newFieldNumber < 0 || newFieldNumber >= field.getFieldNumber());
            final boolean forwardFinish = !backward && (newFieldNumber >= fields.size() || newFieldNumber <= field.getFieldNumber());
            if (backwardFinish || forwardFinish) {
                // camels crossed the finish line and are put onto the finish line
                for (Camel c : stackOfCamel.getCamels()) {
                    c.setField(null);
                }
                this.finishLineStack.putOnTop(stackOfCamel);

                playerTurnFinished();
                return;
            }
            Field newField = fields.get(newFieldNumber);
            SpectatorCard spectatorCard = newField.getSpectatorCard();
            if (spectatorCard != null) {
                final int signedMoveDirection = backward ? -1 : 1;
                if (spectatorCard.direction() == Direction.FORWARD) {
                    newFieldNumber += signedMoveDirection;
                } else {
                    newFieldNumber -= signedMoveDirection;
                }
                // (32) [...] The player who owns the corresponding spectator card receives a coin.
                spectatorCard.owner().addCoins(1);
            }
            newField = fields.get(newFieldNumber);
            for (Camel c : stackOfCamel.getCamels()) {
                c.setField(newField);
            }
            if (spectatorCard != null && spectatorCard.direction() == Direction.BACKWARD) {
                newField.getCamelStack().putBelow(stackOfCamel);
            } else {
                newField.getCamelStack().putOnTop(stackOfCamel);
            }
            currentPlayer().addCoins(1);
            playerTurnFinished();
        }
    }


    /**
     * Returns a list of the leading camels, in other words, the camels that are closest to the finish line
     *
     * @param camelNumber the number of camels that the list should contain, you can view it as the top1,top2,top3,etc..
     * @return the list with the leaders
     */
    private ArrayList<Camel> getLeaderList(int camelNumber) {
        ArrayList<Camel> leader = new ArrayList<>();
        //leader of the two is at index 0

        final int maxLeaderSize = camelNumber;

        if (isGameOver()) {
            for (int i = finishLineStack.getCamels().size() - 1; i >= 0 && leader.size() < maxLeaderSize; i--) {
                Camel camel = finishLineStack.getCamels().get(i);
                if (camel.getDirection() == Direction.FORWARD) {
                    leader.add(camel);
                }
            }
        }
        for (int i = fields.size() - 1; i >= 0 && leader.size() < maxLeaderSize; i--) {
            CamelStack currentStack = fields.get(i).getCamelStack();
            //camelstack of the current field

            if (currentStack == null) {
                continue;
            }
            List<Camel> camelList = currentStack.getCamels();
            //list of the camels of the current stack

            for (int k = camelList.size() - 1; k >= 0 && leader.size() < maxLeaderSize; k--) {
                Camel camel = camelList.get(k);
                if (camel.getDirection() == Direction.FORWARD) {
                    leader.add(camel);
                }
            }

        }
        return leader;
    }


    /**
     * Used to identify the last placed forward running camel
     *
     * @return the last placed camel as a Camel Object
     */
    private Camel getLoserCamel() {
        Camel loser = null;

        for (int i = 0; i < fields.size() && loser == null; i++) {
            CamelStack currentStack = fields.get(i).getCamelStack();
            //camelstack of the current field

            if (currentStack == null || currentStack.isEmpty()) {
                continue;
            }
            for (Camel camel : currentStack.getCamels()) {
                if (camel.getDirection() == Direction.FORWARD) {
                    loser = camel;
                    break;
                }
            }
        }
        if (loser == null) {
            // all forward running camels are on the finish line
            for (Camel camel : this.finishLineStack.getCamels()) {
                if (camel.getDirection() == Direction.FORWARD) {
                    loser = camel;
                    break;
                }
            }
        }
        if (loser == null) {
            throw new RuntimeException("Unexpected: No loser camel");
        }
        return loser;
    }


    /**
     * is used when a lap is over. Identifies the 2 leading camels and then iterates over the betting slips
     * of every player. Calculates the Coins a player gets for the lap and adds/subtracts them to their current value.
     */
    private void evaluateLap() {
        ArrayList<Camel> leader = getLeaderList(2);

        for (Player player : players.values()) {
            int coins = 0;
            for (BettingSlip bettingSlip : player.getBettingSlips()) {
                if (bettingSlip.camel() == leader.get(0)) {
                    coins += bettingSlip.value();
                } else if (bettingSlip.camel() == leader.get(1)) {
                    coins += 1;
                } else {
                    coins -= 1;
                }
            }
            if (coins < 0) {
                player.subtractCoins(coins);
            } else {
                player.addCoins(coins);
            }
        }
    }


    /**
     * for adding/subtracting coins based on a finishCard Stack
     *
     * @param finishCardStack a list of finishCards, can be the winner or loser one
     * @param camel           the camel that is first or last placed, to compare it with the camel on the finish Card
     */
    private void evaluateFinishCardStack(ArrayList<FinishCard> finishCardStack, Camel camel) {
        int counter = 0;

        for (FinishCard currentCard : finishCardStack) {
            Player currentPlayer = currentCard.player();
            if (currentCard.camel() == camel) {
                if (counter == 0) {
                    currentPlayer.addCoins(8);
                    counter++;
                } else if (counter == 1) {
                    currentPlayer.addCoins(5);
                    counter++;
                } else if (counter == 2) {
                    currentPlayer.addCoins(3);
                    counter++;
                } else {
                    currentPlayer.addCoins(1);
                }
            } else {
                currentPlayer.subtractCoins(1);
            }
        }
    }


    /**
     * does one last Lap Evaluation and then adds/subtracts the Coins to the players based on the FinishCard Stacks
     */
    private void evaluateGame() {
        evaluateLap();

        Camel loser = getLoserCamel();
        Camel winner = getLeaderList(1).getFirst();

        evaluateFinishCardStack(winnerFinishCardsStack, winner);
        evaluateFinishCardStack(loserFinishCardsStack, loser);
    }

    /**
     * Check if Fields Empty for SpectatorCard
     */
    private boolean isFreeForSpectatorCard(Field field) {
        if (field.getFieldNumber() < 0 || field.getFieldNumber() >= fields.size()) {
            throw new IllegalArgumentException("Invalid field index.");
        }

        // No Spectator Card in start Field
        if (field.getFieldNumber() == 0) {
            return false;
        }

        // Current Field of SpectatorCard and check that no Camel is on the Field
        if (field.hasSpectatorCard() || !field.getCamelStack().getCamels().isEmpty()) {
            return false;
        }

        // PreviousField
        int indexOfPreviousField = field.getFieldNumber() - 1;
        // indexOfPreviousField >= 0, because fieldIndex != 0.


        Field previousField = fields.get(indexOfPreviousField);
        if (previousField.hasSpectatorCard()) {
            return false;
        }

        // Next Field
        if (field.getFieldNumber() < fields.size() - 1) {
            Field nextField = fields.get(field.getFieldNumber() + 1);
            return !nextField.hasSpectatorCard();
        }

        return true;
    }


    /**
     * puts a spectator card on a chosen field
     *
     * @param playerId  which player plays the card
     * @param fieldId   The ID of the field, on which the card should be placed
     * @param direction in which direction should the card place the camel, when it lands on it
     * @throws IllegalMoveException gets thrown when the player already placed his card, or a card is not allowed to be
     *                              placed on the chosen field
     */
    public void playSpectatorCard(final int playerId, final int fieldId, final Direction direction) {
        try (var lock = closableLock.acquireLock()) {
            preparePlayerAction(playerId);

            Field field = null;
            final var currentPlayer = currentPlayer();
            try {
                field = fields.get(fieldId);
            } catch (IndexOutOfBoundsException e) {
                handleIllegalMoveAndThrow(currentPlayer, "No field with Id: " + fieldId);
            }

            if (currentPlayer.isSpectatorCardUsed()) {
                handleIllegalMoveAndThrow(currentPlayer, "Player " + playerId + " has no more spectator cards");
            }
            if (!isFreeForSpectatorCard(field)) {
                handleIllegalMoveAndThrow(currentPlayer, "Player " + playerId + " can't place a card on this field");
            }
            currentPlayer.setSpectatorCardUsed(true);
            field.setSpectatorCard(new SpectatorCard(currentPlayer, direction));
            playerTurnFinished();
        }
    }


    /**
     * A player can draw a bettingSlip from a specific Camel
     *
     * @param playerId which player draws the card
     * @param camelId  on which camel is the player betting / From which camel is the slip drawn
     * @throws IllegalMoveException gets thrown when the BettingSlipStack is already empty
     */
    public void drawBettingSlip(final int playerId, final int camelId) {
        try (var lock = closableLock.acquireLock()) {
            preparePlayerAction(playerId);
            final var camel = getForwardCamel(camelId);

            try {
                currentPlayer().addBettingSlip(camel.drawBettingSlip());
            } catch (NoSuchElementException ex) {
                handleIllegalMoveAndThrow(currentPlayer(), "No betting slips for camel: " + camel.getId() + ", player: " + currentPlayer().getId());
            }
            playerTurnFinished();
        }
    }


    /**
     * A player can bet on a camel to loose or win a game
     *
     * @param playerId    which player is playing a card
     * @param camelId     on which camel is the player betting
     * @param betOnWinner true when player is betting on a winner, false for a loser
     * @throws IllegalMoveException gets thrown when the player chooses a camel he already bet on
     */
    public void playFinishCard(int playerId, int camelId, boolean betOnWinner) {
        try (var lock = closableLock.acquireLock()) {
            preparePlayerAction(playerId);
            var camel = getForwardCamel(camelId);
            var currentPlayer = currentPlayer();
            if (currentPlayer.hasFinishCardForCamel(camel) && betOnWinner) {
                winnerFinishCardsStack.add(new FinishCard(currentPlayer, camel));
            } else if (currentPlayer.hasFinishCardForCamel(camel)) {
                loserFinishCardsStack.add(new FinishCard(currentPlayer, camel));
            } else {
                handleIllegalMoveAndThrow(currentPlayer, "Finish card was already played for camel " + camelId);
            }
            currentPlayer.removeFinishCard(camel);
            playerTurnFinished();
        }
    }

    /**
     * Gets a forward-camel with the corresponding ID
     *
     * @param camelId the ID of the camel
     * @return corresponding forward-running {@link Camel} object
     * @throws IllegalMoveException if camel doesn't exists
     */
    private Camel getForwardCamel(final int camelId) {
        if (camelId == -1 | camelId == -2) {
            handleIllegalMoveAndThrow(currentPlayer(), "Backwards-running is Camel not allowed");
        }
        if (!camels.containsCamel(camelId)) {
            handleIllegalMoveAndThrow(currentPlayer(), "Camel " + camelId + " does not exist");
        }
        return camels.getCamel(camelId);
    }

    /**
     * Returns the leaderboard
     *
     * @return leaderboard
     */
    public List<Player> getLeaderboard() {
        return leaderboard;
    }

    /**
     * Creates the leaderboard by using the provided player ranking order
     *
     * @param playerRankings the palyer ranking order
     */
    private void createLeaderboardByRanking(List<Integer> playerRankings) {
        for (var playerId : playerRankings) {
            if (!players.containsKey(playerId)) {
                throw new IllegalStateException("Player " + playerId + " is not in the game.");
            }

            leaderboard.add(players.get(playerId));
        }
    }

    /**
     * Creates the leaderboard by amount of coins descending
     */
    private void createLeaderboardByCoins() {
        leaderboard.addAll(players.values());
        leaderboard.sort(Comparator.comparing(Player::getCoins).reversed());
    }

    public int getId() {
        return id;
    }

    public Set<Integer> getParticipantIds() {
        return this.participants.keySet();
    }

    public Set<Integer> getObserverIds() {
        return this.observers.keySet();
    }

    /**
     * Checks whether the maximal player count for this game is reached
     *
     * @return true if the game is full
     */
    public boolean isFull() {
        return players.size() >= config.getMaxPlayerCount();
    }

    /**
     * Joins a game as a player
     *
     * @param clientId the client to join
     * @param name     the name of the player
     */
    public void joinAsPlayer(final int clientId, final String name) {
        try (var lock = closableLock.acquireLock()) {
            if (!gamePhase.equals(CREATED)) {
                throw new DomainException("Can't join a running game as player");
            }

            checkIfAlreadyJoined(clientId);

            if (name.length() > 20 || name.isEmpty()) {
                throw new DomainException("Name must not be longer than 20 characters and not empty");
            }
            if (isFull()) {
                throw new DomainException("Cannot join game, because game is full");
            }
            if (!CREATED.equals(gamePhase)) {
                throw new DomainException("Cannot join game, because current game phase isn't CREATED");
            }

            var player = new Player(clientId, name);
            players.put(player.getId(), player);
            participants.put(player.getId(), player);
        }
    }

    /**
     * Checks if a participant already joined the game
     *
     * @param clientId the client to check
     * @throws DomainException when participant already joined the game
     */
    private void checkIfAlreadyJoined(final int clientId) {
        var client = participants.get(clientId);
        if (client != null) {
            throw new DomainException("Client " + clientId + " has already joined the game");
        }
    }

    /**
     * Joins a client as observer for the game
     *
     * @param clientId the client to join
     */
    public void joinAsObserver(final int clientId) {
        try (var lock = closableLock.acquireLock()) {
            checkIfAlreadyJoined(clientId);

            var observer = new Observer(clientId);
            observers.put(observer.getId(), observer);
            participants.put(observer.getId(), observer);
        }
    }

    /**
     * Starts the visualization phase and visualization timer
     */
    private void startVisualization() {
        gamePhase = VISUALIZING;
        startVisualizationTimer();
    }

    /**
     * Starts the visualization timer
     */
    private void startVisualizationTimer() {
        startVisualizationTimerFor(config.getVisualizationTime());
    }

    private void startVisualizationTimerFor(int ms) {
        visualizationTimerTask = createTimerTask(() -> {
            visualizationFinished();
            return true;
        }, VISUALIZATION_TIME_OVER);
        startTimer(visualizationTimerTask, ms);
    }

    /**
     * @return returns the current player
     */
    public Player currentPlayer() {
        return this.playersQueue.element();
    }

    /**
     * @return returns the name of the game
     */
    public String getName() {
        return name;
    }

    /**
     * Removes a player or observer from the game
     *
     * @param clientId the client to remove
     */
    public void removeParticipant(final int clientId) {
        try (var lock = closableLock.acquireLock()) {
            var participant = participants.remove(clientId);
            if (participant == null) {
                throw new DomainException("Client " + clientId + " is not a participant of the game");
            }

            if (players.containsKey(clientId)) {
                removePlayer(players.get(clientId));
            } else {
                observers.remove(clientId);
            }

            if (gamePhase.equals(VISUALIZING)) {
                // check if visualization is now finished without the participant
                evaluateVisualization();
            }
        }
    }

    /**
     * Removes a player from the game
     *
     * @param player the player to remove
     */
    private void removePlayer(final Player player) {
        if (gamePhase.equals(CREATED)) {
            players.remove(player.getId());
            playersQueue.remove(player);
            return;
        }


        player.setState(Player.State.DISCONNECTED);
        if (gamePhase != FINISHED) {
            if (allPlayersDisconnectedOrMustForfeitGame()) {
                finish(FinishReason.NO_PLAYER_LEFT);
                return;
            }
            if (currentPlayer() == player) {
                this.thinkingTimerTask.cancel();
                playerTurnFinished();
            }
        }
    }

    /**
     * @return returns true when all players are in the state disconnected or game forfeit
     */
    private boolean allPlayersDisconnectedOrMustForfeitGame() {
        return players.values().stream()
            .filter(p -> p.getState()
                .equals(Player.State.GAME_FORFEIT) || p.getState().equals(DISCONNECTED))
            .count() >= players.size();
    }


    /**
     * @return returns true when no player is in the state playing anymore, but at least one must forfeit stage
     */
    private boolean noPlayerIsPlayingAndSomeMustForfeitStage() {
        return noPlayerIsPlaying() && players.values().stream()
            .anyMatch(p -> p.getState()
                .equals(CURRENT_STAGE_FORFEIT));
    }

    /**
     * @return return true if no player is in the state playing
     */
    private boolean noPlayerIsPlaying() {
        return players.values().stream()
            .allMatch(player -> player.getState() != Player.State.PLAYING);
    }

    /**
     * Gets players in their turn order. If the game isn't started yet,
     * the player order isn't defined yet and will change after start.
     *
     * @return players in turn order
     */
    public List<Player> getPlayers() {
        if (CREATED == gamePhase) {
            return this.players.values().stream()
                .toList();
        }

        return this.playersQueue.stream()
            .toList();
    }

    /**
     * @return returns true if game is canncelled while beeing in game phase created
     */
    public boolean isCancelledInCreationGamePhase() {
        return cancelledInCreationGamePhase;
    }
}
