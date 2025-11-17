package cameldown.camelup.server.game.mapper;

import cameldown.camelup.interfacedefinition.game.v3.GameEnd;
import cameldown.camelup.server.application.PacketMapper;
import cameldown.camelup.server.game.domain.Game;
import cameldown.camelup.server.game.domain.Participant;
import lombok.RequiredArgsConstructor;

import java.util.LinkedHashSet;

@RequiredArgsConstructor
public class GameEndMapper implements PacketMapper<Game, GameEnd> {

    private final LobbyMapper lobbyMapper;

    @Override
    public GameEnd map(Game game) {
        return GameEnd.builder()
            .lobby(lobbyMapper.map(game))
            .leaderboard(toLeaderBoard(game))
            .build();
    }

    private static LinkedHashSet<Integer> toLeaderBoard(final Game game) {
        var leaderboardList = game.getLeaderboard().stream()
            .map(Participant::getId)
            .toList();

        var leaderboradOrderedSet = new LinkedHashSet<Integer>(leaderboardList);

        if (leaderboardList.size() != leaderboradOrderedSet.size()) {
            throw new RuntimeException("Some player IDs are multiple times in the leaderboard");
        }

        return leaderboradOrderedSet;
    }
}
