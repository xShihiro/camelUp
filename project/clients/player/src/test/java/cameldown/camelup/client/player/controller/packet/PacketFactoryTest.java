package cameldown.camelup.client.player.controller.packet;

import com.google.gson.JsonObject;
import cameldown.camelup.client.player.network.packet.Packet;
import cameldown.camelup.client.player.network.packet.PacketFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The PacketFactoryTest contains unit tests for PacketFactory class.
 * <p>
 * It verifies that the PacketFactory correctly creates different types of packets
 * with the expected content.
 */
public class PacketFactoryTest{

    /**
     * Tests the creation of a JoinLobby packet.
     * <p>
     * It checks that the packet is not null, has the correct type,
     * and contains the expected lobby ID and joinAsPlayer flag.
     */
    @Test
    public void testCreateJoinLobbyPacket() {
        int lobbyId = 5;
        Packet packet = PacketFactory.createJoinLobbyPacket(lobbyId, false);

        assertNotNull(packet);
        assertEquals("joinLobby", packet.getType());
        JsonObject content = packet.getContent();
        assertNotNull(content);
        assertEquals(lobbyId, content.get("lobbyId").getAsInt());
        assertEquals(false, content.get("joinAsPlayer").getAsBoolean());
    }

    /**
     * Tests the creation of a RequestLobbyList packet.
     * <p>
     * It checks that the packet is not null, has the correct type,
     * and contains an empty content object.
     */
    @Test
    public void testCreateRequestLobbyListPacket() {
        Packet packet = PacketFactory.createRequestLobbyListPacket();
        assertNotNull(packet);
        assertEquals("requestLobbyList", packet.getType());
        JsonObject content = packet.getContent();
        assertNotNull(content);
        assertTrue(content.entrySet().isEmpty());
    }

    /**
     * Tests the creation of a RecentGamesRequest packet.
     * <p>
     * It checks that the packet is not null, has the correct type,
     * and contains the expected number of recent games.
     */
    @Test
    public void testCreateRecentGamesRequestPacket() {
        int numGames = 30;
        Packet packet = PacketFactory.createRecentGamesRequestPacket(numGames);

        assertNotNull(packet);
        assertEquals("requestRecentGames", packet.getType());
        JsonObject content = packet.getContent();
        assertNotNull(content);
        assertEquals(numGames, content.get("numGames").getAsInt());
    }
}
