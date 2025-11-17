package cameldown.camelup.server.application;

import cameldown.camelup.interfacedefinition.game.v3.ClientAck;
import cameldown.camelup.interfacedefinition.game.v3.Packet;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.net.SocketException;
import java.util.function.Consumer;

import static cameldown.camelup.interfacedefinition.game.v3.Packet.Type.CLIENT_ACK;

/**
 * Responsible for handling a client socket connection
 */
@RequiredArgsConstructor
public class ClientConnection {
    private static final Logger logger = LoggerFactory.getLogger(ClientConnection.class);
    private final Socket clientSocket;
    private final ClientPacketDelegator clientPacketDelegator;
    private final Gson gson;
    @Getter
    private final int id;
    private final Sender sender;
    private JsonReader in;
    private JsonWriter out;
    private Consumer<Integer> disconnectEventHandler;

    /**
     * Starts input and output streams to the client
     */
    public synchronized void start() {
        try {
            out = new JsonWriter(new OutputStreamWriter(clientSocket.getOutputStream()));
            in = new JsonReader(new InputStreamReader(clientSocket.getInputStream()));

            new Thread(() -> {
                Thread.currentThread().setName("ClientThread-" + id);
                try {
                    while (true) {
                        logger.trace("Waiting for client packet... {}", "[clientId=" + id + "]");
                        final Packet packet = gson.fromJson(in, Packet.class);
                        logger.trace("Received client packet: {} {}", "[clientId=" + id + "]", packet);
                        clientPacketDelegator.delegatePacket(packet, id, sender); // delegate packet to corresponding handler
                    }
                } catch (final JsonSyntaxException e) {
                    if (e.getCause() instanceof SocketException) {
                        logger.debug("Client disconnected {}", "[clientId=" + id + "]");
                        handleDisconnect();
                    } else {
                        throw new RuntimeException(e.getCause());
                    }
                } catch(final Exception e) {
                    logger.debug("Client disconnected {}", "[clientId=" + id + "]");
                    handleDisconnect();
                }
            }).start();
            sendClientAck();
        } catch (final IOException e) {
            logger.warn("Error when initializing connection" + e);
            handleDisconnect();
        }
    }

    private void sendClientAck() {
        this.send(Packet.builder()
            .withType(CLIENT_ACK)
            .withContent(ClientAck.builder()
                .withClientId(this.id)
                .build())
            .build());
    }

    private void handleDisconnect() {
        if (disconnectEventHandler != null) {
            disconnectEventHandler.accept(id);
        }
        tryClosingStreams();
    }

    /**
     * Tries to close input and output streams
     */
    private synchronized void tryClosingStreams() {
        try {
            out.close();
        } catch (final IOException ignored) {
        }
        try {
            in.close();
        } catch (final IOException ignored) {
        }
    }

    /**
     * Sends a packet to the Client
     *
     * @param packet Packet with content
     */
    public synchronized void send(final Packet packet) {
        logger.trace("Sending to client {}, packet {}", this.id, packet);
        gson.toJson(packet, packet.getClass(), out);
        try {
            out.flush(); // send
        } catch (final IOException e) {
            logger.debug("Client {} disconnected", this.id);
            tryClosingStreams();
        }
    }

    /**
     * Adds a event handler which will be notified when the client disconnects.
     *
     * @param disconnectEventHandler event handler
     */
    public void addDisconnectEventHandler(final Consumer<Integer> disconnectEventHandler) {
        if (this.disconnectEventHandler != null) {
            throw new IllegalArgumentException("Event handler is already set. Only one event handler is supported.");
        }

        this.disconnectEventHandler = disconnectEventHandler;
    }

    /**
     * Removes the current event handler for disconnects
     */
    public void removeDisconnectEventHandler() {
        this.disconnectEventHandler = null;
    }
}
