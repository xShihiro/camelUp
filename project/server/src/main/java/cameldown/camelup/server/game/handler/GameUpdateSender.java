package cameldown.camelup.server.game.handler;

import cameldown.camelup.interfacedefinition.game.v3.GameEnd;
import cameldown.camelup.interfacedefinition.game.v3.GameState;
import cameldown.camelup.interfacedefinition.game.v3.Packet;
import cameldown.camelup.server.application.Sender;
import cameldown.camelup.server.game.domain.Game;
import cameldown.camelup.server.game.domain.GamePhase;
import cameldown.camelup.server.game.domain.service.GameService;
import cameldown.camelup.server.game.mapper.GameEndMapper;
import cameldown.camelup.server.game.mapper.GameStateMapper;

import java.util.Set;

import static cameldown.camelup.interfacedefinition.game.v3.Packet.Type.GAME_STATE;
import static cameldown.camelup.interfacedefinition.game.v3.Packet.Type.GAME_END;

/**
 * Listens for game updates and sends them as packets to participants of the game
 */
public class GameUpdateSender {

    private final GameStateMapper mapper;
    private final Sender sender;
    private final GameEndMapper gameEndMapper;

    public GameUpdateSender(final GameService gameService, final GameStateMapper gameStateMapper, final Sender sender, final GameEndMapper gameEndMapper) {
        this.mapper = gameStateMapper;
        this.sender = sender;
        this.gameEndMapper = gameEndMapper;
        gameService.addOnGameChangedEventHandler(this::handleGameChanged);
    }

    /**
     * Sends each client a game state update
     *
     * @param gameUpdate the game update to send
     */
    private void handleGameChanged(final GameUpdate gameUpdate) {
        var newGameStates = mapper.mapForClients(gameUpdate.game, gameUpdate.clientIdsToNotify);

        Packet gameEndPacket = null;
        if (gameUpdate.game().getGamePhase() == GamePhase.FINISHED) {
            gameEndPacket = gameEndToPacket(gameEndMapper.map(gameUpdate.game()));
        }

        for (var clientId : gameUpdate.clientIdsToNotify) {
            sender.send(clientId, toPacket(newGameStates.get(clientId)));
            if (gameEndPacket != null) {
                sender.send(clientId, gameEndPacket);
            }
        }
    }

    private Packet toPacket(final GameState newGameState) {
        return Packet.builder()
            .withType(GAME_STATE)
            .withContent(newGameState)
            .build();
    }

    private Packet gameEndToPacket(final GameEnd gameEnd) {
        return Packet.builder()
            .withType(GAME_END)
            .withContent(gameEnd)
            .build();
    }

    /**
     * A Game Update
     *
     * @param game              the updated game
     * @param clientIdsToNotify the clients to send the update to
     */
    public record GameUpdate(Game game, Set<Integer> clientIdsToNotify) {
    }
}
