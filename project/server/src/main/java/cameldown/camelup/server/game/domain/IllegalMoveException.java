package cameldown.camelup.server.game.domain;

/**
 * Exception when the player attempts to perform an illegal move.
 */
public class IllegalMoveException extends DomainException {
    public IllegalMoveException(final String message) {
        super(message);
    }
}
