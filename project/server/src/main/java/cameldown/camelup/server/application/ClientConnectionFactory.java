package cameldown.camelup.server.application;

import com.google.gson.Gson;
import lombok.RequiredArgsConstructor;

import java.net.Socket;

/**
 * Creates a new {@link  ClientConnection}
 */
@RequiredArgsConstructor
public class ClientConnectionFactory {

    private final Gson gson;
    private final ClientPacketDelegator clientPacketDelegator;
    private final IdGenerator idGenerator = new IdGenerator();


    /**
     * Creates a new client connection to the socket with incrementing clientId's
     *
     * @param socket socket
     * @return client connection
     */
    public ClientConnection create(final Socket socket, final Sender sender) {
        final var id = idGenerator.createId();
        return new ClientConnection(socket, clientPacketDelegator, gson, id, sender);
    }
}
