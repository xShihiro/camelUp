package cameldown.camelup.server.application;

import cameldown.camelup.server.context.ContextFactory;
import cameldown.camelup.server.admin.AutoAdminClient;
import cameldown.camelup.server.game.domain.service.GameService;
import cameldown.camelup.server.game.handler.GameUpdateSender;
import cameldown.camelup.server.game.handler.lobby.*;
import cameldown.camelup.server.game.handler.playeraction.*;
import cameldown.camelup.server.game.mapper.*;
import com.google.gson.Gson;

/**
 * Inversion of Control container to manage dependencies for dependency injection
 */
public final class IoC {
    private static IoC INSTANCE;

    private final Gson gson = new Gson();
    private final GameStateMapper gameStateMapper = new GameStateMapper();
    private final LobbyMapper lobbyMapper = new LobbyMapper(gameStateMapper);
    private final LobbyListMapper lobbyListMapper = new LobbyListMapper(lobbyMapper);
    private final GameEndMapper gameEndMapper = new GameEndMapper(lobbyMapper);
    public final GameService gameService = new GameService();
    private final RequestLobbyListPacketHandler requestLobbyListPacketHandler = new RequestLobbyListPacketHandler(gameService, lobbyListMapper);
    private final FeedbackPacketFactory feedbackPacketFactory = new FeedbackPacketFactory();
    private final FinalBetPacketHandler finalBetPacketHandler = new FinalBetPacketHandler(feedbackPacketFactory, gameService);
    private final StageBetPacketHandler stageBetPacketHandler = new StageBetPacketHandler(feedbackPacketFactory, gameService);
    private final MoveVisualizedPacketHandler moveVisualizedPacketHandler = new MoveVisualizedPacketHandler(feedbackPacketFactory, gameService);
    private final PlacePlayerCardPacketHandler placePlayerCardPacketHandler = new PlacePlayerCardPacketHandler(feedbackPacketFactory, gameService);
    private final RecentGamesMapper recentGamesMapper = new RecentGamesMapper(lobbyMapper);
    private final RequestRecentGamesPacketHandler requestRecentGamesPacketHandler = new RequestRecentGamesPacketHandler(gameService, recentGamesMapper);
    private final RollDicePacketHandler rollDicePacketHandler = new RollDicePacketHandler(feedbackPacketFactory, gameService);
    public AutoAdminClient autoAdminClient = new AutoAdminClient(gameService);

    public synchronized static IoC getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new IoC();
        }
        return INSTANCE;
    }

    // factory BiFunction is needed to avoid forward reference to sender
    public final ClientService clientService = new ClientService((socket, sender) -> IoC.getInstance().clientConnectionFactory.create(socket, sender), gameService);

    private final PlayerRegistrationPacketHandler playerRegistrationPacketHandler = new PlayerRegistrationPacketHandler(feedbackPacketFactory, clientService);


    private final JoinLobbyPacketHandler joinLobbyPacketHandler = new JoinLobbyPacketHandler(gameService, feedbackPacketFactory, clientService);


    private final ContextFactory contextFactory = new ContextFactory(clientService, gameService);

    private final ClientPacketDelegator clientPacketDelegator = new ClientPacketDelegator(
        gson,
        contextFactory,
        rollDicePacketHandler,
        playerRegistrationPacketHandler,
        joinLobbyPacketHandler,
        moveVisualizedPacketHandler,
        requestRecentGamesPacketHandler,
        requestLobbyListPacketHandler,
        finalBetPacketHandler,
        stageBetPacketHandler,
        placePlayerCardPacketHandler);

    private final ClientConnectionFactory clientConnectionFactory = new ClientConnectionFactory(gson, clientPacketDelegator);


    public Server server = new Server(clientService);
    // gameUpdateSender will passively listen for game updates and sends them to the clients
    private final GameUpdateSender gameUpdateSender = new GameUpdateSender(gameService, gameStateMapper, server, gameEndMapper);
    public final LobbyAssignPacketSender lobbyAssignPacketSender = new LobbyAssignPacketSender(gameService, clientService, server);
}
