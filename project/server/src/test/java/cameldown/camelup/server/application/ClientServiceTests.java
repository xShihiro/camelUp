package cameldown.camelup.server.application;

import cameldown.camelup.server.game.domain.DomainException;
import cameldown.camelup.server.game.domain.service.GameService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.Socket;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClientServiceTest {
    private ClientService clientService;
    private BiFunction<Socket, Sender, ClientConnection> clientConnectionFactory;

    @BeforeEach
    void setUp() {
        GameService gameService = mock(GameService.class);
        clientConnectionFactory = mock(BiFunction.class);
        clientService = new ClientService(clientConnectionFactory, gameService);
    }

    @Test
    void createClient_createsAndStoresClient() {
        Socket socket = mock(Socket.class);
        Sender sender = mock(Sender.class);
        ClientConnection connection = mock(ClientConnection.class);
        when(clientConnectionFactory.apply(socket, sender)).thenReturn(connection);
        when(connection.getId()).thenReturn(1);

        Client client = clientService.createClient(socket, sender);

        assertNotNull(client);
        assertEquals(1, client.getId());
        assertEquals(clientService.getClient(1), client);
    }

    @Test
    void registerAsPlayer_registersClientAsPlayer() {
        Socket socket = mock(Socket.class);
        Sender sender = mock(Sender.class);
        ClientConnection connection = mock(ClientConnection.class);
        when(clientConnectionFactory.apply(socket, sender)).thenReturn(connection);
        when(connection.getId()).thenReturn(1);

        var client = clientService.createClient(socket, sender);
        clientService.registerAsPlayer(1, "PlayerName");

        assertTrue(client.isPlayer());
    }

    @Test
    void registerAsPlayer_throwsExceptionIfClientDoesNotExist() {
        DomainException exception = assertThrows(DomainException.class, () -> {
            clientService.registerAsPlayer(1, "PlayerName");
        });

        assertEquals("Client: 1 does not exist to set name: PlayerName", exception.getMessage());
    }

    @Test
    void getClient_returnsNullIfClientDoesNotExist() {
        Client result = clientService.getClient(1);

        assertNull(result);
    }
}
