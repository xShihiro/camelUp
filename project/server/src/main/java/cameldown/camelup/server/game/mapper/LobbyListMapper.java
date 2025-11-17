package cameldown.camelup.server.game.mapper;

import cameldown.camelup.interfacedefinition.game.v3.LobbyList;
import cameldown.camelup.server.application.PacketMapper;
import cameldown.camelup.server.game.domain.Game;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Maps a list of games to a {@link LobbyList}
 */
@RequiredArgsConstructor
public class LobbyListMapper implements PacketMapper<List<Game>, LobbyList> {

    private final LobbyMapper lobbyMapper;

    /**
     * Maps a list of games to a {@link LobbyList}
     *
     * @param games the games to map
     * @return the lobby list
     */
    @Override
    public LobbyList map(final List<Game> games) {
        return LobbyList.builder()
            .withLobbies(games.stream()
                .map(lobbyMapper::map)
                .collect(Collectors.toList()))
            .build();

    }

}
