package cameldown.camelup.client.player.controller;

import cameldown.camelup.client.player.model.*;
import cameldown.camelup.client.player.model.jsoninput.gamestate.*;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import cameldown.camelup.client.player.model.enums.GamePhase;
import cameldown.camelup.client.player.model.enums.MovingDirection;
import cameldown.camelup.client.player.model.enums.PlateletsMovingSpaces;
import cameldown.camelup.client.player.model.enums.PlayerState;
import cameldown.camelup.client.player.model.jsoninput.gameend.ContentGameEnd;
import cameldown.camelup.client.player.model.jsoninput.lobbylist.ContentLobbyList;
import cameldown.camelup.client.player.model.jsoninput.lobbylist.LobbyInput;
import cameldown.camelup.client.player.model.jsoninput.recentgames.ContentRecentGames;
import cameldown.camelup.client.player.network.NetworkService;
import cameldown.camelup.client.player.network.packet.Packet;
import cameldown.camelup.client.player.network.packet.PacketFactory;
import cameldown.camelup.client.player.view.gamefield.GameView;

import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The GameController manages the games state and interaction between the UI and the network (logic) service.
 * <p>
 * It handles updates from the server, processes different game phases, and manages the transition
 * between the lobby and the game screens.
 */
public class GameController{
    private static GameController instance;
    private final Stage primaryStage;
    private final Lobby lobbyModel;
    private final ExecutorService executor;
    private Game currentGame;
    private NetworkService networkService;
    private Timeline activeCountdown;
    private Timeline activeCountdownDuration;
    private GameView gameView;

    /**
     * Constructs a GameController with the specified primary stage and lobby model.
     *
     * @param primaryStage The primary stage of the application.
     * @param lobbyModel   The lobby model containing lobby data.
     */
    private GameController(Stage primaryStage, Lobby lobbyModel) {
        this.primaryStage = primaryStage;
        this.lobbyModel = lobbyModel;
        this.networkService = NetworkService.getInstance();
        executor = Executors.newSingleThreadExecutor();
    }

    public static synchronized GameController getInstance(Stage primaryStage, Lobby lobbyModel) {
        if (instance == null) {
            instance = new GameController(primaryStage, lobbyModel);
        }
        return instance;
    }

    public static synchronized GameController getInstance() {
        if (instance == null) {
            throw new IllegalStateException("GameController wurde noch nicht initialisiert.");
        }
        return instance;
    }

    /**
     * Sends a JSON packet indicating that a move has been visualized.
     * <p>
     *
     */
    private void sendMoveVisualized() {
        try {
            networkService.sendJSONPacket(PacketFactory.createMoveVisualizedPacket());
            System.out.println("Visualization finished packet sent...");
        } catch (IOException e) {
            System.err.println("Fehler beim Senden des Pakete: " + e.getMessage());
        }
    }

    /**
     * Sends a JSON packet initiating a dice roll as current move.
     */
    private void sendRollDice() {
        try {
            networkService.sendJSONPacket(PacketFactory.createRollDicePacket());
            System.out.println("RollDice finished packet sent...");
        } catch (IOException e) {
            System.err.println("Fehler beim Senden des Pakete: " + e.getMessage());
        }
    }

    /**
     * Sends a JSON packet initiating a dice roll as current move.
     *
     * @param camelId The ID of the camel to bet on.
     */
    private void sendStageBet(int camelId) {
        try {
            networkService.sendJSONPacket(PacketFactory.createStageBetPacket(camelId));
            System.out.println("StageBet finished packet sent...");
        } catch (IOException e) {
            System.err.println("Fehler beim Senden des Pakete: " + e.getMessage());
        }
    }

    /**
     * Sends a JSON packet initiating a dice roll as current move.
     *
     * @param isFirst If betting on the first or last camel. (true -> betting on winner; false -> betting on loser).
     * @param camelId The ID of the camel to bet on.
     */
    private void sendFinalBet(boolean isFirst, int camelId) {
        try {
            networkService.sendJSONPacket(PacketFactory.createFinalBetPacket(isFirst, camelId));
            System.out.println("FinalBet finished packet sent...");
        } catch (IOException e) {
            System.err.println("Fehler beim Senden des Pakete: " + e.getMessage());
        }
    }

