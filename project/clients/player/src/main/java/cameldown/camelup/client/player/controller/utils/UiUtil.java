package cameldown.camelup.client.player.controller.utils;

import javafx.application.Platform;

public class UiUtil{
    /**
     * Executes the given code safely in the JavaFX UI thread.
     *
     * @param runnable The action to be performed.
     */
    public static void runLater(Runnable runnable) {
        if (runnable == null) {
            throw new IllegalArgumentException("Runnable darf nicht null sein.");
        }

        if (Platform.isFxApplicationThread()) {
            // Already running in the JavaFX thread: Run directly
            runnable.run();
        } else {
            // Not in the JavaFX thread: Move to JavaFX thread
            Platform.runLater(runnable);
        }
    }

    /**
     * Checks whether the current thread is the JavaFX UI thread.
     *
     * @return true, if the current thread is the JavaFX thread, otherwise false.
     */
    public static boolean isFxApplicationThread() {
        return Platform.isFxApplicationThread();
    }
}
