package cameldown.camelup.server.game.handler.lobby;

import cameldown.camelup.interfacedefinition.game.v3.JoinLobby;
import cameldown.camelup.interfacedefinition.game.v3.Packet;
import cameldown.camelup.server.application.Client;
import cameldown.camelup.server.application.ClientService;
import cameldown.camelup.server.application.Sender;
import cameldown.camelup.server.game.domain.DomainException;
import cameldown.camelup.server.game.domain.service.GameService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Set;

import static cameldown.camelup.interfacedefinition.game.v3.Packet.Type.JOIN_LOBBY;

/**
 * Assigns Players to Lobbies and notifies them using a {@link JoinLobby} packet.
 */
@RequiredArgsConstructor
public class LobbyAssignPacketSender {
    private static final Logger logger = LoggerFactory.getLogger(JoinLobbyPacketHandler.class);

    private final GameService gameService;
    private final ClientService clientService;
    private final Sender sender;

    /**
     * Assigns players to a game
     *
     * @param gameId    the game to join
     * @param clientIds the players to assign to a game
     */
    public void assignPlayersToGame(int gameId, Set<Integer> clientIds) {
        logger.debug("Assigning clients {} to game {}", clientIds, gameId);
        var game = gameService.getGame(gameId);
        try {
            game.lock();

            if (game.getPlayers().size() + clientIds.size() > game.getConfig().getMaxPlayerCount()) {
                throw new DomainException("Game has not enough space for all players");
            }

            var clients = clientService.getClients(clientIds);
            assertAllClientsAreAbleToJoin(clientIds, clients);

            for (var client : clients) {
                gameService.joinGameAsPlayer(client.getId(), client.getName(), gameId);
                sender.send(client.getId(), toLobbyPacket(gameId));
            }

            logger.trace("Raising game changed event because players got assigned to game {}", gameId);
            gameService.raiseGameChangedEventForAllParticipantsForGame(gameId);
        } finally {
            game.unlock();
        }
    }

    private void assertAllClientsAreAbleToJoin(final Set<Integer> clientIds, final List<Client> clients) {
        if (clientIds.size() != clients.size()) {
            throw new DomainException("Some clients to assign aren't connected to the server anymore");
        }
        for (var client : clients) {
            if (!client.isPlayer()) {
                throw new DomainException("Client " + client.getId() + "is not a player");
            }
            if (gameService.isClientInGame(client.getId())) {
                throw new DomainException("Client " + client.getId() + "is already in a game");
            }
        }
    }

    private Packet toLobbyPacket(final int gameId) {
        return Packet.builder()
            .withType(JOIN_LOBBY)
            .withContent(JoinLobby.builder().
                withLobbyId(gameId)
                .withJoinAsPlayer(true)
                .build())
            .build();
    }
}

