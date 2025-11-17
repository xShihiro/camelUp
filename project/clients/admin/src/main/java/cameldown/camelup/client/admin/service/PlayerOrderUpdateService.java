package cameldown.camelup.client.admin.service;

import cameldown.camelup.server.game.domain.Game;
import cameldown.camelup.server.game.domain.Player;
import javafx.scene.control.ListView;

import java.util.List;

public class PlayerOrderUpdateService extends AbstractUpdateService<Player> {

    private final Game currentGame;

    public PlayerOrderUpdateService(final Game currentGame, ListView<Player> playerListView) {
        super(playerListView);
        this.currentGame = currentGame;
    }

    @Override
    protected List<Player> fetchUpdatedItems() {
        return currentGame.getPlayers();
    }

    @Override
    protected int getItemId(final Player item) {
        return item.getId();
    }
}
