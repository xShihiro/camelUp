package cameldown.camelup.client.player.network.packet;

import com.google.gson.JsonObject;
import cameldown.camelup.client.player.model.enums.MovingDirection;
import cameldown.camelup.client.player.model.enums.PacketType;

/**
 * Factory class for creating various packets according to the packet schema.
 */
public class PacketFactory{
    private static int packetCounter = 0;

    /**
     * Creates a generic raw packet as specified in packet.json schema.
     *
     * @param type    The type of the packet.
     * @param content The content of the packet as a JsonObject.
     * @return The Packet object without content.
     */
    public static Packet createPacket(PacketType type, JsonObject content) {
        return new Packet(type, content, packetCounter++);
    }

    /**
     * Creates a player registration packet.
     *
     * @param name The name of the player to register.
     * @return The Packet object representing the player registration request.
     */
    public static Packet createPlayerRegistrationPacket(String name) {
        JsonObject content = new JsonObject();
        content.addProperty("playerName", name);
        return createPacket(PacketType.PLAYER_REGISTRATION, content);
    }

    /**
     * Creates a join lobby packet.
     *
     * @param lobbyId The ID of the lobby to join.
     * @param joinAsPlayer If joining the lobby as active player or (passive) observer/spectator.
     * @return The Packet object representing the join lobby request.
     */
    public static Packet createJoinLobbyPacket(int lobbyId, boolean joinAsPlayer) {
        JsonObject content = new JsonObject();
        content.addProperty("lobbyId", lobbyId);
        content.addProperty("joinAsPlayer", joinAsPlayer);
        return createPacket(PacketType.JOIN_LOBBY, content);
    }

    /**
     * Creates a request lobby list packet.
     * This packet requests the list of all available lobbies.
     *
     * @return The Packet object representing the lobby list request.
     */
    public static Packet createRequestLobbyListPacket() {
        JsonObject content = new JsonObject();
        return createPacket(PacketType.REQUEST_LOBBY_LIST, content);
    }

    /**
     * Creates a recent games request packet.
     *
     * @param numGames The number of recent games to request.
     * @return The Packet object representing the recent games request.
     */
    public static Packet createRecentGamesRequestPacket(int numGames) {
        JsonObject content = new JsonObject();
        content.addProperty("numGames", numGames);
        return createPacket(PacketType.REQUEST_RECENT_GAMES, content);
    }

    /**
     * Creates a moveVisualized packet.
     * This packet signals that the client has completed visualizing the last game state.
     *
     * @return The Packet object representing the moveVisualized signal.
     */
    public static Packet createMoveVisualizedPacket() {
        JsonObject content = new JsonObject();
        return createPacket(PacketType.MOVE_VISUALIZED, content);
    }

    /**
     * Creates a place player card packet.
     *
     * @return The Packet object representing the roll dice request.
     */
    public static Packet createRollDicePacket() {
        JsonObject content = new JsonObject();
        return createPacket(PacketType.ROLL_DICE, content);
    }

    /**
     * Creates a stage bet packet.
     *
     * @param camelId The ID of the camel to bet on.
     * @return The Packet object representing the stage bet request.
     */
    public static Packet createStageBetPacket(int camelId) {
        JsonObject content = new JsonObject();
        content.addProperty("camelId", camelId);
        return createPacket(PacketType.STAGE_BET, content);
    }

    /**
     * Creates a final bet packet.
     *
     * @param isFirst If betting on the first or last camel. (true -> betting on winner; false -> betting on loser).
     * @param camelId The ID of the camel to bet on.
     * @return The Packet object representing the final bet request.
     */
    public static Packet createFinalBetPacket(boolean isFirst, int camelId) {
        JsonObject content = new JsonObject();
        content.addProperty("isFirst", isFirst);
        content.addProperty("id", camelId);
        return createPacket(PacketType.FINAL_BET, content);
    }

    /**
     * Creates a place player card packet.
     *
     * @param spaceId The ID of the space to put the card on.
     * @param movingDirection The direction to send the camel that lands on the card (MovingDirection.FORWARD -> +1; MovingDirection.BACKWARD -> -1).
     * @return The Packet object representing the place player card request.
     */
    public static Packet createPlacePlayerCardPacket(int spaceId, MovingDirection movingDirection) {
        JsonObject content = new JsonObject();
        content.addProperty("spaceId", spaceId);
        content.addProperty("movingDirection", movingDirection.getValue());
        return createPacket(PacketType.PLACE_PLAYER_CARD, content);
    }
}
