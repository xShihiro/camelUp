package cameldown.camelup.client.player.model;

import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.IntegerBinding;
import javafx.beans.binding.NumberBinding;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import cameldown.camelup.client.player.model.enums.GamePhase;
import cameldown.camelup.client.player.model.jsoninput.gamestate.FinalBet;
import cameldown.camelup.client.player.model.jsoninput.gamestate.FinalBets;
import cameldown.camelup.client.player.model.jsoninput.gamestate.RolledDice;

import java.util.LinkedHashMap;
import java.util.Map;

public class Game{
    public final int id;
    public final String lobbyName;
    public final int maxNumberOfPlayers;
    public final int maxGameDuration;
    public final int maxStages;
    public int numberOfBettingcards;
    private final IntegerBinding amountOfPlayers;
    private IntegerProperty turns = new SimpleIntegerProperty();
    public ObservableList<GamePlayer> results = FXCollections.observableArrayList((GamePlayer intProp) -> new Observable[]{intProp.getCoinAmountProperty()});
    public ObservableList<Camel> camels = FXCollections.observableArrayList((Camel camel) -> new Observable[]{camel.getFieldIDProperty(), camel.getCamelHerdIDProperty()});
    public ObservableList<Dice> dice = FXCollections.observableArrayList();
    public ObservableList<String> endBetWinner = FXCollections.observableArrayList();
    public ObservableList<String> endBetLoser = FXCollections.observableArrayList();
    public ObservableList<GameField> gameFields = FXCollections.observableArrayList((GameField gamefield) -> new Observable[]{gamefield.isPlateletSetProperty()});
    private ObjectProperty<GamePhase> status = new SimpleObjectProperty<>();
    private StringProperty germanTranslationState = new SimpleStringProperty();
    private IntegerProperty reflectionPeriod = new SimpleIntegerProperty();
    private IntegerProperty playTimeRemaining = new SimpleIntegerProperty();
    private Map<Integer, Camel> camelMap = new LinkedHashMap<>();
    private final BooleanProperty bettingSlipsUpdated = new SimpleBooleanProperty(false);
    private final BooleanProperty itsMyTurn = new SimpleBooleanProperty(false);
    private final BooleanProperty joinedAsPlayer = new SimpleBooleanProperty(true);

    public Game(int gameId, String lobbyName, GamePhase gameStatus, int maxNumberOfPlayers, int fieldAmount, int maxGameDuration, int maxStages, int reflectionPeriod) {
        this.id = gameId;
        this.lobbyName = lobbyName;
        this.maxNumberOfPlayers = maxNumberOfPlayers;
        this.maxGameDuration = maxGameDuration;
        this.maxStages = maxStages;
        this.setReflectionPeriod(reflectionPeriod);
        this.setStatus(gameStatus);

        for (int i = 0; i < fieldAmount; i++) {
            this.gameFields.add(new GameField(i, this));
        }

        this.endBetWinner.add("Keine\nEndwetten");
        this.endBetLoser.add("Keine\nEndwetten");
        amountOfPlayers = Bindings.size(results);
    }

    public int getReflectionPeriod() {
        return reflectionPeriod.get();
    }

    public void setBettingSlipsUpdated(boolean bettingSlipsUpdated) {
        this.bettingSlipsUpdated.set(bettingSlipsUpdated);
    }

    public BooleanProperty bettingSlipsUpdatedProperty() {
        return bettingSlipsUpdated;
    }

    public void setReflectionPeriod(int reflectionPeriod) {
        this.reflectionPeriod.setValue(reflectionPeriod);
    }

    public IntegerProperty reflectionPeriodProperty() {
        return reflectionPeriod;
    }

    public NumberBinding reflectionPeriodSeconds() {
        return reflectionPeriodProperty().divide(1000);
    }

    // Getters and setters for status
    public GamePhase getStatus() {
        return status.get();
    }

    public void setStatus(GamePhase status) {
        this.status.set(status);
        this.germanTranslationState.setValue(status.getGermanTranslation());
    }

    public ObjectProperty<GamePhase> getStateProperty() {
        return status;
    }

    public StringProperty getGermanTranslationStateProperty() {
        return germanTranslationState;
    }

    // Methods for interacting with players
    public IntegerBinding getCurrentNumberOfPlayers() {
        return amountOfPlayers;
    }

