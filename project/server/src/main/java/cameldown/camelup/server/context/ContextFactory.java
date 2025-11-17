package cameldown.camelup.server.context;

import cameldown.camelup.server.application.ClientService;
import cameldown.camelup.server.game.domain.service.GameService;
import lombok.RequiredArgsConstructor;

import java.util.Set;

import static java.util.Collections.emptySet;

/**
 * Factory to create new {@link Context}
 */
@RequiredArgsConstructor
public class ContextFactory {

    private final ClientService clientService;
    private final GameService gameService;

    /**
     * Create a new {@link Context}
     */
    public Context create(final int clientId) {
        final var game = this.gameService.getGameForClientId(clientId);
        Integer gameId = null;
        Set<Integer> clientsInGame = emptySet();

        if (game.isPresent()) {
            gameId = game.get().getId();
            clientsInGame = game.get().getParticipantIds();
        }

        var client = clientService.getClient(clientId);

        return Context.builder()
            .clientId(clientId)
            .gameId(gameId)
            .clientsInGame(clientsInGame)
            .isPlayer(client.isPlayer())
            .build();
    }
}
