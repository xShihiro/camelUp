package cameldown.camelup.server;

import cameldown.camelup.server.application.IoC;
import lombok.RequiredArgsConstructor;
import org.apache.commons.cli.*;

import static cameldown.camelup.interfacedefinition.Constants.DEFAULT_SERVER_PORT;

/**
 * Entry Point for the Game Server
 */
@RequiredArgsConstructor
public class App {

    /**
     * Starts the game server
     *
     * @param args the arguments
     *             <ol>
     *                 <li>port</li>
     *             </ol>
     */
    public static void main(final String[] args) {
        Options options = new Options();

        Option optPort = Option.builder()
            .longOpt("port")
            .hasArg()
            .argName("number")
            .desc("The port to listen on")
            .type(Integer.class)
            .build();
        options.addOption(optPort);

        Option optNumberOfPlayers = Option.builder()
            .longOpt("auto-admin")
            .hasArg()
            .argName("number")
            .desc("Run an auto-admin which automatically creates empty lobbies and starts games with <number> max players.")
            .type(Integer.class)
            .build();
        options.addOption(optNumberOfPlayers);

        CommandLineParser parser = new DefaultParser();

        try {
            CommandLine cmd = parser.parse(options, args);
            int port = DEFAULT_SERVER_PORT;
            if (cmd.hasOption(optPort)) {
                port = cmd.getParsedOptionValue(optPort, DEFAULT_SERVER_PORT);
            } else {
                // backward compatibility
                if (!cmd.getArgList().isEmpty()) {
                    String arg = cmd.getArgList().getFirst();
                    try {
                        port = Integer.parseInt(cmd.getArgList().getFirst());
                    } catch (NumberFormatException e) {
                        System.err.println("Cannot parse \"" + arg + "\" as port number.");
                        throw e;
                    }
                }
            }

            Integer numberOfPlayers = cmd.getParsedOptionValue(optNumberOfPlayers, null);

            new App().start(port, numberOfPlayers);
        } catch (ParseException | NumberFormatException e) {
            if (e instanceof ParseException) {
                System.err.println(e.getMessage());
            }
            HelpFormatter formatter = new HelpFormatter();
            formatter.printHelp("java -jar <serverjar> [<portnumber>] [OPTIONS] ", options);
        }

    }


    private void start(final int port, final Integer numberOfPlayers) {
        final var server = IoC.getInstance().server;
        if(numberOfPlayers != null) {
            IoC.getInstance().autoAdminClient.start(numberOfPlayers);
        }
        server.start(port);
    }
}
