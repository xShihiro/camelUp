package cameldown.camelup.server.application;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.Gson;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.net.Socket;

class ClientConnectionFactoryTest {

    private ClientConnectionFactory clientConnectionFactory;
    private Socket socket;
    private Sender sender;

    @BeforeEach
    void setUp() {
        Gson gson = new Gson();
        ClientPacketDelegator clientPacketDelegator = mock(ClientPacketDelegator.class);
        clientConnectionFactory = new ClientConnectionFactory(gson, clientPacketDelegator);
        socket = mock(Socket.class);
        sender = mock(Sender.class);
    }

    @Test
    void createClientConnectionSuccessfully() {
        ClientConnection clientConnection = clientConnectionFactory.create(socket, sender);
        assertNotNull(clientConnection);
    }

    @Test
    void createClientConnectionWithNullSocket() {
        var cc = clientConnectionFactory.create(null, sender);
        assertThrows(NullPointerException.class, cc::start);
    }

    @Test
    void createClientConnectionWithNullSender() {
        var cc = clientConnectionFactory.create(socket, null);
        assertThrows(NullPointerException.class, cc::start);
    }
}
