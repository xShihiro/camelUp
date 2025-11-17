package cameldown.camelup.client.player.network.packet;

import com.google.gson.JsonObject;
import cameldown.camelup.client.player.model.enums.PacketType;

/**
 * The raw Packet class reprasents the base structure of all packets.
 * It contains a type field and a content field (both required).
 * <p>
 * See packet.json schema for further usage infos.
 */
public final class Packet{
    private final String type;
    private final JsonObject content;
    private final transient int id;

    /**
     * Constructs a Packet with the specified type and content.
     *
     * @param packetType The type of the packt. Must not be null/empty.
     * @param content    The content of the packet. Must not be null.
     * @throws IllegalArgumentException, if type is null/empty or content null.
     */
    public Packet(PacketType packetType, JsonObject content, int id) {
        if (packetType == null) {
            throw new IllegalArgumentException("Type cannot be null or empty");
        }
        if (content == null) {
            throw new IllegalArgumentException("Content cannot be null");
        }

        this.type = packetType.getType();
        this.content = content;
        this.id = id;
    }

    /**
     * Gets type of the packet.
     *
     * @return type of the packet.
     */
    public String getType() {
        return type;
    }

    /**
     * Gets content of the packet.
     *
     * @return content of the packet.
     */
    public JsonObject getContent() {
        return content;
    }

    /**
     * Gets the id of the packet.
     *
     * @return content of the packet.
     */
    public int getId() {
        return id;
    }

    /**
     * Provides a string representation of Packet object.
     * Only for logging and debugging.
     *
     * @return string representation of the Packet, including type and content.
     */
    @Override
    public String toString() {
        return "Packet [id=" + id + ", type=" + type + ", content=" + content + "]";
    }
}