    /**
     * Sends a JSON packet initiating a dice roll as current move.
     *
     * @param spaceId The ID of the space to put the card on.
     * @param movingDirection The direction to send the camel that lands on the card (MovingDirection.FORWARD -> +1; MovingDirection.BACKWARD -> -1).
     */
    private void sendPlacePlayerCard(int spaceId, MovingDirection movingDirection) {
        try {
            networkService.sendJSONPacket(PacketFactory.createPlacePlayerCardPacket(spaceId, movingDirection));
            System.out.println("PlacePlayerCard finished packet sent...");
        } catch (IOException e) {
            System.err.println("Fehler beim Senden des Pakete: " + e.getMessage());
        }
    }

    private void sendLeftLobbyPacket() {
        try {
            networkService.sendJSONPacket(PacketFactory.createJoinLobbyPacket(-1, false));
            System.out.println("Lobby leave packet sent...");
        } catch (IOException e) {
            System.err.println("Fehler beim Senden des Pakete: " + e.getMessage());
        }
    }

    /**
     * Navigates the user back to the lobby screen.
     */
    public void returnToLobby() {
        System.out.println("Spiel verlassen...");
        sendLeftLobbyPacket();
        stopActiveCountdown();
        stopActiveCountdownDuration();
        if (gameView != null) {
            gameView.dispose();
            gameView = null;
        }
        primaryStage.setScene(null);
        instance.setCurrentGame(null);
        instance.dispose();
        System.out.println("GameView dereferenced");
        ServerConnectController serverConnectController = ServerConnectController.getInstance(primaryStage);
        serverConnectController.refreshLobbyDataAndSwitch(lobbyModel);

    }

    /**
     * Rolls the dice.
     */
    public void rollDice() {
        System.out.println("Würfeln...");
        sendRollDice();
    }

    /**
     * Bet on a camel for the current round.
     *
     * @param camelId The camel to bet on.
     */
    public void betStage(int camelId) {
        System.out.println("Auf Etappe wetten...");
        sendStageBet(camelId);
    }

    /**
     * Bet on a camel for the entire game.
     *
     * @param isFirst If betting on the first or last camel. (true -> betting on winner; false -> betting on loser).
     * @param camelId The camel to bet on.
     */
    public void betFinal(boolean isFirst, int camelId) {
        System.out.println("Auf End wetten...");
        sendFinalBet(isFirst, camelId);
    }

    /**
     * Place a player card.
     *
     * @param spaceId The space to put the card on.
     * @param movingDirection The direction to send the camel that lands on the card (MovingDirection.FORWARD -> +1; MovingDirection.BACKWARD -> -1).
     */
    public void placePlayerCard(int spaceId, MovingDirection movingDirection) {
        System.out.println("Zuschauerplättchen setzen...");
        sendPlacePlayerCard(spaceId, movingDirection);
    }

    public void dispose() {
        gameView = null;
        activeCountdown = null;
        activeCountdownDuration = null;
        currentGame = null;
        System.out.println("GameController disposed");
    }

    public void setActiveCountdown(Timeline countdown) {
        if (activeCountdown != null) {
            activeCountdown.stop();
        }
        activeCountdown = countdown;
    }

    public void stopActiveCountdown() {
        if (activeCountdown != null) {
            activeCountdown.stop();
            activeCountdown = null;
        }
    }

    public void setActiveCountdownDuration(Timeline countdown) {
        if (activeCountdownDuration != null) {
            activeCountdownDuration.stop();
        }
        activeCountdownDuration = countdown;
    }

    public void stopActiveCountdownDuration() {
        if (activeCountdownDuration != null) {
            activeCountdownDuration.stop();
            activeCountdownDuration = null;
        }
    }

    public void setGameView(GameView gameView) {
        this.gameView = gameView;
    }

    public GameView getGameView() {
        return gameView;
    }

