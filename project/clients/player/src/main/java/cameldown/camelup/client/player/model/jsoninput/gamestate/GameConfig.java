package cameldown.camelup.client.player.model.jsoninput.gamestate;

import com.google.gson.annotations.SerializedName;

public class GameConfig{
    @SerializedName("playerCount")
    private int playerCount;
    @SerializedName("numberOfSpaces")
    private int numberOfSpaces;
    @SerializedName("camels")
    private CamelInput[] camels;
    @SerializedName("diceFaces")
    private int diceFaces;
    @SerializedName("numberOfBettingCards")
    private int numberOfBettingCards;
    @SerializedName("thinkingTime")
    private int thinkingTime;
    @SerializedName("visualizationTime")
    private int visualizationTime;
    @SerializedName("illegalMovePenalty")
    private String illegalMovePenalty;
    @SerializedName("maxGameDuration")
    private int maxGameDuration;
    @SerializedName("maxTurns")
    private int maxTurns;

    public int getPlayerCount() {
        return playerCount;
    }

    public void setPlayerCount(int value) {
        this.playerCount = value;
    }

    public int getNumberOfSpaces() {
        return numberOfSpaces;
    }

    public void setNumberOfSpaces(int value) {
        this.numberOfSpaces = value;
    }

    public CamelInput[] getCamels() {
        return camels;
    }

    public void setCamels(CamelInput[] value) {
        this.camels = value;
    }

    public int getDiceFaces() {
        return diceFaces;
    }

    public void setDiceFaces(int value) {
        this.diceFaces = value;
    }

    public int getNumberOfBettingCards() {
        return numberOfBettingCards;
    }

    public void setNumberOfBettingCards(int value) {
        this.numberOfBettingCards = value;
    }

    public int getThinkingTime() {
        return thinkingTime;
    }

    public void setThinkingTime(int value) {
        this.thinkingTime = value;
    }

    public int getVisualizationTime() {
        return visualizationTime;
    }

    public void setVisualizationTime(int value) {
        this.visualizationTime = value;
    }

    public String getIllegalMovePenalty() {
        return illegalMovePenalty;
    }

    public void setIllegalMovePenalty(String value) {
        this.illegalMovePenalty = value;
    }

    public int getMaxGameDuration() {
        return maxGameDuration;
    }

    public void setMaxGameDuration(int value) {
        this.maxGameDuration = value;
    }

    public int getMaxTurns() {
        return maxTurns;
    }

    public void setMaxTurns(int value) {
        this.maxTurns = value;
    }
}
