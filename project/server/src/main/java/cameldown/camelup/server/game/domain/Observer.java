package cameldown.camelup.server.game.domain;

/**
 * Represents an observer in the game.
 */
public class Observer extends Participant {

    /**
     * Creates a new observer with a unique ID.
     *
     * @param id The unique identifier for the observer.
     */
    public Observer(final int id) {
        super(id, true);
    }
}
