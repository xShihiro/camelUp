package cameldown.camelup.client.player.model.enums;

public enum PlayerState{
    PLAYING,
    CURRENTSTAGEFORFEIT,
    GAMEFORFEIT,
    DISCONNECTED;

    public static PlayerState fromString(String playerState) {
        switch (playerState) {
            case "playing":
                return PLAYING;
            case "currentStageForfeit":
                return CURRENTSTAGEFORFEIT;
            case "gameForfeit":
                return GAMEFORFEIT;
            case "disconnected":
                return DISCONNECTED;
            default:
                throw new IllegalArgumentException("Unknown game phase: " + playerState);
        }
    }

    public String getGermanTranslation() {
        switch (this) {
            case PLAYING:
                return "am Zug";
            case CURRENTSTAGEFORFEIT:
                return "aus Etappe ausgeschlossen ";
            case GAMEFORFEIT:
                return "vom Spiel ausgeschlossen";
            case DISCONNECTED:
                return "Verbindung getrennt";
            default:
                return "Unbekannt";
        }
    }
}
