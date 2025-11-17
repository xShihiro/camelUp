package cameldown.camelup.server.application;

import cameldown.camelup.interfacedefinition.game.v3.Packet;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Starts the socket so clients can connect to it.
 * Handles application specific logic to keep the server and connections running.
 */
@RequiredArgsConstructor
public class Server implements Sender {
    private static final Logger logger = LoggerFactory.getLogger(Server.class);
    private final ClientService clientService;
    private ServerSocket serverSocket;
    @Getter
    private final AtomicBoolean isRunning = new AtomicBoolean();

    /**
     * Starts the server at the defined port and accepts client connections (blocking)
     *
     * @param port the port on which the server will listen.
     */
    @SneakyThrows
    public void start(final int port) {
        start(port, () -> {
        });
    }

    /**
     * Starts the server.
     *
     * @param port                    the port on which the server will listen.
     * @param onServerStartedCallback callback to execute once the server starts.
     */
    @SneakyThrows
    public void start(final int port, Runnable onServerStartedCallback) {
        synchronized (isRunning) {
            if (isRunning.get()) {
                throw new IllegalStateException("Server is already running.");
            }

            serverSocket = new ServerSocket(port);
            isRunning.set(true);

            logger.info("Started Server at port: {}.", serverSocket.getLocalPort());
            onServerStartedCallback.run();
        }

        runServerLoop();
    }

    /**
     * Starts the server loop which handles incoming client connections.
     *
     * @throws Exception if an error occurs while handling client connections.
     */
    private void runServerLoop() throws Exception {
        while (isRunning.get()) {
            try {
                Socket socket = serverSocket.accept();
                var client = clientService.createClient(socket, this);
                new Thread(client.getClientConnection()::start).start();
            } catch (SocketException e) {
                if (!isRunning.get() && serverSocket.isClosed()) {
                    logger.info("Server closed properly.");
                    break;
                }
                logger.error("Socket exception.", e);
                throw e;
            } catch (Exception e) {
                logger.error("Critical Server error.", e);
                throw e;
            }
        }
    }

    /**
     * Stops the server
     */
    @SneakyThrows
    public void stop() {
        synchronized (isRunning) {
            if (!isRunning.get()) {
                throw new IllegalStateException("Server is not running.");
            }

            isRunning.set(false);

            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }

            logger.info("Stopped Server.");
        }
    }

    /**
     * Sends a packet to one ore multiple clients
     *
     * @param clientIds clientIds
     * @param packet    the packet to send
     */
    @Override
    public void send(@NonNull final Set<Integer> clientIds, @NonNull final Packet packet) {
        for (final var clientId : clientIds) {
            try {
                send(clientId, packet);
            } catch (final RuntimeException ex) {
                logger.warn("Exception occurred when sending package to client {}. ", clientId, ex);
            }
        }
    }

    @Override
    public void send(final int clientId, @NonNull final Packet packet) {
        final Client client = this.clientService.getClient(clientId);
        if (client == null) {
            logger.warn("Client {} does not exist", clientId);
            return;
        }

        client.getClientConnection().send(packet);
    }
}
