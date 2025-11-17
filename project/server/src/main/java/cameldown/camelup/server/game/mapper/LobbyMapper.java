package cameldown.camelup.server.game.mapper;


import cameldown.camelup.interfacedefinition.game.v3.Lobby;
import cameldown.camelup.server.application.PacketMapper;
import cameldown.camelup.server.game.domain.Game;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LobbyMapper implements PacketMapper<Game, Lobby> {

    private final GameStateMapper gameStateMapper;

    public Lobby map(final Game game) {
        final var lobby = Lobby.builder()
            .withLobbyId(game.getId())
            .withGameState(gameStateMapper.map(game))
            .withName(game.getName())
            .withObserverIds(game.getObserverIds().stream().toList()) // TODO: Has the game to be locked for this?
            .build();
        return lobby;
    }
}
