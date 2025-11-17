package cameldown.camelup.client.player.network.packet;

import cameldown.camelup.client.player.model.Game;
import cameldown.camelup.client.player.model.jsoninput.gamestate.*;
import cameldown.camelup.client.player.view.gamefield.GameView;
import com.google.gson.JsonObject;
import cameldown.camelup.client.player.controller.GameController;
import cameldown.camelup.client.player.controller.utils.UiUtil;
import cameldown.camelup.client.player.model.enums.PacketType;
import cameldown.camelup.client.player.model.jsoninput.gameend.ContentGameEnd;
import cameldown.camelup.client.player.model.jsoninput.lobbylist.ContentLobbyList;
import cameldown.camelup.client.player.model.jsoninput.lobbylist.LobbyInput;
import cameldown.camelup.client.player.model.jsoninput.recentgames.ContentRecentGames;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import static cameldown.camelup.client.player.network.packet.PacketReceiver.gson;

/**
 * The PacketProcessorService handles the processing of different types of JSON packets.
 * It manages packet listeners and delegates packet processing based on the packet type.
 */
public class PacketProcessorService{
    private static final Logger logger = LogManager.getLogger(PacketProcessorService.class);
    private static final Map<PacketType, Consumer<JsonObject>> packetListeners = new ConcurrentHashMap<>();
    private static final ExecutorService executor = Executors.newFixedThreadPool(4);

    /**
     * Registers a listener for a specific packet type.
     *
     * @param packetType The type of the packet to listen for.
     * @param listener   The callback function to handle the packet.
     * @throws IllegalArgumentException if packetType or listener is null.
     */
    public static void setPacketListener(PacketType packetType, Consumer<JsonObject> listener) {
        if (packetType == null || listener == null) {
            logger.error("PacketType und Listener dürfen nicht null sein.");
            throw new IllegalArgumentException("PacketType und Listener dürfen nicht null sein.");
        }
        packetListeners.put(packetType, listener);
        logger.info("Listener für PacketType '{}' registriert.", packetType.getType());
    }

    /**
     * Processes a received packet based on its type.
     *
     * @param packetType The type of the received packet.
     * @param content    The JSON content of the packet.
     * @throws IllegalArgumentException if packetType or content is null.
     */
    public static void processPacket(PacketType packetType, JsonObject content) {
        if (packetType == null || content == null) {
            logger.error("PacketType und Content dürfen nicht null sein.");
            throw new IllegalArgumentException("PacketType und Content dürfen nicht null sein.");
        }
        //System.out.println("Packet:" + packetType.getType() + " Json: " + content.toString());
        executor.submit(() -> {
            try {
                switch (packetType) {
                case LOBBY_LIST -> processLobbyList(content);
                case GAME_END -> processGameEnd(content);
                case GAME_STATE -> processGameState(content);
                case SUCCESS_FEEDBACK -> processSuccessFeedback(content);
                case RECENT_GAMES -> processRecentGame(content);
                case JOIN_LOBBY -> processJoinLobbyFromServer(content);
                default -> {
                    Consumer<JsonObject> listener = packetListeners.get(packetType);
                    if (listener != null) {
                        listener.accept(content);
                        logger.info("'{}'-Paket erfolgreich verarbeitet.", packetType.getType());
                    } else {
                        logger.warn("Kein Listener für PacketType '{}' registriert.", packetType.getType());
                    }
                }
            }
            } catch (Exception e) {
                logger.error(e);
            }
        });
    }

    /**
     * Processes a LobbyList packet.
     *
     * @param content The JSON content of the LobbyList packet.
     */
    public static void processLobbyList(JsonObject content) {
        try {
            ContentLobbyList contentLobbyList = gson.fromJson(content, ContentLobbyList.class);
            UiUtil.runLater(() -> {
                GameController.getInstance().setLobbyListInput(contentLobbyList);
            });

            if (contentLobbyList != null) {
                logger.info("LobbyList-Paket erfolgreich empfangen. Anzahl der Lobbies: {}",
                        contentLobbyList.getLobbies().length);

                for (LobbyInput lobby : contentLobbyList.getLobbies()) {
                    logger.info("Lobby ID: {}, Name: {}", lobby.getLobbyID(), lobby.getName());

                    if (lobby.getGameState() != null) {
                        logger.info("Game State: {}", lobby.getGameState().getGamePhase());
                    }

                    logger.info("Observer IDs: {}", Arrays.toString(lobby.getObserverIDS()));
                }
            } else {
                logger.warn("LobbyListInput enthält keine gültigen Daten.");
            }

            Consumer<JsonObject> listener = packetListeners.get(PacketType.LOBBY_LIST);
            if (listener != null) {
                listener.accept(content);
                logger.info("'lobbyList' Paket erfolgreich verarbeitet durch Listener.");
            } else {
                logger.warn("Kein Listener für PacketType 'lobbyList' registriert.");
            }
        } catch (Exception e) {
            logger.error("Fehler beim Verarbeiten des lobbyList-Pakets: ", e);
        }
    }

