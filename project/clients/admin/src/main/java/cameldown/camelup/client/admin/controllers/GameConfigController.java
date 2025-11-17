package cameldown.camelup.client.admin.controllers;

import cameldown.camelup.client.admin.service.GameConfigurationService;
import cameldown.camelup.client.admin.service.Time;
import cameldown.camelup.client.admin.utility.ErrorHandler;
import cameldown.camelup.server.game.domain.IllegalMovePenalty;
import cameldown.camelup.interfacedefinition.game.v3.GameConfig;
import cameldown.camelup.server.game.mapper.GameStateMapper;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

import static cameldown.camelup.server.game.domain.GameConfiguration.*;

public class GameConfigController {

    private static final Logger LOGGER = LoggerFactory.getLogger(GameConfigController.class);
    private final ErrorHandler errorHandler = new ErrorHandler(LOGGER);

    private final GameConfigurationService configService = new GameConfigurationService();
    private final GameConfigCallback callback;
    @FXML
    public Button loadConfigurationButton;

    @FXML
    public Spinner<Integer> maxPlayerCount;

    @FXML
    public Spinner<Integer> numberOfForwardCamels;

    @FXML
    public Spinner<Integer> numberOfBettingSlipsPerCamel;

    @FXML
    public Spinner<Integer> numberOfFields;

    @FXML
    public ChoiceBox<IllegalMovePenalty> illegalMovePenalty;

    @FXML
    public Spinner<Integer> maxDiceRollResult;

    @FXML
    public Spinner<Integer> maxTurns;

    @FXML
    public Spinner<Integer> visualizationTime;

    @FXML
    public ChoiceBox<Time> visualizationTimeUnit;

    @FXML
    public Spinner<Integer> thinkingTime;

    @FXML
    public ChoiceBox<Time> thinkingTimeUnit;

    @FXML
    public Spinner<Integer> maxGameDuration;

    @FXML
    public ChoiceBox<Time> maxGameDurationUnit;

    @FXML
    public Button saveGameButton;

    @FXML
    public Button resetConfigurationButton;

    @FXML
    private TextField name;

    public GameConfigController(GameConfigCallback callback) {
        this.callback = callback;
    }

    @FXML
    public void initialize() {
        initializeSpinners();
        initializeUnitChoiceBoxes();
        this.name.clear();
        Platform.runLater(() -> this.name.requestFocus());
        illegalMovePenalty.getItems().setAll(IllegalMovePenalty.values());
        illegalMovePenalty.setValue(IllegalMovePenalty.FORFEIT_CURRENT_STAGE);
    }

    private void initializeUnitChoiceBoxes() {
        setupUnitChoiceBox(thinkingTime, thinkingTimeUnit, Time.S);
        setupUnitChoiceBox(maxGameDuration, maxGameDurationUnit, Time.MIN);
        setupUnitChoiceBox(visualizationTime, visualizationTimeUnit, Time.S);
    }

    private void setupUnitChoiceBox(Spinner<Integer> spinner, ChoiceBox<Time> unitChoiceBox, Time unit) {
        unitChoiceBox.getItems().setAll(Time.values());
        unitChoiceBox.setValue(unit);

        unitChoiceBox.valueProperty().addListener((obs, oldUnit, newUnit) -> {
            if (newUnit != null && oldUnit != null && !newUnit.equals(oldUnit)) {
                int currentValue = spinner.getValue();

                oldUnit.convertTime(newUnit, currentValue)
                    .ifPresentOrElse(
                        convertedValue -> updateSpinnerRangeAndValue(spinner, newUnit, convertedValue),
                        () -> {
                            errorHandler.logAndShowErrorAlert("Conversion Error", String.format("Cannot convert %d%s into %s", currentValue, oldUnit, newUnit));
                            unitChoiceBox.setValue(oldUnit);
                            spinner.getValueFactory().setValue(currentValue);
                        }
                    );
            }
        });
    }

