package cameldown.camelup.client.player.model.enums;

public enum PacketType{
    CLIENT_ACK("clientAck"),
    JOIN_LOBBY("joinLobby"),
    REQUEST_LOBBY_LIST("requestLobbyList"),
    REQUEST_RECENT_GAMES("requestRecentGames"),
    SUCCESS_FEEDBACK("successFeedback"),
    GAME_STATE("gameState"),
    LOBBY_LIST("lobbyList"),
    RECENT_GAMES("recentGames"),
    GAME_END("gameEnd"),
    MOVE_VISUALIZED("moveVisualized"),
    ROLL_DICE("rollDice"),
    PLAYER_REGISTRATION("playerRegistration"),
    STAGE_BET("stageBet"),
    FINAL_BET("finalBet"),
    PLACE_PLAYER_CARD("placePlayerCard");

    private final String type;

    PacketType(String type) {
        this.type = type;
    }

    public static PacketType fromString(String type) {
        for (PacketType packetType : PacketType.values()) {
            if (packetType.getType().equals(type)) {
                return packetType;
            }
        }
        throw new IllegalArgumentException("Invalid packet type: " + type);
    }

    public String getType() {
        return type;
    }
}
