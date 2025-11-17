package cameldown.camelup.server.game.domain;

/**
 * Exception when the game domain would enter an illegal state.
 */
public class DomainException extends RuntimeException {
    public DomainException(final String message) {
        super(message);
    }
}
