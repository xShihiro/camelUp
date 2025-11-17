package cameldown.camelup.client.player.network;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import cameldown.camelup.client.player.network.packet.PacketReceiver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Consumer;

/**
 * NetworkService class handles teh raw TCP socket communication using JSON messages.
 * Provides the methods for receiving and sending JSON packets (nested packets in subpackages) over a socket.
 */
public class NetworkService{
    private static final Logger logger = LogManager.getLogger(NetworkService.class);
    private static NetworkService instance;
    private final Gson gson = new Gson();
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private Socket socket;
    private JsonReader jsonReader;
    private BufferedWriter buffwriter;
    private Consumer<JsonObject> onPacketReceived;
    private final BlockingQueue<JsonObject> packetQueue = new LinkedBlockingQueue<>();
    private Boolean running = true;

    private NetworkService() {
        executor.submit(this::processPacketQueue);
    }

    public static synchronized NetworkService getInstance() {
        if (instance == null) {
            instance = new NetworkService();
        }
        return instance;
    }

    /**
     * Establishes a connection to the server with the specified IP address and port.
     *
     * @param ip   The IP address of the server.
     * @param port The port of the server.
     * @return (boolean) true if the connection is successful, false otherwise.
     */
    public boolean connect(String ip, int port) {
        try {
            socket = new Socket(ip, port);
            jsonReader = new JsonReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            buffwriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            logger.info("Connected to {}:{}", ip, port);
            executor.submit(this::listenForJSONPackets);
            return true;
        } catch (Exception e) {
            logger.error("Failed to connect to {}:{}, Error: {}", ip, port, e);
            return false;
        }
    }

    /**
     * Sends a JSON message in serialized format (packet) to the server.
     *
     * @param packet The JSON message to be sent, represented as a serialized packet.
     */
    public void sendJSONPacket(Object packet) throws IOException {
        try {
            if (!isConnected()) {
                logger.warn("Cannot send packet, no active connection.");
                return;
            }
            String json = gson.toJson(packet);
            synchronized (buffwriter) {
                buffwriter.write(json);
                buffwriter.newLine();
                buffwriter.flush();
            }
            logger.info("Sent packet: {}, JSON: {}", packet, json);
            System.out.println(packet + "JSON:" + json);
        } catch (IOException e) {
            logger.error("Failed to send packet: {}, Error: {}", packet, e);
        }
    }

    /**
     * Listens for JSON messages from the server.
     *
     * @throws IOException if an I/O error occurs, when receiving the message.
     */
    public void listenForJSONPackets() {
        try {
            jsonReader.setLenient(true);
            while (!socket.isClosed()) {
                if (jsonReader.peek() == null) {
                    logger.warn("Received empty or null packet.");
                    break;
                }

                try {
                    JsonObject jsonObject = gson.fromJson(jsonReader, JsonObject.class);
                    logger.info("Received packet: {}", jsonObject);
                    System.out.println("Packet: " + jsonObject.get("type").getAsString());
                    // Transfer the packet to the PacketReceiver directly
//                    PacketReceiver.processPacket(jsonObject);
                    packetQueue.put(jsonObject);
                } catch (Exception e) {
                    logger.error("Failed to parse or process packet," + e);
                }
            }
        } catch (IOException e) {
            logger.error("Failed to receive JSON packet: ", e);
        }
    }

    private void processPacketQueue() {
        while (running) {
            JsonObject packet = packetQueue.poll();
            if (packet != null) {
                executor.submit(() -> PacketReceiver.processPacket(packet));
            }
        }
    }

    /**
     * Setts a callback to process received JSON packets.
     */
    public void setOnPacketReceived(Consumer<JsonObject> listener) {
        this.onPacketReceived = listener;
    }

    /**
     * Closes the socket and associated I/O streams.
     * Suppresses any IOException that occurs during the close operation.
     */
    public void close() {
        try {
            if (socket != null) {
                socket.close();
                logger.info("Socket closed successfully.");
            }
            if (jsonReader != null) {
                jsonReader.close();
                logger.info("BufferedReader closed successfully.");
            }
            if (buffwriter != null) {
                buffwriter.close();
                logger.info("BufferedWriter closed successfully.");
            }
            executor.shutdown();
            running = false;
            logger.info("Resources closed successfully.");
        } catch (IOException error) {
            logger.error("Failed to close resources: {}", error.getMessage());
        }
    }

    /**
     * Checks if the socket is connected and not closed.
     *
     * @return true if the socket is connected and open, false otherwise.
     */
    public boolean isConnected() {
        boolean connected = socket != null && socket.isConnected() && !socket.isClosed();
        logger.debug("Socket connection status: {}", connected);
        return connected;
    }

}
