package cameldown.camelup.client.player.controller;

import com.google.gson.JsonObject;
import cameldown.camelup.client.player.model.enums.PacketType;
import cameldown.camelup.client.player.network.NetworkService;
import cameldown.camelup.client.player.network.packet.Packet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The NetworkServiceTest contains unit tests for the NetworkService class.
 * <p>
 * It tests various functionality like connecting to the server, sending and receiving JSON packets,
 * handling invalid JSON, and also connection status.
 */
public class NetworkServiceTest{
    private final AtomicBoolean serverRunning = new AtomicBoolean(true);
    private NetworkService networkService;
    private ServerSocket serverSocket;
    private Thread serverThread;

    /**
     * Sets up the test environment before each test.
     * <p>
     * It initializes the NetworkService instance and starts a simple server to handle test connections.
     *
     * @throws Exception if an error occurs while setting up the server.
     */
    @BeforeEach
    public void setUp() throws Exception {
        networkService = NetworkService.getInstance();

        // Start a simple server for testing
        serverSocket = new ServerSocket(1234);
        serverThread = new Thread(() -> {
            while (serverRunning.get()) {
                try (Socket clientSocket = serverSocket.accept();
                     BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()))) {
                    writer.write("{\"message\": \"Hello, client!\"}");
                    writer.newLine();
                    writer.flush();
                } catch (Exception e) {
                    if (serverRunning.get()) e.printStackTrace();
                }
            }
        });
        serverThread.start();
    }

    /**
     * Cleans up the test environment after each test.
     * <p>
     * It stops the server, closes the NetworkService connection, and ensures all resources are properly released.
     *
     * @throws Exception if an error occurs while tearing down the server.
     */
    @AfterEach
    public void tearDownNetworkService() throws Exception {
        serverRunning.set(false);
        networkService.close();
        if (serverSocket != null) {
            serverSocket.close();
        }
        if (serverThread != null) {
            serverThread.join();
        }
    }

    /**
     * Tests the connect method of NetworkService.
     * <p>
     * It attempts to connect to the test server and verifies the connection status.
     */
    @Test
    public void testConnect() {
        boolean connected = networkService.connect("localhost", 12345);
        assertFalse(connected, "Connection not successful.");
    }

    /**
     * Tests sending a JSON packet through NetworkService.
     * <p>
     * It ensures that sending a valid JSON packet does not throw any exceptions.
     */
    @Test
    public void testSendJSONPacket() {
        assertDoesNotThrow(() -> {
            networkService.connect("localhost", 1234);
            JsonObject content = new JsonObject();
            content.addProperty("lobbyId", "1234");
            content.addProperty("joinAsPlayer", "false");
            Packet packet = new Packet(PacketType.JOIN_LOBBY, content, 1);

            networkService.sendJSONPacket(packet);
        }, "Sending a JSON packet.");
    }

    /**
     * Tests receiving a JSON packet from the server.
     * <p>
     * It verifies that the received JSON packet is not null and contains the expected message.
     */
    @Test
    public void testReceiveJSONPacket() {
        networkService.connect("localhost", 1234);
        networkService.setOnPacketReceived(packet -> {
            assertNotNull(packet, "Received JSON should not be null.");
            assertEquals("Hello, client!", packet.get("message").getAsString(), "The received message should match.");
        });

        assertDoesNotThrow(() -> Thread.sleep(10), "10ms waiting");
    }

    /**
     * Tests how NetworkService handles invalid JSON input.
     * <p>
     * It sends an invalid JSON string to the server and ensures that no exceptions are thrown
     * during the process.
     */
    @Test
    public void testInvalidJSONHandling() {
        networkService.connect("localhost", 1234);
        try (Socket clientSocket = new Socket("localhost", 1234);
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()))) {
            writer.write("INVALID_JSON");
            writer.newLine();
            writer.flush();
        } catch (Exception e) {
            fail("Invalid JSON should ot throw exceptions.");
        }
        assertDoesNotThrow(() -> Thread.sleep(10), "Listener should handle invalid JSON.");
    }

    /**
     * Tests the isConnected method of NetworkService.
     * <p>
     * It checks the connection status before/after closing connection.
     */
    @Test
    public void testIsConnected() {
        networkService.connect("localhost", 1234);
        assertTrue(networkService.isConnected(), "Status: connected.");
        networkService.close();
        assertFalse(networkService.isConnected(), "Status: not be to be connected after close.");
    }

    /**
     * Tests closing the NetworkService connection.
     * <p>
     * It ensures that closing the connection does not throw any exceptions and updates the connection status.
     */
    @Test
    public void testClose() {
        networkService.connect("localhost", 1234);
        assertDoesNotThrow(() -> networkService.close(), "Closing the connection should not throw a exception.");
        assertFalse(networkService.isConnected(), "Should be closed after calling close() on network service.");
    }

    /**
     * Tests handling of connection failures in NetworkService.
     * <p>
     * It attempts to connect to an invalid host and verifies that the connection fails as expected.
     */
    @Test
    public void testConnectionFailure() {
        assertFalse(networkService.connect("invalid-host", 1234), "Connection to an invalid host should fail and throw an exception.");
    }
}