    private void updateSpinnerRangeAndValue(Spinner<Integer> spinner, Time unit, int value) {
        int max = Integer.MAX_VALUE / unit.getMultiplier();
        spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, max, value));
    }

    public void initializeSpinners() {
        Arrays.asList(
            new SpinnerConfig(maxPlayerCount, MAX_PLAYER_COUNT_LOWER_BOUND, MAX_PLAYER_COUNT_UPPER_BOUND, MAX_PLAYER_COUNT_UPPER_BOUND),
            new SpinnerConfig(numberOfForwardCamels, NUMBER_OF_FORWARD_CAMELS_LOWER_BOUND, MAX_CONFIGURATION_NUMBER, 5),
            new SpinnerConfig(numberOfBettingSlipsPerCamel, MIN_NUMBER_OF_BETTING_SLIPS_PER_CAMEL, MAX_CONFIGURATION_NUMBER, 7),
            new SpinnerConfig(numberOfFields, MIN_NUMBER_OF_FIELDS, MAX_CONFIGURATION_NUMBER, 25),
            new SpinnerConfig(maxDiceRollResult, MAX_DICE_ROLL_RESULT_LOWER_BOUND, MAX_CONFIGURATION_NUMBER / 3, 6),
            new SpinnerConfig(maxTurns, MAX_TURNS_LOWER_BOUND, MAX_CONFIGURATION_NUMBER, 100),
            new SpinnerConfig(maxGameDuration, 1, Integer.MAX_VALUE, 20),
            new SpinnerConfig(thinkingTime, 1, Integer.MAX_VALUE, 60),
            new SpinnerConfig(visualizationTime, 1, Integer.MAX_VALUE, 1)
        ).forEach(this::configureSpinner);

        configureDynamicListeners();
    }

    private void configureSpinner(SpinnerConfig config) {
        Spinner<Integer> spinner = config.spinner();
        spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(config.min(), config.max(), config.defaultValue()));
        spinner.setEditable(true);
        configureSpinnerListeners(spinner, config.min(), config.max());
    }

    private void configureSpinnerListeners(Spinner<Integer> spinner, int min, int max) {
        spinner.focusedProperty().addListener((observable, oldValue, focused) -> {
            if (!focused) {
                try {
                    int currentValue = Integer.parseInt(spinner.getEditor().getText());
                    int clampedValue = Math.clamp(currentValue, min, max);
                    spinner.getValueFactory().setValue(clampedValue);
                } catch (NumberFormatException e) {
                    spinner.getValueFactory().setValue(spinner.getValue());
                }
            }
        });

        spinner.getEditor().setTextFormatter(new TextFormatter<>(change -> {
            try {
                if (!change.getControlNewText().isEmpty()) {
                    long value = Long.parseLong(change.getControlNewText());
                    if (value > Integer.MAX_VALUE || value < min) {
                        return null;
                    }
                }
            } catch (NumberFormatException e) {
                return null;
            }
            return change;
        }));
    }

    private void configureDynamicListeners() {
        Arrays.asList(numberOfFields, maxDiceRollResult).forEach(this::configureSpinnerListener);

        numberOfForwardCamels.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.equals(oldValue) && configService.getCamels() != null) {
                configService.setCamels(null);
                LOGGER.info("Camels reset due to umberOfForwardCamels change from {} to {}", oldValue, newValue);
            }
        });
    }

    public void configureSpinnerListener(Spinner<Integer> spinner) {
        spinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            var new_max = numberOfFields.getValue() / 3;
            maxDiceRollResult.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(MAX_DICE_ROLL_RESULT_LOWER_BOUND, new_max, Math.min(maxDiceRollResult.getValue(), new_max)));
        });
    }

    @FXML
    public void onResetConfigClick() {
        initialize();
    }

    @FXML
    public void onLoadConfigClick() {
        configService.loadLobbyConfig(this::applyConfig);
        Platform.runLater(() -> this.name.requestFocus());
    }

    @FXML
    public void onSaveConfigClick() {
        var configFields = getConfigFields();
        configService.saveLobbyConfig(configFields);
    }

    @FXML
    public void onConfirmClick() {
        var configFields = getConfigFields();
        configService.confirmLobbyConfig(name, callback, configFields);
    }

    private ConfigFieldsUI getConfigFields() {
        int thinkingTimeMS = thinkingTimeUnit.getValue().intoMs(thinkingTime.getValue()).get();
        int maxGameDurationMS = maxGameDurationUnit.getValue().intoMs(maxGameDuration.getValue()).get();
        int visualizationTimeMS = visualizationTimeUnit.getValue().intoMs(visualizationTime.getValue()).get();
        return new ConfigFieldsUI(numberOfForwardCamels, numberOfFields, numberOfBettingSlipsPerCamel, maxDiceRollResult, thinkingTimeMS, illegalMovePenalty, maxGameDurationMS, maxTurns, visualizationTimeMS, maxPlayerCount);
    }

    private void applyConfig(GameConfig config) {
        visualizationTimeUnit.setValue(Time.MS);
        thinkingTimeUnit.setValue(Time.MS);
        maxGameDurationUnit.setValue(Time.MS);

        maxPlayerCount.getValueFactory().setValue(config.getPlayerCount());
        numberOfForwardCamels.getValueFactory().setValue(config.getCamels().size() - 2);
        numberOfBettingSlipsPerCamel.getValueFactory().setValue(config.getNumberOfBettingCards());
        numberOfFields.getValueFactory().setValue(config.getNumberOfSpaces());
        maxDiceRollResult.getValueFactory().setValue(config.getDiceFaces());
        maxTurns.getValueFactory().setValue(config.getMaxTurns());
        visualizationTime.getValueFactory().setValue(config.getVisualizationTime());
        thinkingTime.getValueFactory().setValue(config.getThinkingTime());
        maxGameDuration.getValueFactory().setValue(config.getMaxGameDuration());
        illegalMovePenalty.setValue(GameStateMapper.illegalMovePenaltyFrom(config.getIllegalMovePenalty()));
    }

    public record ConfigFieldsUI(
        Spinner<Integer> numberOfForwardCamels,
        Spinner<Integer> numberOfFields,
        Spinner<Integer> numberOfBettingSlipsPerCamel,
        Spinner<Integer> maxDiceRollResult,
        int thinkingTime,
        ChoiceBox<IllegalMovePenalty> illegalMovePenalty,
        int maxGameDuration,
        Spinner<Integer> maxTurns,
        int visualizationTime,
        Spinner<Integer> maxPlayerCount
    ) {
    }

    private record SpinnerConfig(Spinner<Integer> spinner, int min, int max, int defaultValue) {
    }
}