    /**
     * Processes a GameEnd packet.
     *
     * @param content The JSON content of the GameEnd packet.
     */
    private static void processGameEnd(JsonObject content) {
        try {
            ContentGameEnd contentGameEnd = gson.fromJson(content, ContentGameEnd.class);
            UiUtil.runLater(() -> {
                GameController.getInstance().setGameEndInput(contentGameEnd);
                GameController.getInstance().returnToLobby();
            });

            if (contentGameEnd != null) {
                logger.info("gameEnd-Paket erfolgreich empfangen.");
                logger.info("Lobby ID: {}", contentGameEnd.getLobbyInput().getLobbyID());

                if (contentGameEnd.getLeaderboard() != null) {
                    logger.info("Leaderboard:");
                    logger.info("  {}", Arrays.toString(contentGameEnd.getLeaderboard()));
                } else {
                    logger.warn("Leaderboard ist null.");
                }
            } else {
                logger.warn("GameEndInput enthält keine gültigen Daten.");
            }

            Consumer<JsonObject> listener = packetListeners.get(PacketType.GAME_END);
            if (listener != null) {
                listener.accept(content);
                logger.info("gameEnd-Paket erfolgreich verarbeitet durch Listener.");
            } else {
                logger.warn("Kein Listener für PacketType 'gameEnd' registriert.");
            }
        } catch (Exception e) {
            logger.error("Fehler beim Verarbeiten des gameEnd-Pakets: ", e);
        }
    }

    /**
     * Processes a GameState packet.
     *
     * @param content The JSON content of the GameState packet.
     */
    private static void processGameState(JsonObject content) {
        try {
            Content gameContent = gson.fromJson(content, Content.class);
            UiUtil.runLater(() -> {
                GameController.getInstance().setGameState(gameContent);
            });

            logger.info("gameState-Paket erfolgreich empfangen.");
            logger.info("Game Phase: {}", gameContent.getGamePhase());

            if (gameContent.getBoardSpaces() != null) {
                logger.info("BoardSpaces:");
                for (BoardSpace space : gameContent.getBoardSpaces()) {
                    logger.info("  Space ID: {}, Camel IDs: {}", space.getSpaceID(), Arrays.toString(space.getCamelIDS()));
                    if (space.getPlayerCard() != null) {
                        logger.info("    Player ID: {}, Spaces Moved: {}", space.getPlayerCard().getPlayerID(), space.getPlayerCard().getSpacesMoved());
                    }
                }
            }

            if (gameContent.getGameConfig() != null) {
                logger.info("Game Config:");
                logger.info("  Player Count: {}", gameContent.getGameConfig().getPlayerCount());
                logger.info("  Number of Spaces: {}", gameContent.getGameConfig().getNumberOfSpaces());
            }

            if (gameContent.getRolledDice() != null) {
                logger.info("Rolled Dice:");
                for (RolledDice rd : gameContent.getRolledDice()) {
                    logger.info("  Camel ID: {}, Number: {}", rd.getCamelID(), rd.getNumber());
                }
            }

            if (gameContent.getBettingCards() != null) {
                logger.info("Betting Cards:");
                for (BettingCards bc : gameContent.getBettingCards()) {
                    logger.info("  Camel ID: {}, Amount: {}", bc.getCamelID(), bc.getAmount());
                }
            }

            if (gameContent.getPlayers() != null) {
                logger.info("Players:");
                for (Player player : gameContent.getPlayers()) {
                    logger.info("  Player ID: {}, Name: {}, Money: {}, State: {}",
                            player.getPlayerID(), player.getName(), player.getMoney(), player.getState());

                    if (player.getBettingCards() != null) {
                        logger.info("    Betting Cards:");
                        for (BettingCard bc : player.getBettingCards()) {
                            logger.info("      Camel ID: {}, Worth: {}", bc.getCamelID(), bc.getWorth());
                        }
                    }
                }
            }

            if (gameContent.getFinalBets() != null) {
                logger.info("Final Bets:");
                logger.info("  First Camel:");
                for (FinalBet fb : gameContent.getFinalBets().getFirstCamel()) {
                    logger.info("    Player ID: {}, Camel ID: {}", fb.getPlayerId(), fb.getCamelId());
                }
                logger.info("  Last Camel:");
                for (FinalBet fb : gameContent.getFinalBets().getLastCamel()) {
                    logger.info("    Player ID: {}, Camel ID: {}", fb.getPlayerId(), fb.getCamelId());
                }
            }

            logger.info("Rounds: {}", gameContent.getRounds());
            logger.info("Game Duration: {}", gameContent.getGameDuration());
            logger.info("Move Time Remaining: {}", gameContent.getMoveTimeRemaining());

            Consumer<JsonObject> listener = packetListeners.get(PacketType.GAME_STATE);
            if (listener != null) {
                listener.accept(content);
                logger.info("gameState-Paket erfolgreich verarbeitet durch Listener.");
            } else {
                logger.warn("Kein Listener für PacketType 'gameState' registriert.");
            }
        } catch (Exception e) {
            logger.error("Fehler beim Verarbeiten des GameState-Pakets: ", e);
        }
    }

