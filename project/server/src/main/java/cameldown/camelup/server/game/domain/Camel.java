package cameldown.camelup.server.game.domain;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * represents a camel in the game
 * camel has an ID, a color, a movement direction, and an associated field
 */

public class Camel {

    @Getter
    private final int id;
    @Getter
    private final String color;
    @Getter
    private final Direction direction;
    private final ArrayList<BettingSlip> bettingSlips = new ArrayList<BettingSlip>();
    @Setter
    @Getter
    private Field field = null;

    /**
     * Creates a new camel with the given ID, color, and movement direction
     *
     * @param id        The unique identifier of the camel
     * @param color     The color of the camel
     * @param direction The direction in which the camel moves
     */
    public Camel(int id, String color, Direction direction) {
        this.id = id;
        this.color = color;
        this.direction = direction;
    }

    /**
     * Returns an unmodifiable list of betting slips available from this camel.
     *
     * @return The list of betting slips
     */
    public List<BettingSlip> getBettingSlips() {
        return Collections.unmodifiableList(bettingSlips);
    }

    /**
     * Resets the available betting slips from this camel (e.g. for a new stage)
     * If the camel moves backward, all betting slips are cleared.
     *
     * @param numberOfSlips The number of betting slips to reset.
     */
    public void resetBettingSlips(int numberOfSlips) {
        if (this.direction == Direction.BACKWARD) {
            bettingSlips.clear();
            return;
        }

        // For m ∈ {3, ..., ∞} there are exactly m betting slips w_1, w_2, ... , w_m for each forward-running camel.
        if (numberOfSlips < 3) {
            throw new IllegalArgumentException("Number of betting slips must be at least 3");
        }
        bettingSlips.clear();

        // (12) The betting slip w_1 has the value 2
        bettingSlips.add(new BettingSlip(2, this));

        // (12) The betting slips w_i have the value i for i = 2, ... , m−1
        for (int i = 2; i < numberOfSlips; i++) {
            bettingSlips.add(new BettingSlip(i, this));
        }

        // (12) the betting slip w_m has the value m + 1
        bettingSlips.add(new BettingSlip(numberOfSlips + 1, this));
    }

    /**
     * Draws and removes the first betting slip from the top of the list.
     *
     * @return The removed betting slip
     * @throws NoSuchElementException if there are no betting slips available
     */
    public BettingSlip drawBettingSlip() throws NoSuchElementException {
        return bettingSlips.removeLast();
    }
}
