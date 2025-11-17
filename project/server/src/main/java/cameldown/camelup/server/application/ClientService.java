package cameldown.camelup.server.application;

import cameldown.camelup.server.game.domain.DomainException;
import cameldown.camelup.server.game.domain.service.GameService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.Socket;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Responsible for creating and storing clients
 */
@RequiredArgsConstructor
public class ClientService {
    private static final Logger logger = LoggerFactory.getLogger(ClientService.class);
    private final ConcurrentMap<Integer, Client> clients = new ConcurrentHashMap<>();
    private final BiFunction<Socket, Sender, ClientConnection> clientConnectionFactory;
    private final GameService gameService;

    /**
     * Creates and stores a new client
     *
     * @param socket the socket conenction for the client
     * @param sender sender which the client can communicate to
     * @return Client
     */
    public Client createClient(Socket socket, Sender sender) {
        var connection = clientConnectionFactory.apply(socket, sender);
        connection.addDisconnectEventHandler(this::onClientDisconnect);

        final var clientId = connection.getId();
        final var client = new Client(clientId, connection);
        this.clients.put(clientId, client);
        return client;
    }

    public void onClientDisconnect(int clientId) {
        var client = clients.get(clientId);


        var game = gameService.getGameForClientId(clientId);
        if (game.isPresent()) {
            var currentGame = game.orElseThrow();
            var gamePhaseBeforeLeaving = currentGame.getGamePhase();
            var isClientRemoved = gameService.attemptRemoveClientFromGame(clientId);
            if (isClientRemoved) {
                logger.info("Client got removed from a game");

                if (client.isPlayer()) {
                    logger.trace("Raising game changed event because player {} left game {}", clientId, currentGame.getId());
                    gameService.raiseGameChangedEventForAllParticipantsForGame(currentGame.getId());
                    return;
                }

                // observer
                if (!currentGame.getGamePhase().equals(gamePhaseBeforeLeaving)) {
                    logger.trace("Raising game changed event because observer {} left game {} and game phase changed", clientId, currentGame.getId());
                    gameService.raiseGameChangedEventForAllParticipantsForGame(game.orElseThrow().getId());
                }
            }
        }

        client.getClientConnection().removeDisconnectEventHandler();
        clients.remove(clientId);
    }

    /**
     * Register a client as a player with a name
     *
     * @param clientId id of the client
     * @param name     name of the client
     */
    public void registerAsPlayer(final int clientId, final String name) {
        logger.trace("Registering client {} as player with name \"{}\"", clientId, name);
        var client = this.clients.get(clientId);
        if (client == null) {
            throw new DomainException("Client: " + clientId + " does not exist to set name: " + name);
        }

        client.registerAsPlayer(name);
    }

    /**
     * Retrieves client by clientId
     *
     * @param clientId clientId
     * @return Client
     */
    public Client getClient(final int clientId) {
        return this.clients.get(clientId);
    }

    /**
     * Retrieves clients by clientIds
     *
     * @param clientIds clientIds
     * @return Clients
     */
    public List<Client> getClients(final Set<Integer> clientIds) {
        return clientIds.stream()
            .map(this::getClient)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }

    public List<Client> getPlayersNotInGame() {
        return this.clients.values()
            .stream()
            .filter(c -> c.isPlayer() && !gameService.isClientInGame(c.getId()))
            .collect(Collectors.toList());
    }

    public List<Client> getListOfClients() {
        return this.clients.values().stream().filter(Client::isPlayer).collect(Collectors.toList());
    }
}