    /**
     * Processes a SuccessFeedback packet.
     *
     * @param content The JSON content of the SuccessFeedback packet.
     */
    private static void processSuccessFeedback(JsonObject content) {
        try {
            boolean success = content.has("success") && content.get("success").getAsBoolean();
            JsonObject request = content.has("request") ? content.get("request").getAsJsonObject() : new JsonObject();
            logger.info("successFeedback-Paket empfangen: success={}, request={}", success, request);

            // If a listener is registered for SUCCESS_FEEDBACK, call it up
            Consumer<JsonObject> listener = packetListeners.get(PacketType.SUCCESS_FEEDBACK);
            if (listener != null) {
                listener.accept(content);
                logger.info("'successFeedback'-Paket erfolgreich verarbeitet.");
            } else {
                logger.warn("Kein Listener für PacketType 'successFeedback' registriert.");
            }
        } catch (Exception e) {
            logger.error("Fehler beim Verarbeiten des successFeedback-Pakets: ", e);
        }
    }

    private static void processJoinLobbyFromServer(JsonObject content) {
        int lobbyId = content.get("lobbyId").getAsInt();
        boolean joinAsPlayer = content.get("joinAsPlayer").getAsBoolean();

        UiUtil.runLater(() -> {
            GameController gameController = GameController.getInstance();
            if (lobbyId == -1) {
                gameController.returnToLobby();
                return;
            }
            Game forcedGame = gameController.getLobbyModel().findGameById(lobbyId);
            if (forcedGame == null) {

                    PauseTransition pause = new PauseTransition(Duration.seconds(0.5));
                    pause.setOnFinished(event -> {
                        processJoinLobbyFromServer(content);
                    });
                    pause.play();

                return;
            }

            gameController.setCurrentGame(forcedGame);
            gameController.stopRequests();
            gameController.stopActiveCountdown();
            gameController.stopActiveCountdownDuration();

            forcedGame.setJoinedAsPlayer(joinAsPlayer);
            GameView gameView = new GameView(forcedGame, gameController.getLobbyModel(),
                gameController.getPrimaryStage(), gameController);
            gameController.setGameView(gameView);
            gameController.getPrimaryStage().setScene(gameView.getScene());
            gameController.getPrimaryStage().setTitle("Spielansicht");
        });
    }


    /**
     * Processes a RecentGames packet.
     *
     * @param content The JSON content of the RecentGames packet.
     */
    private static void processRecentGame(JsonObject content) {
        try {
            ContentRecentGames contentRecentGames = gson.fromJson(content, ContentRecentGames.class);
            UiUtil.runLater(() -> {
                GameController.getInstance().setRecentGamesInput(contentRecentGames);
            });

            if (contentRecentGames.getRecentGames() != null) {
                logger.info("recentGames-Paket erfolgreich empfangen. Anzahl der Lobbies: {}",
                        contentRecentGames.getRecentGames().length);

                for (ContentGameEnd lobby : contentRecentGames.getRecentGames()) {
                    logger.info("Lobby ID: {}, Name: {}", lobby.getLobbyInput().getLobbyID(), lobby.getLobbyInput().getName());

                    if (lobby.getLobbyInput().getGameState() != null) {
                        logger.info("Game Phase: {}", lobby.getLobbyInput().getGameState().getGamePhase());

                        if (lobby.getLobbyInput().getGameState().getPlayers() != null) {
                            logger.info("Players:");
                            for (Player player : lobby.getLobbyInput().getGameState().getPlayers()) {
                                logger.info("  Player ID: {}, Name: {}", player.getPlayerID(), player.getName());
                            }
                        } else {
                            logger.warn("Keine Spielerinformationen in GameState.");
                        }
                    }


                    if (lobby.getLobbyInput().getObserverIDS() != null) {
                        logger.info("Observer IDs: {}", Arrays.toString(lobby.getLobbyInput().getObserverIDS()));
                    }
                }
            } else {
                logger.warn("ContentRecentGames enthält keine LobbyInputs.");
            }

            Consumer<JsonObject> listener = packetListeners.get(PacketType.RECENT_GAMES);
            if (listener != null) {
                listener.accept(content);
                logger.info("'recentGames' Paket erfolgreich verarbeitet durch Listener.");
            } else {
                logger.warn("Kein Listener für PacketType 'recentGames' registriert.");
            }
        } catch (Exception e) {
            logger.error("Fehler beim Verarbeiten des recentGames-Pakets: ", e);
        }
    }
}