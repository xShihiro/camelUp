package cameldown.camelup.client.player.network.packet;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import cameldown.camelup.client.player.model.enums.PacketType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Receiver class for receiving and processing various types of packets.
 * <p>
 * It parses incoming JSON strings, determines the packet type, and delegates
 * the processing to the PacketProcessorService.
 */
public class PacketReceiver{
    public static final Gson gson = new Gson();
    private static final Logger logger = LogManager.getLogger(PacketReceiver.class);
    private static final ExecutorService executor = Executors.newFixedThreadPool(10);
    private static final LinkedBlockingQueue<JsonObject> packetQueue = new LinkedBlockingQueue<>();

    static {
        for (int i = 0; i < 8; i++) {
            executor.submit(PacketReceiver::processFromQueue);
        }
    }

    /**
     * Processes a JSON packet string by parsing it and delegating to the appropriate handler.
     *
     * @param packetJson The JSON string representing the packet to be processed.
     */
    public static void processPacket(JsonObject packetJson) {
        try {
            packetQueue.put(packetJson);
        } catch (InterruptedException e) {
            logger.error("Failed to queue packet for processing: {}", e.getMessage(), e);
        }
    }

    private static void processFromQueue() {
        while (true) {
            try {
                JsonObject packetJson = packetQueue.take();
                handlePacket(packetJson);
            } catch (InterruptedException e) {
                logger.error("Thread interrupted while processing packets: {}", e.getMessage(), e);
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Handles the processing of a single package.
     *
     * @param packetJson The JSON object of the packet.
     */
    private static void handlePacket(JsonObject packetJson) {
        try {
            if (!packetJson.has("type") || !packetJson.has("content")) {
                throw new IllegalArgumentException("Packet is missing required fields: 'type' or 'content'.");
            }
            String type = packetJson.get("type").getAsString();
            JsonObject content = packetJson.getAsJsonObject("content");
            PacketType packetType = PacketType.fromString(type);
            PacketProcessorService.processPacket(packetType, content);
            logger.info("Successfully processed packet of type: {}", type);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid packet format or unknown type. Packet: {}, Error: {}", packetJson, e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error while processing packet: {}, Error: {}", packetJson, e);
        }
    }

    /**
     * Closes the executor service and stops all threads.
     */
    public static void shutdown() {
        executor.shutdown();
        logger.info("PacketReceiver executor service shut down.");
    }
}