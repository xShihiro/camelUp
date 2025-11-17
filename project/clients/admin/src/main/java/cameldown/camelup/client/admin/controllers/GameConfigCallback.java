package cameldown.camelup.client.admin.controllers;

import cameldown.camelup.server.game.domain.GameConfiguration;

@FunctionalInterface
public interface GameConfigCallback {
    void onGameConfigConfirmed(String gameName, GameConfiguration config);
}