    public GamePlayer getPlayer(int playerId) {
        for (GamePlayer player : results) {
            if (player.getPlayerId() == playerId) {
                return player;
            }
        }
        return null;
    }

    public String getLobbyName() {
        return lobbyName;
    }

    // Methods for interacting with camels
    public void addCamel(Camel camel) {
        camels.add(camel);
        camelMap.put(camel.camelId, camel);
    }

    public void removeCamel(int camelId) {
        Camel camel = camelMap.remove(camelId);
        if (camel != null) {
            camels.remove(camel);
        }
    }

    public Camel getCamel(int camelId) {
        return camelMap.getOrDefault(camelId, null);
    }

    public ObservableList<Dice> getDice() {
        return FXCollections.unmodifiableObservableList(dice);
    }

    public void addDice(Dice dice) {
        this.dice.add(dice);
    }

    public void clearDice() {
        this.dice.clear();
    }


    // Methods for interacting with fields
    public GameField getFieldById(int fieldId) {
        if (fieldId >= 0 && fieldId < gameFields.size()) {
            return gameFields.get(fieldId);
        }
        return gameFields.get(0);
    }

    public int getFieldAmount() {
        return gameFields.size();
    }

    public void setEndBetsFromFinalBets(FinalBets finalBets) {
        // Update winners
        if (finalBets.getFirstCamel() != null) {
            ObservableList<String> winners = FXCollections.observableArrayList();
            for (FinalBet finalBetFirstCamel : finalBets.getFirstCamel()) {
                if (finalBetFirstCamel != null) {
                    winners.add(getPlayer(finalBetFirstCamel.getPlayerId()).getPlayerName());
                }
            }
            setEndBetWinner(winners);
        }

        // Update losers
        if (finalBets.getLastCamel() != null) {
            ObservableList<String> losers = FXCollections.observableArrayList();
            for (FinalBet finalBetLastCamel : finalBets.getLastCamel()) {
                if (finalBetLastCamel != null) {
                    losers.add(getPlayer(finalBetLastCamel.getPlayerId()).getPlayerName());
                }
            }
            setEndBetLoser(losers);
        }
    }

    public void setRolledDiceInput(RolledDice[] rolledDiceInput) {
        clearDice();
        for (RolledDice rolledDice : rolledDiceInput) {
            Dice dice = new Dice(rolledDice.getCamelID(), rolledDice.getNumber());
            dice.setRelatedCamel(getCamel(rolledDice.getCamelID()));
            addDice(dice);
        }
    }

    public ObservableList<String> getEndBetWinner() {
        return endBetWinner;
    }

    // Methods for betting outcomes
    public void setEndBetWinner(ObservableList<String> winners) {
        endBetWinner.setAll(winners);
    }

    public ObservableList<String> getEndBetLoser() {
        return endBetLoser;
    }

    public void setEndBetLoser(ObservableList<String> losers) {
        endBetLoser.setAll(losers);
    }

    // Utility methods
    public int getCamelAmount() {
        return camels.size();
    }

    public int getId() {
        return id;
    }

    public Number getTurns() {
        return turns.get();
    }

    public IntegerProperty turnsProperty() {
        return turns;
    }

    public void setTurns(int turns) {
        this.turns.setValue(turns);
    }

    public int getPlayTimeRemaining() {
        return playTimeRemaining.get();
    }

    public IntegerProperty playTimeRemainingProperty() {
        return playTimeRemaining;
    }

    public void setPlayTimeRemaining(int playTimeRemaining) {
        this.playTimeRemaining.set(playTimeRemaining);
    }

    public NumberBinding playTimeRemainingSeconds() {
        return playTimeRemaining.divide(1000);
    }

    public int getNumberOfBettingcards() {
        return numberOfBettingcards;
    }

    public void setNumberOfBettingcards(int numberOfBettingcards){
        this.numberOfBettingcards = numberOfBettingcards;
    }

    public void setItsMyTurn(boolean itsMyTurn) {
        this.itsMyTurn.setValue(itsMyTurn);
    }

    public BooleanProperty itsMyTurnProperty() {
        return itsMyTurn;
    }

    public void setJoinedAsPlayer(boolean joinedAsPlayer) {
        this.joinedAsPlayer.setValue(joinedAsPlayer);
    }

    public BooleanProperty joinedAsPlayerProperty() {
        return joinedAsPlayer;
    }
}
