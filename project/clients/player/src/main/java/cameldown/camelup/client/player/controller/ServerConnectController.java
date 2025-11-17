package cameldown.camelup.client.player.controller;

import cameldown.camelup.client.player.model.*;
import com.google.gson.JsonElement;
import cameldown.camelup.client.player.controller.utils.UiUtil;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.stage.Stage;
import javafx.util.Duration;
import cameldown.camelup.client.player.model.enums.GamePhase;
import cameldown.camelup.client.player.model.enums.PacketType;
import cameldown.camelup.client.player.model.enums.PlateletsMovingSpaces;
import cameldown.camelup.client.player.model.enums.PlayerState;
import cameldown.camelup.client.player.model.jsoninput.gamestate.FinalBet;
import cameldown.camelup.client.player.model.jsoninput.gamestate.FinalBets;
import cameldown.camelup.client.player.model.jsoninput.gamestate.RolledDice;
import cameldown.camelup.client.player.network.NetworkService;
import cameldown.camelup.client.player.network.ServerLoginService;
import cameldown.camelup.client.player.network.packet.PacketFactory;
import cameldown.camelup.client.player.network.packet.PacketProcessorService;
import cameldown.camelup.client.player.view.lobbylist.LobbyScreenView;

import java.io.IOException;
import java.util.function.Consumer;

public class ServerConnectController{
    private static ServerConnectController instance;
    private final Stage primaryStage;
    private final boolean useDummyData;
    private final ServerLoginService serverLoginService;
    private final NetworkService networkService;
    private Lobby model = new Lobby();
    private boolean lobbyListReceived = false;
    private boolean recentGamesReceived = false;
    private int clientId;
    private Timeline periodicRequestTimeline;
    private boolean periodicRequest = true;
    private LobbyScreenView lobbyScreenView;

    private ServerConnectController(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.useDummyData = Boolean.parseBoolean(System.getProperty("use.dummy.data.gen", "false"));
        this.networkService = NetworkService.getInstance();
        this.serverLoginService = new ServerLoginService(networkService);
        GameController.getInstance(primaryStage, this.model);
        setupPacketListeners();
    }

    public static synchronized ServerConnectController getInstance(Stage primaryStage) {
        if (instance == null) {
            instance = new ServerConnectController(primaryStage);
        }
        return instance;
    }

    public void connectToServer(String ip, int port, Consumer<String> callback) {
        if (useDummyData) {
            UiUtil.runLater(() -> callback.accept("Login erfolgreich (Dummy-Daten)"));
            switchToLobbyScreen(createDummyLobby());
        } else {
            serverLoginService.login(ip, port, loginMessage -> {
                UiUtil.runLater(() -> {
                    callback.accept(loginMessage);
                    if (loginMessage.startsWith("Login erfolgreich")) {
                        System.out.println("Login erfolgreich. Warte auf Listener...");
                    }
                });
            });
        }
    }

    public void registerPlayer(String name) {
        try {
            networkService.sendJSONPacket(PacketFactory.createPlayerRegistrationPacket(name));
            System.out.println("Registrierung für Spieler " + name + " gesendet.");
            Client.create(clientId, name);
        } catch (IOException e) {
            System.err.println("Fehler beim Senden des Paketes: " + e.getMessage());
        }
    }

    private void sendLobbyAndRecentGamesRequests() {
        try {
            networkService.sendJSONPacket(PacketFactory.createRequestLobbyListPacket());
            networkService.sendJSONPacket(PacketFactory.createRecentGamesRequestPacket(10));
            System.out.println("Anfragen für lobbylist und RecentGames gesendet.");
        } catch (IOException e) {
            System.err.println("Fehler beim Senden des Pakete: " + e.getMessage());
        }
    }

    private void periodicLobbyRequests() {
        if (periodicRequestTimeline != null) {
            periodicRequestTimeline.stop();
        }
        periodicRequestTimeline = new Timeline(
                new KeyFrame(Duration.seconds(15), event -> {
                    System.out.println("Send new request for Lobby updates");
                    sendLobbyAndRecentGamesRequests();
                })
        );
        periodicRequestTimeline.setCycleCount(Timeline.INDEFINITE);
        periodicRequestTimeline.play();
    }

    public void stopPeriodicRequest() {
        if (periodicRequestTimeline != null) {
            periodicRequestTimeline.stop();
            System.out.println("Periodic request timeline stopped");
        }
        periodicRequest = false;
    }

    private void setupPacketListeners() {
        PacketProcessorService.setPacketListener(PacketType.CLIENT_ACK, content -> {
            clientId = content.get("clientId").getAsInt();
            System.out.println("CLIENT_ACK empfangen: ClientID = " + clientId);
            sendLobbyAndRecentGamesRequests();
            periodicLobbyRequests();
        });

        PacketProcessorService.setPacketListener(PacketType.SUCCESS_FEEDBACK, content -> {
            boolean success = content.get("success").getAsBoolean();
            JsonElement request = content.get("request");
            System.out.println("SuccessFeedback empfangen für: " + request + ", Erfolg: " + success);
        });

        PacketProcessorService.setPacketListener(PacketType.LOBBY_LIST, content -> {
            lobbyListReceived = true;
            checkIfReadyToSwitch();
        });

        PacketProcessorService.setPacketListener(PacketType.RECENT_GAMES, content -> {
            recentGamesReceived = true;
            checkIfReadyToSwitch();
        });
    }


