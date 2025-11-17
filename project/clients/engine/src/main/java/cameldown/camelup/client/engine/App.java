package cameldown.camelup.client.engine;

import cameldown.camelup.client.core.api.Api;
import cameldown.camelup.client.engine.dev.DevEngineClient;
import cameldown.camelup.interfacedefinition.Constants;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entrypoint for the Engine
 */
public class App {
    private static final Logger logger = LoggerFactory.getLogger(App.class);

    /**
     * Start the engine
     *
     * @param args the arguments:
     *             <ol>
     *               <li>ip</li>
     *               <li>port</li>
     *               <li>name</li>
     *               <li>waitForLobby</li>
     *               <li>engineType</li>
     *             </ol>
     */
    public static void main(final String[] args) {
        logger.info("Hello from Engine!");

        var ip = args.length >= 1 ? args[0] : "localhost";
        var port = args.length >= 2 ? Integer.parseInt(args[1]) : Constants.DEFAULT_SERVER_PORT;
        var name = args.length >= 3 ? args[2] : "swtpra6";
        var waitForLobby = args.length >= 4 ? args[3] : "true";
        var engineType = args.length >= 5 ? args[4] : "prod";

        if (engineType.equals("dev")) {
            new DevEngineClient().play(ip, port, name, Boolean.valueOf(waitForLobby));
        } else if (engineType.equals("prod")) {
            new EngineController(ip, port, name, new Api(new Gson()), new EngineCompute(), Boolean.valueOf(waitForLobby));
        } else {
            throw new IllegalArgumentException("Unknown engine type: " + engineType);
        }
    }
}
