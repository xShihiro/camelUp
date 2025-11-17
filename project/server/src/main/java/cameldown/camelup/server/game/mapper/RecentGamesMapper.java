package cameldown.camelup.server.game.mapper;

import cameldown.camelup.interfacedefinition.game.v3.RecentGame;
import cameldown.camelup.interfacedefinition.game.v3.RecentGames;
import cameldown.camelup.server.application.PacketMapper;
import cameldown.camelup.server.game.domain.Game;
import cameldown.camelup.server.game.domain.Participant;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for mapping a list of {@link Game} to {@link RecentGames}
 */
@RequiredArgsConstructor
public class RecentGamesMapper implements PacketMapper<List<Game>, RecentGames> {

    private final LobbyMapper lobbyMapper;

    /**
     * Maps a list of {@link Game} to {@link RecentGames}
     *
     * @param games the games to map
     * @return mapped recent games
     */
    @Override
    public RecentGames map(final List<Game> games) {
        return RecentGames.builder()
            .withRecentGames(toRecentGames(games))
            .build();
    }

    private List<RecentGame> toRecentGames(final List<Game> games) {
        return games.stream()
            .map(this::toRecentGame)
            .collect(Collectors.toList());
    }

    private RecentGame toRecentGame(final Game game) {
        return RecentGame.builder()
            .withLeaderboard(toLeaderBoard(game))
            .withLobby(lobbyMapper.map(game))
            .build();
    }

    private static List<Integer> toLeaderBoard(final Game game) {
        return game.getLeaderboard().stream()
            .map(Participant::getId)
            .collect(Collectors.toList());
    }
}