    /**
     * Sets the current game being played.
     *
     * @param game The Game object to set as the current game.
     */
    public void setCurrentGame(Game game) {
        this.currentGame = game;
    }

    /**
     * Sends a join packet asynchronously to the server.
     *
     * @param game The current game instance.
     * @param joinAsPlayer If joining the lobby as active player or (passive) observer/spectator.
     */
    public void sendJoinGamePacket(Game game, boolean joinAsPlayer) {
        executor.submit(() -> {
            try {
                // Create and send package
                Packet joinPacket = PacketFactory.createJoinLobbyPacket(game.getId(), joinAsPlayer);
                networkService.sendJSONPacket(joinPacket);

                System.out.println("Join-Paket erfolgreich gesendet für Spiel-ID: " + game.getId());
            } catch (Exception e) {
                System.err.println("Fehler beim Senden des Join-Pakets: " + e.getMessage());
            }
        });
    }

    public void stopRequests() {
        ServerConnectController serverConnectController = ServerConnectController.getInstance(primaryStage);
        if (serverConnectController != null) {
            serverConnectController.stopPeriodicRequest();
        } else {
            System.err.println("ServerConnectController ist noch nicht initialisiert!");
        }
    }

    /**
     * Updates the lobby list input with new lobby data.
     *
     * @param contentLobbyList ContentLobbyList object containing new lobby data.
     */
    public void setLobbyListInput(ContentLobbyList contentLobbyList) {
        if (contentLobbyList == null) return;

        updateLobbyList(contentLobbyList.getLobbies());
    }

    /**
     * Updates the lobby list with an array of LobbyInput objects.
     *
     * @param lobbyInputs an array of LobbyInput objects containing lobby data.
     */
    private void updateLobbyList(LobbyInput[] lobbyInputs) {
        for (LobbyInput input : lobbyInputs) {
            addNewGame(input);
            updateLobbyInput(input);
        }
    }

    /**
     * Adds a new game to the lobby model if it doesn't already exist.
     *
     * @param input LobbyInput object containing data for the new game.
     */
    private void addNewGame(LobbyInput input) {
        Game game = lobbyModel.findGameById(input.getLobbyID());
        if (game == null) {
            GamePhase gameStatus = GamePhase.fromString(input.getGameState().getGamePhase());
            int maxNumberOfPlayers = input.getGameState().getGameConfig().getPlayerCount();
            int fieldAmount = input.getGameState().getGameConfig().getNumberOfSpaces();
            int maxGameDuration = input.getGameState().getGameConfig().getMaxGameDuration();
            int maxStages = input.getGameState().getGameConfig().getMaxTurns();
            int reflectionPeriod = input.getGameState().getGameConfig().getThinkingTime();
            game = new Game(input.getLobbyID(), input.getName(), gameStatus, maxNumberOfPlayers, fieldAmount, maxGameDuration, maxStages, reflectionPeriod);
            game.setNumberOfBettingcards(input.getGameState().getGameConfig().getNumberOfBettingCards());
            lobbyModel.games.add(game);
            System.out.println("Neues Spiel hinzugefügt: " + game.getLobbyName());
        }
    }

    /**
     * Updates a specific lobby with new lobby input data.
     *
     * @param lobbyInput LobbyInput object containing updated data for the lobby.
     */
    private void updateLobbyInput(LobbyInput lobbyInput) {
        Game game = lobbyModel.findGameById(lobbyInput.getLobbyID());
        this.setCurrentGame(game);
        setGameState(lobbyInput.getGameState());
    }

    /**
     * Sets the game end input data and updates the leaderboard.
     *
     * @param contentGameEnd ContentGameEnd object containing game end data.
     */
    public void setGameEndInput(ContentGameEnd contentGameEnd) {
        addNewGame(contentGameEnd.getLobbyInput());
        updateLobbyInput(contentGameEnd.getLobbyInput());
        updateLeaderboard(contentGameEnd.getLeaderboard());
    }

