package cameldown.camelup.server.game.domain;

/**
 * An abstract participant in the game.
 * A participant can be either an active player or a spectator.
 * This class provides basic identification and role determination features.
 */
public abstract class Participant {

    /**
     * The unique identifier for the participant.
     */
    protected final int id;

    /**
     * Indicates whether the participant is a spectator.
     */
    protected final boolean isSpectator;

    /**
     * Indicates whether the participant's move has been visualized.
     */
    protected boolean moveVisualized;

    /**
     * Creates a new participant with a unique ID and spectator status.
     *
     * @param id          The unique identifier for the participant.
     * @param isSpectator {@code true} if the participant is a spectator, otherwise {@code false}.
     */
    protected Participant(final int id, final boolean isSpectator) {
        this.id = id;
        this.isSpectator = isSpectator;
    }

    public int getId() {
        return id;
    }

    public boolean isMoveVisualized() {
        return moveVisualized;
    }

    public void setMoveVisualized(final boolean moveVisualized) {
        this.moveVisualized = moveVisualized;
    }

    public boolean isSpectator() {
        return isSpectator;
    }
}