    private void checkIfReadyToSwitch() {
        //System.out.println(lobbyListReceived && recentGamesReceived);
        if (lobbyListReceived && recentGamesReceived) {
            System.out.println("Alle Antworten erhalten. Wechsele zur Lobby-Ansicht.");
            switchToLobbyScreen(model);
        }
    }

    private void switchToLobbyScreen(Lobby model) {
            if (lobbyScreenView == null) {
                lobbyScreenView = new LobbyScreenView(model, primaryStage);
            } else {
                lobbyScreenView.updateLobbyModel(model);
            }
        UiUtil.runLater(() -> {
            primaryStage.setScene(lobbyScreenView.getScene(primaryStage));
            primaryStage.setTitle("Lobbyscreen");
        });
    }

    public void refreshLobbyDataAndSwitch(Lobby lobby) {
        lobbyListReceived = false;
        recentGamesReceived = false;
        if (useDummyData) {
            switchToLobbyScreen(lobby);
        } else {
            // Send new requests
            sendLobbyAndRecentGamesRequests();
            periodicLobbyRequests();

            // Check listener and switch to lobby screen
            setupPacketListeners();
        }
    }

    private Lobby createDummyLobby() {

        FinalBet finalBetting1 = new FinalBet();
        finalBetting1.setCamelId(1);
        finalBetting1.setPlayerId(1);
        FinalBet finalBetting2 = new FinalBet();
        finalBetting2.setCamelId(2);
        finalBetting2.setPlayerId(2);
        FinalBet finalBetting6 = new FinalBet();
        finalBetting6.setCamelId(3);
        finalBetting6.setPlayerId(6);

        Lobby model = new Lobby();
        Game game1 = new Game(73, "game1", GamePhase.PAUSED, 5, 37, 200, 50, 120);
        game1.results.add(new GamePlayer(1, 1, "Knut", PlayerState.PLAYING));
        game1.results.add(new GamePlayer(2, 5, "Maus", PlayerState.DISCONNECTED));
        game1.results.add(new GamePlayer(3, 8, "Pipi", PlayerState.PLAYING));
        game1.results.get(0).setIsCurrentPlayer(true);
        game1.addCamel(new Camel(-1, "000000", 10));
        game1.addCamel(new Camel(-2, "FFFFFF", 10));
        for (int i = 0; i < 400; i++) {
            game1.addCamel(new Camel(i, String.format("%06X", (int) (Math.random() * 0xFFFFFF)), 10));
        }
        for (int i = 1; i < 33; i++) {
            game1.getFieldById(i).setCamels(new int[]{i, i + 33, i + 66, i + 99, i + 132, i + 165, i + 198, i + 231, i + 264, i + 297, i + 330, i + 363});
        }
        game1.getFieldById(35).setCamels(new int[]{-1, -2});
        RolledDice dice1 = new RolledDice(1, 1);
        RolledDice dice2 = new RolledDice(2, 7);
        RolledDice dice3 = new RolledDice(4, 2);
        RolledDice dice4 = new RolledDice(5, 3);
        FinalBets finalBetGame1 = new FinalBets();
        finalBetGame1.setFirstCamel(new FinalBet[]{finalBetting1, finalBetting2});
        finalBetGame1.setLastCamel(new FinalBet[]{finalBetting1});
        game1.setEndBetsFromFinalBets(finalBetGame1);
        RolledDice[] listeDiceGame1 = {dice1, dice2, dice3, dice4};
        game1.setRolledDiceInput(listeDiceGame1);
        game1.getFieldById(34).setPlatelet(new Platelet(PlateletsMovingSpaces.BACKWARD));
        game1.getFieldById(36).setPlatelet(new Platelet(PlateletsMovingSpaces.FORWARD));
        game1.setRolledDiceInput(new RolledDice[]{new RolledDice(63, 2), new RolledDice(45, 9), new RolledDice(55, 10), new RolledDice(82, 1), new RolledDice(260, 2), new RolledDice(199, 3)});


        Game game2 = new Game(53, "game2", GamePhase.CREATED, 6, 6, 20, 55, 120);
        game2.results.add(new GamePlayer(1, 10, "Knut", PlayerState.PLAYING));
        game2.results.add(new GamePlayer(2, 70, "Maus", PlayerState.PLAYING));
        game2.results.add(new GamePlayer(3, 30, "Bernd", PlayerState.PLAYING));
        game2.results.get(0).setIsCurrentPlayer(true);
        game2.addCamel(new Camel(-1, "000000", 10));
        game2.addCamel(new Camel(-2, "FFFFFF", 10));
        game2.addCamel(new Camel(0, "521C9E", 10));
        game2.addCamel(new Camel(1, "A31C35", 10));
        game2.addCamel(new Camel(2, "2E1EE0", 10));
        game2.addCamel(new Camel(3, "4BA31C", 10));
        game2.addCamel(new Camel(4, "E01ED3", 10));
        game2.addCamel(new Camel(5, "C45B16", 10));
        game2.setRolledDiceInput(new RolledDice[]{new RolledDice(1, 1), new RolledDice(2, 2)});
        game2.getFieldById(1).setCamels(new int[]{3, 1});
        game2.getFieldById(3).setCamels(new int[]{-1});
        game2.getFieldById(2).setCamels(new int[]{4, 2});
        game2.getFieldById(5).setCamels(new int[]{-2, 0, 5});
        game2.getFieldById(4).setPlatelet(new Platelet(PlateletsMovingSpaces.FORWARD));
        FinalBets finalBetGame2 = new FinalBets();
        finalBetGame2.setFirstCamel(new FinalBet[]{finalBetting1, finalBetting2});
        finalBetGame2.setLastCamel(new FinalBet[]{finalBetting1});
        game2.setEndBetsFromFinalBets(finalBetGame2);

        Game game3 = new Game(12, "game3", GamePhase.FINISHED, 6, 5, 100, 40, 120);
        game3.results.add(new GamePlayer(1, 10, "Knut", PlayerState.DISCONNECTED));
        game3.results.add(new GamePlayer(2, 60, "Maus", PlayerState.CURRENTSTAGEFORFEIT));
        game3.results.add(new GamePlayer(3, 8, "Bernd", PlayerState.GAMEFORFEIT));
        game3.results.add(new GamePlayer(4, 42, "Brot", PlayerState.PLAYING));
        game3.results.add(new GamePlayer(5, 82, "Manni", PlayerState.PLAYING));
        game3.results.add(new GamePlayer(6, 12, "Toto", PlayerState.PLAYING));

        Game game4 = new Game(72, "game4", GamePhase.PLAYING, 4, 32, 500, 20, 120);
        game4.results.add(new GamePlayer(1, 10, "Knut", PlayerState.PLAYING));
        game4.results.add(new GamePlayer(2, 60, "Maus", PlayerState.PLAYING));
        game4.results.add(new GamePlayer(3, 8, "Bernd", PlayerState.CURRENTSTAGEFORFEIT));
        game4.results.add(new GamePlayer(4, 42, "Brot", PlayerState.DISCONNECTED));
        game4.results.add(new GamePlayer(5, 82, "Manni", PlayerState.GAMEFORFEIT));
        game4.results.add(new GamePlayer(6, 12, "Toto", PlayerState.PLAYING));
        game4.results.get(0).setIsCurrentPlayer(true);
        game4.addCamel(new Camel(-1, "000000", 10));
        game4.addCamel(new Camel(-2, "FFFFFF", 10));
        for (int i = 0; i < 20; i++) {
            game4.addCamel(new Camel(i, String.format("%06X", (int) (Math.random() * 0xFFFFFF)), 10));
        }
        game4.getFieldById(1).setCamels(new int[]{3});
        game4.getFieldById(2).setCamels(new int[]{4, 2});
        game4.getFieldById(6).setCamels(new int[]{18, 0, 19});
        game4.getFieldById(5).setCamels(new int[]{1, 6, 13});
        game4.getFieldById(18).setCamels(new int[]{5, 9, 7, 8});
        game4.getFieldById(17).setCamels(new int[]{11, 12});
        game4.getFieldById(22).setCamels(new int[]{-1, 6});
        game4.getFieldById(23).setCamels(new int[]{-2, 19, 15});
        game4.getFieldById(26).setCamels(new int[]{14});
        game4.getFieldById(27).setCamels(new int[]{17});
        game4.getFieldById(30).setCamels(new int[]{10, 16});
        game4.getFieldById(7).setPlatelet(new Platelet(PlateletsMovingSpaces.FORWARD));
        game4.getFieldById(24).setPlatelet(new Platelet(PlateletsMovingSpaces.BACKWARD));
        game4.getFieldById(28).setPlatelet(new Platelet(PlateletsMovingSpaces.FORWARD));
        game4.setRolledDiceInput(new RolledDice[]{new RolledDice(1, 8), new RolledDice(2, 2), new RolledDice(8, 5), new RolledDice(7, 3), new RolledDice(19, 6), new RolledDice(3, 4)});
        FinalBets finalBetGame4 = new FinalBets();
        finalBetGame4.setFirstCamel(new FinalBet[]{});
        finalBetGame4.setLastCamel(new FinalBet[]{finalBetting6});
        game4.setEndBetsFromFinalBets(finalBetGame4);

        model.games.add(game1);
        model.games.add(game2);
        model.games.add(game3);
        model.games.add(game4);
        return model;
    }
}
