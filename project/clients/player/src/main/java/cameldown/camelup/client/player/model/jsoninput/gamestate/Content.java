package cameldown.camelup.client.player.model.jsoninput.gamestate;

import com.google.gson.annotations.SerializedName;

public class Content{
    @SerializedName("gamePhase")
    private String gamePhase;
    @SerializedName("boardSpaces")
    private BoardSpace[] boardSpaces;
    @SerializedName("gameConfig")
    private GameConfig gameConfig;
    @SerializedName("rolledDice")
    private RolledDice[] rolledDice;
    @SerializedName("bettingCards")
    private BettingCards[] bettingCards;
    @SerializedName("players")
    private Player[] players;

    @SerializedName("turns")
    private int rounds;

    @SerializedName("gameDuration")
    private int gameDuration;
    @SerializedName("moveTimeRemaining")
    private int moveTimeRemaining;
    @SerializedName("finalBets")
    private FinalBets finalBets;

    public String getGamePhase() {
        return gamePhase;
    }

    public void setGamePhase(String value) {
        this.gamePhase = value;
    }

    public BoardSpace[] getBoardSpaces() {
        return boardSpaces;
    }

    public void setBoardSpaces(BoardSpace[] value) {
        this.boardSpaces = value;
    }

    public GameConfig getGameConfig() {
        return gameConfig;
    }

    public void setGameConfig(GameConfig value) {
        this.gameConfig = value;
    }

    public RolledDice[] getRolledDice() {
        return rolledDice;
    }

    public void setRolledDice(RolledDice[] value) {
        this.rolledDice = value;
    }

    public BettingCards[] getBettingCards() {
        return bettingCards;
    }

    public void setBettingCards(BettingCards[] value) {
        this.bettingCards = value;
    }

    public Player[] getPlayers() {
        return players;
    }

    public void setPlayers(Player[] value) {
        this.players = value;
    }

    public int getRounds() {
        return rounds;
    }

    public void setRounds(int value) {
        this.rounds = value;
    }

    public int getGameDuration() {
        return gameDuration;
    }

    public void setGameDuration(int value) {
        this.gameDuration = value;
    }

    public int getMoveTimeRemaining() {
        return moveTimeRemaining;
    }

    public void setMoveTimeRemaining(int value) {
        this.moveTimeRemaining = value;
    }

    public FinalBets getFinalBets() {
        return finalBets;
    }

    public void setFinalBets(FinalBets value) {
        this.finalBets = value;
    }
}

