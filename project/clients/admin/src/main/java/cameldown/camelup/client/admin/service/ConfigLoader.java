package cameldown.camelup.client.admin.service;

import cameldown.camelup.interfacedefinition.game.v3.GameConfig;
import com.google.gson.Gson;
import com.google.gson.JsonIOException;
import com.google.gson.JsonSyntaxException;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;

public final class ConfigLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigLoader.class);
    private static final Gson gson = new Gson();

    private ConfigLoader() {
    }

    public static ConfigLoader newLoader() {
        return new ConfigLoader();
    }

    public File chooseJsonFile(boolean isSaveDialog) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON-Dateien", "*.json"));

        File file = isSaveDialog ? fileChooser.showSaveDialog(null) : fileChooser.showOpenDialog(null);

        if (file != null && !file.getName().endsWith(".json")) {
            file = new File(file.getAbsolutePath() + ".json");
        }

        return file;
    }

    public GameConfig loadConfigFromFile(File file) throws JsonSyntaxException, JsonIOException, FileNotFoundException {
        FileReader reader = new FileReader(file);
        return gson.fromJson(reader, GameConfig.class);
    }

    public void saveJsonFile(File file, GameConfig configuration) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(configuration, writer);
            LOGGER.info("Saved configuration to {}", file.getAbsolutePath());
        }
    }
}
