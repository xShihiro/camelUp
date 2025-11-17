package cameldown.camelup.client.player.model.enums;


public enum GamePhase{
    CREATED,
    PLAYING,
    VISUALIZING,
    PAUSED,
    FINISHED;

    /**
     * Converts a string to a GamePhase enum value.
     *
     * @param gamePhase The string representation of the game phase.
     * @return The corresponding GamePhase enum value.
     * @throws IllegalArgumentException if the string does not match any enum value.
     */
    public static GamePhase fromString(String gamePhase) {
        switch (gamePhase.toLowerCase()) {
            case "created":
                return CREATED;
            case "playing":
                return PLAYING;
            case "visualizing":
                return VISUALIZING;
            case "paused":
                return PAUSED;
            case "finished":
                return FINISHED;
            default:
                throw new IllegalArgumentException("Unknown game phase: " + gamePhase);
        }
    }

    /**
     * Returns the translation of the GamePhase valus.
     *
     * @return the German translation of the current GamePhase.
     */
    public String getGermanTranslation() {
        switch (this) {
            case CREATED:
                return "\uD83D\uDEE0    Erstellt";
            case PLAYING:
                return "\u25B6   Laufend";
            case VISUALIZING:
                return "\u23F3 Visualisierung";
            case PAUSED:
                return "\u23F8  Pausiert";
            case FINISHED:
                return "\uD83C\uDFC1 Beendet";
            default:
                return "Unbekannt";
        }
    }
}
