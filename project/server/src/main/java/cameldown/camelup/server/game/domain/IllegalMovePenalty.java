package cameldown.camelup.server.game.domain;

/**
 * Player Punishment for an illegal move.
 */
public enum IllegalMovePenalty {

    /**
     * Excludes the player from the current stage of the game.
     */
    FORFEIT_CURRENT_STAGE("Ausschluss des Spielers von der aktuellen Etappe"),

    /**
     * Excludes the player from the entire game.
     */
    FORFEIT_GAME("Ausschluss des Spielers vom Spiel");

    private final String name;

    IllegalMovePenalty(String name) {
        this.name = name;
    }

    public String toString() {
        return name;
    }
}