    /**
     * Updates the leaderboard with new leaderboard data.
     *
     * @param leaderboard an array of player IDs representing the leaderboard.
     */
    private void updateLeaderboard(int[] leaderboard) {
        for (int i = 0; i < leaderboard.length; i++) {
            int indexOfPlayer = currentGame.results.indexOf(currentGame.getPlayer(leaderboard[i]));
            GamePlayer gamePlayer = currentGame.results.remove(indexOfPlayer);
            currentGame.results.add(i, gamePlayer);
        }
    }

    /**
     * Sets the recent games input data and updates the lobby list.
     *
     * @param contentRecentGames a ContentRecentGames object containing recent games data.
     */
    public void setRecentGamesInput(ContentRecentGames contentRecentGames) {
        for (ContentGameEnd recentGame : contentRecentGames.getRecentGames()){
            setGameEndInput(recentGame);
        }
    }

    /**
     * Sets the game state input data and updates the current game accordingly.
     *
     * @param input a GameStateInput object containing game state data.
     */
    public void setGameState(Content input) {
        if (currentGame == null) return;
        currentGame.setBettingSlipsUpdated(false);
        final var gamePhase = GamePhase.fromString(input.getGamePhase());
        currentGame.setStatus(gamePhase);
        currentGame.setTurns(input.getRounds());
        currentGame.setItsMyTurn(isItMyTurn(input, gamePhase));
        updatePlayers(input.getPlayers());
        updateCamels(input.getGameConfig().getCamels());
        updateGameFields(input.getBoardSpaces());
        updateRolledDice(input.getRolledDice());
        updateBettingCards(input.getBettingCards());
        currentGame.setReflectionPeriod(input.getMoveTimeRemaining());
        currentGame.setPlayTimeRemaining(input.getGameDuration());
        updateEndBets(input.getFinalBets());
        if(currentGame.getStatus() == GamePhase.VISUALIZING) {
            sendMoveVisualized();
        }
    }

    /**
     * Calculates if the current player client has it's turn
     * @param input the content
     * @param gamePhase the current game phase
     * @return true, if the current client has it's turn
     */
    private static boolean isItMyTurn(final Content input, final GamePhase gamePhase) {
        if(input.getPlayers().length == 0) {
            return false;
        }
        return input.getPlayers()[0].getPlayerID() == Client.getInstance().getId() &&
            (gamePhase == GamePhase.PLAYING || gamePhase == GamePhase.VISUALIZING);
    }

    /**
     * Updates the players in the current game.
     *
     * @param players an array of Player objects containing player data.
     */
    private void updatePlayers(Player[] players) {
        for (Player player : players) {
            GamePlayer gamePlayer;
            if (currentGame.getPlayer(player.getPlayerID()) == null) {
                gamePlayer = new GamePlayer(player.getPlayerID(), 1, player.getName(), PlayerState.PLAYING);
                currentGame.results.add(gamePlayer);
            } else {
                gamePlayer = currentGame.getPlayer(player.getPlayerID());
            }
            gamePlayer.setPlayerState(PlayerState.fromString(player.getState()));
            gamePlayer.setCoinAmount(player.getMoney());
            gamePlayer.setIsCurrentPlayer(Arrays.asList(players).indexOf(player) == 0); // Assume first player is the current player
            if (player.getBettingCards().length == 0){
                gamePlayer.clearPlayerBettingCards();
            }else {
                for (BettingCard bettingCard : player.getBettingCards()) {
                    PlayerBettingCards playerBettingCard = new PlayerBettingCards(bettingCard.getCamelID(), bettingCard.getWorth());
                    if (!gamePlayer.getPlayerBettingCards().contains(playerBettingCard)) {
                        gamePlayer.playerBettingCards.add(playerBettingCard);
                        currentGame.setBettingSlipsUpdated(true);
                    }
                }
            }
        }
    }

    public Lobby getLobbyModel() {
        return this.lobbyModel;
    }

    public Stage getPrimaryStage() {
        return this.primaryStage;
    }

