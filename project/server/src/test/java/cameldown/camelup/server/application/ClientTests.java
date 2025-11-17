package cameldown.camelup.server.application;


import cameldown.camelup.server.game.domain.DomainException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientTest {

    @Test
    void registerAsPlayerWithValidName() {
        Client client = new Client(1, new ClientConnection(null, null, null, 0, null));
        client.registerAsPlayer("John Doe");
        assertEquals("John Doe", client.getName());
        assertTrue(client.isPlayer());
    }

    @Test
    void registerAsPlayerWithBlankNameThrowsException() {
        Client client = new Client(1, new ClientConnection(null, null, null, 0, null));
        DomainException exception = assertThrows(DomainException.class, () -> client.registerAsPlayer(""));
        assertEquals("Name cannot be blank", exception.getMessage());
    }

    @Test
    void registerAsPlayerWithNullNameThrowsException() {
        Client client = new Client(1, new ClientConnection(null, null, null, 0, null));
        DomainException exception = assertThrows(DomainException.class, () -> client.registerAsPlayer(null));
        assertEquals("Name cannot be blank", exception.getMessage());
    }
}
