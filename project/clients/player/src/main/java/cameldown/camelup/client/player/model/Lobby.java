package cameldown.camelup.client.player.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Lobby{

    public final ObservableList<Game> games = FXCollections.observableArrayList();

    public ObservableList<Game> getGames() {
        return FXCollections.unmodifiableObservableList(games);
    }

    public void addGame(Game game) {
        if (game != null && !games.contains(game)) {
            games.add(game);
        }
    }

    public void removeGame(Game game) {
        games.remove(game);
    }

    public Game findGameById(int gameId) {
        for (Game game : games) {
            if (game.getId() == gameId) {
                return game;
            }
        }
        return null;
    }

    public void clearLobby() {
        games.clear();
    }
}