    /**
     * Updates the camels in the current game based on input data.
     *
     * @param camelsInput an array of CamelInput objects containing camel data.
     */
    private void updateCamels(CamelInput[] camelsInput) {
        int i = 0;
        for (CamelInput camelInput : camelsInput) {
            Camel camel;
            if (currentGame.getCamel(camelInput.getId()) == null) {
                String camelColor = camelInput.getColor();
                camel = new Camel(camelInput.getId(), camelColor, -1);
                camel.setFieldID(0);
                camel.setCamelHerdID(i + 1);
                currentGame.addCamel(camel);
            } else {
                camel = currentGame.getCamel(camelInput.getId());
            }
            i++;
        }
    }


    /**
     * Updates the fields in the current game.
     *
     * @param boardSpaces an array of BoardSpace objects containing field data.
     */
    private void updateGameFields(BoardSpace[] boardSpaces) {
        if (boardSpaces.length == 0 || boardSpaces == null ||Arrays.stream(boardSpaces).allMatch(Objects::isNull)) {
            currentGame.gameFields.stream().parallel().forEach(field -> {
                field.setCamels(new int[]{});
            });
            return;
        }

        for (BoardSpace boardSpace : boardSpaces) {
            GameField field;
            if (currentGame.getFieldById(boardSpace.getSpaceID()) == null) {
                field = new GameField(boardSpace.getSpaceID(), currentGame);
                currentGame.gameFields.add(field.getFieldID(), field);
            } else {
                if (boardSpace.getSpaceID() == currentGame.getFieldAmount()) {
                    if (boardSpace.getCamelIDS().length == 0) {
                        return;
                    } else {
                        field = currentGame.getFieldById(boardSpace.getSpaceID());
                        field.setCamels(boardSpace.getCamelIDS());
                        return;
                    }
                } else {
                    field = currentGame.getFieldById(boardSpace.getSpaceID());
                }
            }
            //TODO: fix camel setting
            field.setCamels(boardSpace.getCamelIDS());

            if (boardSpace.getPlayerCard() != null) {
                field.setPlatelet(new Platelet(PlateletsMovingSpaces.fromValue(boardSpace.getPlayerCard().getSpacesMoved())));
            } else {
                field.removePlatelet();
            }

        }
    }

    /**
     * Updates the dice in the current game.
     *
     * @param rolledDiceInput an array of RolledDice objects containing dice data.
     */
    public void updateRolledDice(RolledDice[] rolledDiceInput) {
        if (currentGame == null) return;
        currentGame.clearDice();
        for (RolledDice rolledDice : rolledDiceInput) {
            Dice dice = new Dice(rolledDice.getCamelID(), rolledDice.getNumber());
            dice.setRelatedCamel(currentGame.getCamel(rolledDice.getCamelID()));
            currentGame.addDice(dice);
        }
    }


    /**
     * Updates the betting cards in the current game.
     *
     * @param bettingCards an array of BettingCards objects containing betting data.
     */
    private void updateBettingCards(BettingCards[] bettingCards) {
        for (BettingCards bettingCardInGame : bettingCards) {
            var camel = currentGame.getCamel(bettingCardInGame.getCamelID());
            camel.setBettingSlipsCount(bettingCardInGame.getAmount());
        }
    }

    /**
     * Updates the end bet winners and losers in the current game.
     *
     * @param finalBets the FinalBets object containing winner and loser data.
     */
    public void updateEndBets(FinalBets finalBets) {
        if (currentGame == null) return;

        ObservableList<String> winners = FXCollections.observableArrayList();
        for (FinalBet finalBetFirstCamel : finalBets.getFirstCamel()) {
            if (finalBetFirstCamel != null) {
                winners.add(currentGame.getPlayer(finalBetFirstCamel.getPlayerId()).getPlayerName());
            }
        }
        currentGame.setEndBetWinner(winners);

        ObservableList<String> losers = FXCollections.observableArrayList();
        for (FinalBet finalBetLastCamel : finalBets.getLastCamel()) {
            if (finalBetLastCamel != null) {
                losers.add(currentGame.getPlayer(finalBetLastCamel.getPlayerId()).getPlayerName());
            }
        }
        currentGame.setEndBetLoser(losers);
    }
}
