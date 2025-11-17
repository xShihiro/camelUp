package cameldown.camelup.client.admin.service;

import cameldown.camelup.client.admin.controllers.GameConfigCallback;
import cameldown.camelup.client.admin.controllers.GameConfigController;
import cameldown.camelup.client.admin.utility.ErrorHandler;
import cameldown.camelup.interfacedefinition.game.v3.GameConfig;
import cameldown.camelup.server.game.domain.Camels;
import cameldown.camelup.server.game.domain.GameConfiguration;
import cameldown.camelup.server.game.mapper.GameStateMapper;
import com.google.gson.JsonIOException;
import com.google.gson.JsonSyntaxException;
import javafx.scene.control.TextField;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

public class GameConfigurationService {
    private final ConfigLoader configLoader = ConfigLoader.newLoader();

    private static final Logger LOGGER = LoggerFactory.getLogger(GameConfigurationService.class);
    private final ErrorHandler errorHandler = new ErrorHandler(LOGGER);

    @Getter
    @Setter
    private Camels camels;

    public GameConfigurationService() {
    }

    public void loadLobbyConfig(ApplyConfigCallback applyConfigCallback) {
        File file = configLoader.chooseJsonFile(false);
        if (file != null) {
            try {
                cameldown.camelup.interfacedefinition.game.v3.GameConfig config = configLoader.loadConfigFromFile(file);
                applyConfigCallback.onApplyConfig(config);
                this.camels = Camels.fromCamelStream(config.getCamels().stream().map(GameStateMapper::fromInterfaceCamel));
            } catch (JsonSyntaxException | JsonIOException | FileNotFoundException e) {
                errorHandler.logAndShowErrorAlert("Loading config error", e);
            }
        }
    }

    public void saveLobbyConfig(GameConfigController.ConfigFieldsUI configFieldsUI) {
        File file = configLoader.chooseJsonFile(true);
        if (file != null) {
            try {
                if (this.camels == null) {
                    updateCamelsIfNull(configFieldsUI.numberOfForwardCamels().getValue());
                }
                configLoader.saveJsonFile(file, GameStateMapper.configFromValues(configFieldsUI.visualizationTime(), configFieldsUI.numberOfBettingSlipsPerCamel().getValue(), configFieldsUI.maxDiceRollResult().getValue(), configFieldsUI.maxGameDuration(), configFieldsUI.maxTurns().getValue(), configFieldsUI.illegalMovePenalty().getValue(), configFieldsUI.numberOfFields().getValue(), configFieldsUI.maxPlayerCount().getValue(), this.camels, configFieldsUI.thinkingTime()));
            } catch (IOException e) {
                errorHandler.logAndShowErrorAlert("Saving file Error", e);
            }
        }
    }

    public void confirmLobbyConfig(TextField lobbyNameField, GameConfigCallback callback, GameConfigController.ConfigFieldsUI configFieldsUI) {
        try {
            var lobbyName = validateAndParseLobbyName(lobbyNameField.getText());
            GameConfiguration config = extractValuesIntoConfiguration(configFieldsUI);
            callback.onGameConfigConfirmed(lobbyName, config);
            lobbyNameField.getScene().getWindow().hide();
        } catch (IllegalArgumentException e) {
            errorHandler.logAndShowErrorAlert("Creating Lobby Error", e);
        }
    }

    private String validateAndParseLobbyName(String lobbyName) {
        var trimmedName = lobbyName.trim();
        if (trimmedName.isEmpty() || trimmedName.length() > 19) {
            throw new IllegalArgumentException("Lobby name must be between 1 and 19 characters long!");
        }
        return trimmedName;
    }

    private GameConfiguration extractValuesIntoConfiguration(GameConfigController.ConfigFieldsUI configFieldsUI) {
        updateCamelsIfNull(configFieldsUI.numberOfForwardCamels().getValue());
        return new GameConfiguration(configFieldsUI.numberOfFields().getValue(), camels, configFieldsUI.numberOfBettingSlipsPerCamel().getValue(), configFieldsUI.maxDiceRollResult().getValue(), configFieldsUI.thinkingTime(), configFieldsUI.illegalMovePenalty().getValue(), configFieldsUI.maxGameDuration(), configFieldsUI.maxTurns().getValue(), configFieldsUI.visualizationTime(), configFieldsUI.maxPlayerCount().getValue());
    }

    private void updateCamelsIfNull(int numberOfForwardCamels) {
        if (camels == null) {
            camels = Camels.fromNumberOfForwardCamels(numberOfForwardCamels);
        }
    }


    @FunctionalInterface
    public interface ApplyConfigCallback {
        void onApplyConfig(GameConfig config);
    }
}
