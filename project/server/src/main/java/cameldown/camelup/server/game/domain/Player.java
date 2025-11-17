package cameldown.camelup.server.game.domain;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents a player in the game.
 * A player actively participates by placing bets and interacting with camels.
 * Each player has a unique name and a collection of betting slips and finish cards.
 */
public class Player extends Participant {

    /**
     * The collection of betting slips held by the player.
     */
    private final ArrayList<BettingSlip> bettingSlips = new ArrayList<>();

    /**
     * The name of the player.
     */
    private final String name;

    /**
     * The set of finish cards assigned to the player.
     */
    private Set<Camel> finishCards = new HashSet<>();
    // (4) [...] The first tiebreaker is the number of betting slips taken (over all stages) [...]

    /**
     * The total number of betting slips taken over all stages.
     */
    private int numberOfBettingSlipsWholeGame = 0;
    private int coins = 0;
    private boolean spectatorCardUsed = false;

    private State state = State.PLAYING;

    /**
     * Creates a new player with a unique ID and name.
     *
     * @param id   The unique identifier of the player.
     * @param name The name of the player.
     */
    public Player(final int id, final String name) {
        super(id, false);
        if (name.length() > 20 || name.isEmpty()) {
            throw new IllegalArgumentException("Name must not be longer than 20 characters and not empty");
        }
        this.name = name;
    }

    public Set<Camel> getFinishCards() {
        return finishCards;
    }

    public void setFinishCards(Set<Camel> finishCards) {
        this.finishCards = finishCards;
    }

    /**
     * Assigns a finish card to the player.
     *
     * @param camel The camel associated with the finish card.
     */
    public void addFinishCard(Camel camel) {
        this.finishCards.add(camel);
    }

    public void removeFinishCard(Camel camel) {
        this.finishCards.remove(camel);
    }

    public ArrayList<BettingSlip> getBettingSlips() {
        return bettingSlips;
    }

    public int getCoins() {
        return coins;
    }

    public void setCoins(int coins) {
        this.coins = coins;
    }

    public void addCoins(int coins) {
        this.coins += coins;
    }

    public void subtractCoins(int coins) {
        if (this.coins - coins < 0) {
            this.coins = 0;
        } else {
            this.coins -= coins;
        }
    }

    /**
     * Adds a betting slip for the current stage to the player's collection.
     *
     * @param bettingSlip The betting slip to be added.
     */
    public void addBettingSlip(BettingSlip bettingSlip) {
        this.bettingSlips.add(bettingSlip);
        this.numberOfBettingSlipsWholeGame++;
    }

    /**
     * Checks if the player still has a finish card for a specific camel,
     * to decide whether the player can place an ending bet.
     *
     * @param camel The camel to check.
     * @return {@code true} if the player has a finish card for the camel, otherwise {@code false}.
     */
    public boolean hasFinishCardForCamel(Camel camel) {
        return finishCards.contains(camel);
    }

    public int getNumberOfBettingSlipsWholeGame() {
        return numberOfBettingSlipsWholeGame;
    }

    public boolean isSpectatorCardUsed() {
        return spectatorCardUsed;
    }

    public void setSpectatorCardUsed(boolean spectatorCardUsed) {
        this.spectatorCardUsed = spectatorCardUsed;
    }

    public String getName() {
        return name;
    }

    public State getState() {
        return state;
    }

    public void setState(final State state) {
        this.state = state;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof final Player c)) {
            return false;
        }

        return getId() == c.getId();
    }

    @Override
    public String toString() {
        return getName() + " (id: " + getId() + ")";
    }

    /**
     * Represents the possible states of a player in the game.
     */
    public enum State {
        PLAYING,
        CURRENT_STAGE_FORFEIT,
        GAME_FORFEIT,
        DISCONNECTED,
    }
}
