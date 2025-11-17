package cameldown.camelup.server.game.mapper;

import cameldown.camelup.interfacedefinition.game.v3.Player;
import cameldown.camelup.interfacedefinition.game.v3.*;
import cameldown.camelup.server.application.PacketMapper;
import cameldown.camelup.server.game.domain.Camel;
import cameldown.camelup.server.game.domain.*;

import java.util.*;
import java.util.stream.Collectors;


/**
 * Converts GameState packets to Game
 */
public class GameStateMapper implements PacketMapper<Game, GameState> {

    /**
     * Creates a client specific game state, containing client secret values f.e. {@link BettingCard}
     *
     * @param game      the game to map
     * @param clientIds the clients of the game
     * @return map of client id's and their corresponding game state
     */
    public Map<Integer, GameState> mapForClients(final Game game, final Set<Integer> clientIds) {
        try {
            game.lock();
            var map = new HashMap<Integer, GameState>();
            clientIds.forEach(clientId -> map.put(clientId, mapGame(game, clientId)));
            return map;
        } finally {
            game.unlock();
        }
    }

    /**
     * @param game the game to map
     * @return a universal usable {@link GameState} which doesn't contain any client secret values, f.e. no {@link BettingCard}
     */
    @Override
    public GameState map(final Game game) {
        try {
            game.lock();
            return mapGame(game, -1); // invalid client id so no betting slips are getting mapped
        } finally {
            game.unlock();
        }
    }

    /**
     * Converts an internal {@link Game} object into a {@link GameState} object that
     * is suitable for the client. This method transforms, filters, and aggregates
     * all relevant game data, ensuring that the resulting {@link GameState} contains
     * all necessary information for client-side display.
     *
     * @param game     The internal {@link Game} object representing the current state of the game.
     * @param clientId The unique ID of the client player for whom the game state is being adapted.
     * @return A new {@link GameState} object containing all relevant information
     *         needed by the client.
     */
    private GameState mapGame(final Game game, final int clientId) {
        return GameState.builder()
            .withGamePhase(convertGamePhase(game.getGamePhase()))
            .withBoardSpaces(convertFields(game.getFields()))
            .withBettingCards(getNumberOfRemainingBettingSlipsPerCamel(game.getForwardCamels()))
            .withGameConfig(convertGameConfiguration(game))
            .withRounds(game.getTurns())
            .withFinalBets(convertFinishCard(game.getLoserFinishCardsStack(), game.getWinnerFinishCardsStack(), clientId))
            .withRolledDice(convertCamelActions(game.getCamelActions()))
            .withMoveTimeRemaining(game.getPlayerTime())
            .withGameDuration(game.getGameTime())
            .withPlayers(convertPlayers(game.getPlayers()))
            .build();
    }


    /**
     * Converts a {@link Game} configuration into a client-ready {@link GameConfig} object.
     * This method extracts and transforms all the relevant configuration parameters so that they can
     * be easily interpreted and displayed by the client.
     *
     * @param domainGame The {@link Game} object whose configuration needs to be converted.
     * @return A {@link GameConfig} object representing the game’s configuration in a client-friendly format.
     */
    private GameConfig convertGameConfiguration(final Game domainGame) {
        var domainConfig = domainGame.getConfig();
        return GameConfig.builder()
            .withVisualizationTime(domainConfig.getVisualizationTime())
            .withNumberOfBettingsCards(domainConfig.getNumberOfBettingSlipsPerCamel())
            .withDiceFaces(domainConfig.getMaxDiceRollResult())
            .withMaxGameDuration(domainConfig.getMaxGameDuration())
            .withMaxRounds(domainConfig.getMaxTurns())
            .withIllegalMovePenalty(convertIllegalMovePenalty(domainConfig.getIllegalMovePenalty()))
            .withNumberOfSpaces(domainConfig.getNumberOfFields())
            .withPlayerCount(domainConfig.getMaxPlayerCount())
            .withCamels(convertCamels(domainGame.getCamels()))
            .withThinkingTime(domainConfig.getThinkingTime())
            .build();
    }

    public static GameConfig configFromValues(
        final int visualizationTime,
        final int numberOfBettingsCards,
        final int diceFaces,
        final int maxGameDuration,
        final int maxRounds,
        final IllegalMovePenalty IllegalMovePenalty,
        final int numberOfSpaces,
        final int playerCount,
        final Camels camels,
        final int thinkingTime
    ) {
        return GameConfig.builder()
            .withVisualizationTime(visualizationTime)
            .withNumberOfBettingsCards(numberOfBettingsCards)
            .withDiceFaces(diceFaces)
            .withMaxGameDuration(maxGameDuration)
            .withMaxRounds(maxRounds)
            .withIllegalMovePenalty(convertIllegalMovePenalty(IllegalMovePenalty))
            .withNumberOfSpaces(numberOfSpaces)
            .withPlayerCount(playerCount)
            .withCamels(convertCamels(camels.getAllCamels()))
            .withThinkingTime(thinkingTime)
            .build();
    }

    private static GameConfig.IllegalMovePenalty convertIllegalMovePenalty(final IllegalMovePenalty domainIllegalMovePenalty) {
        return switch (domainIllegalMovePenalty) {
            case FORFEIT_GAME -> GameConfig.IllegalMovePenalty.FORFEIT_GAME;
            case FORFEIT_CURRENT_STAGE -> GameConfig.IllegalMovePenalty.FORFEIT_CURRENT_STAGE;
        };
    }

    public static IllegalMovePenalty illegalMovePenaltyFrom(GameConfig.IllegalMovePenalty penalty) {
        return switch (penalty) {
            case GameConfig.IllegalMovePenalty.FORFEIT_GAME ->  IllegalMovePenalty.FORFEIT_GAME;
            case GameConfig.IllegalMovePenalty.FORFEIT_CURRENT_STAGE -> IllegalMovePenalty.FORFEIT_CURRENT_STAGE;
        };
    }


    /**
     * Converts a collection of {@link Camel} objects into a set of
     * interface-level {@link cameldown.camelup.interfacedefinition.game.v3.Camel} objects.
     * This method ensures that each domain camel is transformed into a format suitable
     * for client-side representation.
     *
     * @param domainCamels A collection of camel entities.
     * @return A set of camel objects in the interface definition, ready for client-side use.
     */
    public static Set<cameldown.camelup.interfacedefinition.game.v3.Camel> convertCamels(final Collection<Camel> domainCamels) {
        var interfaceCamels = new HashSet<cameldown.camelup.interfacedefinition.game.v3.Camel>();
        for (Camel domainCamel : domainCamels) {
            interfaceCamels.add(convertCamel(domainCamel));
        }
        return interfaceCamels;
    }


    /**
     * Converts a {@link Camel} object into its interface-level
     * {@link cameldown.camelup.interfacedefinition.game.v3.Camel} counterpart.
     * This method transfers the essential attributes (such as color and ID)
     * so that the client can properly identify and represent the camel.
     *
     * @param domainCamel The camel object to be converted.
     * @return A new {@link cameldown.camelup.interfacedefinition.game.v3.Camel}
     *         object that reflects the domain camel’s data in a client-friendly format.
     */
    private static cameldown.camelup.interfacedefinition.game.v3.Camel convertCamel(final Camel domainCamel) {
        return cameldown.camelup.interfacedefinition.game.v3.Camel.builder()
            .withColor(domainCamel.getColor())
            .withId(domainCamel.getId())
            .build();
    }

    public static Camel fromInterfaceCamel(final cameldown.camelup.interfacedefinition.game.v3.Camel camel) {
        var camelId = camel.getId();
        var direction = camelId == -1 || camelId == -2 ? Direction.BACKWARD : Direction.FORWARD;
        return new Camel(camelId, camel.getColor(), direction);
    }


    /**
     * Retrieves the number of remaining betting slips for each camel and converts
     * these into a list of {@link BettingCard} objects that the client can easily interpret.
     *
     * @param domainForwardCamels An iterable collection of camels representing forward-moving camels.
     * @return A list of {@link BettingCard} objects, each corresponding to a camel's remaining betting slips.
     */
    private List<BettingCard> getNumberOfRemainingBettingSlipsPerCamel(Iterable<Camel> domainForwardCamels) {
        var interfaceBettingCards = new ArrayList<BettingCard>();
        for (Camel camel : domainForwardCamels) {
            interfaceBettingCards.add(getNumberOfRemainingBettingSlipsOfCamel(camel));
        }
        return interfaceBettingCards;
    }


    /**
     * Creates a {@link BettingCard} object representing the remaining number of
     * betting slips for a specific camel. This method extracts the camel's ID
     * and the count of its available betting slips so that the client can easily
     * display the camel’s betting information.
     *
     * @param domainCamel The camel object.
     * @return A new {@link BettingCard} object containing the camel’s ID and the
     * count of its remaining betting slips in a client-ready format.
     */
    private BettingCard getNumberOfRemainingBettingSlipsOfCamel(final Camel domainCamel) {
        return BettingCard.builder()
            .withAmount(domainCamel.getBettingSlips().size())
            .withCamelId(domainCamel.getId())
            .build();
    }


    /**
     * Converts a  {@link GamePhase} into the corresponding
     * {@link GameState.GamePhase} used by the client.
     * This method ensures that the client receives a well-defined and known phase type
     * that matches the current state of the game.
     *
     * @param domainPhase The game phase to convert.
     * @return The corresponding {@link GameState.GamePhase} that the client can interpret.
     * @throws RuntimeException if the provided domain game phase is unknown.
     */
    private GameState.GamePhase convertGamePhase(final GamePhase domainPhase) {
        return switch (domainPhase) {
            case CREATED -> GameState.GamePhase.CREATED;
            case PLAYING -> GameState.GamePhase.PLAYING;
            case VISUALIZING -> GameState.GamePhase.VISUALIZING;
            case PAUSED -> GameState.GamePhase.PAUSED;
            case FINISHED -> GameState.GamePhase.FINISHED;
            default -> throw new RuntimeException("Unknown GamePhase " + domainPhase);
        };
    }


    /**
     * Converts a list of {@link Field} objects into a list of
     * {@link BoardSpace} objects. This method ensures that
     * each field’s data is transformed into a client-friendly format that can
     * be easily displayed and understood by the player.
     *
     * @param domainFields A list of fields to be converted.
     * @return A list of {@link BoardSpace} objects representing the game board layout
     *         in a client-readable format.
     */
    private List<BoardSpace> convertFields(final List<Field> domainFields) {
        List<BoardSpace> interfaceFields = new ArrayList<>(domainFields.size());
        for (Field domainField : domainFields) {
            interfaceFields.add(convertField(domainField));
        }
        return interfaceFields;
    }


    /**
     * Converts a single {@link Field} into a client-readable {@link BoardSpace}.
     * This involves mapping the field number, spectator card, and any camels present on that field
     * so that the client can properly display the board’s state.
     *
     * @param field The  field to be converted.
     * @return A {@link BoardSpace} object containing the field’s ID, its spectator card (if any),
     *         and a list of IDs representing the camels currently on this field.
     */
    private BoardSpace convertField(final Field field) {
        return BoardSpace.builder()
            .withSpaceId(field.getFieldNumber())
            .withPlayerCard(convertSpectatorCard(field.getSpectatorCard()))
            .withCamelIds(convertCamelStack(field.getCamelStack()))
            .build();
    }


    /**
     * Converts a {@link SpectatorCard} into a {@link PlayerCard} object
     * that can be understood by the client. If no spectator card is present
     * (i.e., the input is null), this method returns null.
     *
     * @param domainSpectatorCard The spectator card object, or null if none is set.
     * @return A corresponding {@link PlayerCard} representing the spectator card’s owner
     *         and the direction/spaces moved, or null if no spectator card is present.
     */
    private PlayerCard convertSpectatorCard(final SpectatorCard domainSpectatorCard) {
        if (domainSpectatorCard == null) {
            return null;
        }
        return PlayerCard.builder()
            .withPlayerId(domainSpectatorCard.owner().getId())
            .withSpacesMoved(domainSpectatorCard.direction() == Direction.FORWARD ? 1 : -1)
            .build();
    }


    /**
     * Converts a {@link CamelStack} into a {@link LinkedHashSet} of camel IDs.
     * The order of camels in the stack is preserved, ensuring the client can
     * accurately represent the arrangement of camels on a field.
     *
     * @param domainCamelStack The camel stack to convert.
     * @return A {@link LinkedHashSet} of integers, each representing a camel’s ID in the order they appear in the stack.
     */
    private LinkedHashSet<Integer> convertCamelStack(final CamelStack domainCamelStack) {
        var interfaceStack = new LinkedHashSet<Integer>();
        for (Camel camel : domainCamelStack.getCamels()) {
            interfaceStack.add(camel.getId());
        }
        return interfaceStack;
    }


    /**
     * Converts a list of {@link CamelAction} objects into a {@link LinkedHashSet} of {@link RolledDice} objects.
     * This ensures that the sequence of actions is preserved, allowing the client to
     * accurately represent which dice have been rolled and in what order.
     *
     * @param listCamelAction The list of camel actions to convert.
     * @return A {@link LinkedHashSet} of {@link RolledDice} objects representing the rolled dice actions.
     */
    private HashSet convertCamelActions(final ArrayList<CamelAction> listCamelAction) {
        var listDiceSet = new LinkedHashSet<RolledDice>();
        for (CamelAction action : listCamelAction) {
            listDiceSet.add(convertCamelActionToRolledDice(action));
        }
        return listDiceSet;
    }


    /**
     * Converts a single {@link CamelAction} into a {@link RolledDice} object.
     * This process extracts the camel’s ID and the number of moves made, allowing the client
     * to understand the outcome of a single dice roll in the game’s representation.
     *
     * @param action The camel action to be converted.
     * @return A {@link RolledDice} object that captures the camel’s ID and the number of steps moved.
     */
    private RolledDice convertCamelActionToRolledDice(final CamelAction action) {
        return RolledDice.builder()
            .withCamelId(action.camel().getId())
            // Inteface Doc Version 2.0.0 says
            // "Die gewürfelte Augenzahl ist per Definitionem eine Ganzzahl, die größer oder gleich 1 ist."
            // The rolled number of pins is per definition an integer, that is greater or equal to one.
            .withNumber(action.moves())
            .build();
    }


    /**
     * Converts lists of {@link FinishCard} objects into a {@link FinalBets} representation.
     * This method extracts the IDs of players who bet on the winning or losing camel, allowing
     * the client to see which players have placed these final bets.
     *
     * @param loser  A list of {@link FinishCard} objects representing bets on the losing camel.
     * @param winner A list of {@link FinishCard} objects representing bets on the winning camel.
     * @return A {@link FinalBets} object containing the IDs of the players who bet on the winning and losing camels.
     */
    private FinalBets convertFinishCard(ArrayList<FinishCard> loser, ArrayList<FinishCard> winner, int clientId) {
        var loserBets = loser.stream()
            .map(finishCard -> toPlayerFinalBet(finishCard, clientId))
            .collect(Collectors.toList());
        var winnerBets = winner.stream()
            .map(finishCard -> toPlayerFinalBet(finishCard, clientId))
            .collect(Collectors.toList());

        return FinalBets.builder()
            .withFirstCamel(winnerBets)
            .withLastCamel(loserBets)
            .build();
    }

    private PlayerFinalBet toPlayerFinalBet(final FinishCard finishCard, final int clientId) {
        return PlayerFinalBet.builder()
            .playerId(finishCard.player().getId())
            .camelId(getGetPlayerFinalBetCamelId(finishCard, clientId))
            .build();
    }

    private static Integer getGetPlayerFinalBetCamelId(final FinishCard finishCard, final int clientId) {
        final var playerId = finishCard.player().getId();
        if (clientId == playerId) {
            // final bets camelId's are only visible to the belonging player client
            return finishCard.camel().getId();
        }

        return null;
    }


    /**
     * Converts a list of {@link cameldown.camelup.server.game.domain.Player} objects
     * into a list of {@link cameldown.camelup.interfacedefinition.game.v3.Player} objects.
     * The resulting list can be easily understood and displayed by the client.
     * The client ID parameter can be used to identify the current player, allowing the client
     * to highlight or differentiate that player’s information if needed.
     *
     * @param playerList A list of players to convert.
     * @return An {@link ArrayList} of interface-level {@link cameldown.camelup.interfacedefinition.game.v3.Player} objects.
     */
    private ArrayList<cameldown.camelup.interfacedefinition.game.v3.Player> convertPlayers(List<cameldown.camelup.server.game.domain.Player> playerList) {
        var interfacePlayers = new ArrayList<cameldown.camelup.interfacedefinition.game.v3.Player>();
        for (cameldown.camelup.server.game.domain.Player logicPlayer : playerList) {
            interfacePlayers.add(convertPlayer(logicPlayer));
        }
        return interfacePlayers;
    }


    /**
     * Converts a {@link cameldown.camelup.server.game.domain.Player} object
     * into a {@link cameldown.camelup.interfacedefinition.game.v3.Player} object.
     * This method transfers essential player data, such as the player's name,
     * current state, available betting cards, and money, into a format that the client
     * can easily interpret and display.
     *
     * @param player   The player object to convert.
     * @return A {@link cameldown.camelup.interfacedefinition.game.v3.Player} object with the
     *         player's data ready for client-side display.
     */
    private cameldown.camelup.interfacedefinition.game.v3.Player convertPlayer(cameldown.camelup.server.game.domain.Player player) {
        return cameldown.camelup.interfacedefinition.game.v3.Player.builder()
            .withBettingCards(convertPlayerBettingCards(player.getBettingSlips()))
            .withMoney(player.getCoins())
            .withName(player.getName())
            .withPlayerId(player.getId())
            .withState(mapPlayerState(player.getState()))
            .build();
    }


    /**
     * Converts a {@link cameldown.camelup.server.game.domain.Player.State}
     * into the corresponding {@link Player.State}. This ensures the client
     * receives a well-defined and known player state that matches the current status
     * of the player within the game.
     *
     * @param state The player state to convert.
     * @return The corresponding {@link Player.State} for client-side representation.
     * @throws RuntimeException if the provided player state is unknown.
     */
    private Player.State mapPlayerState(final cameldown.camelup.server.game.domain.Player.State state) {
        return switch (state) {
            case CURRENT_STAGE_FORFEIT -> Player.State.CURRENT_STAGE_FORFEIT;
            case PLAYING -> Player.State.PLAYING;
            case GAME_FORFEIT -> Player.State.GAME_FORFEIT;
            case DISCONNECTED -> Player.State.DISCONNECTED;
            default -> throw new RuntimeException("Unknown PlayerState " + state);
        };
    }


    /**
     * Converts a list of {@link BettingSlip} objects into a
     * {@link LinkedHashSet} of {@link PlayerBettingCard} objects.
     * This method ensures each betting slip is transformed into a client-friendly format
     * and inserted into a set that maintains the insertion order.
     *
     * @param playerBets A list of the player’s current betting slips.
     * @return A {@link LinkedHashSet} of {@link PlayerBettingCard} objects representing
     *         the betting slips for client-side display.
     */
    private LinkedHashSet<PlayerBettingCard> convertPlayerBettingCards(ArrayList<BettingSlip> playerBets) {
        var bettingsCards = new LinkedHashSet<PlayerBettingCard>();
        for (BettingSlip slip : playerBets) {
            bettingsCards.add(convertPlayerBettingCard(slip));
        }
        return bettingsCards;
    }


    /**
     * Converts a {@link BettingSlip} into a {@link PlayerBettingCard} object.
     * This transformation extracts the camel ID and the slip’s value, allowing the client
     * to understand how much a particular betting slip is worth.
     *
     * @param slip The betting slip to be converted.
     * @return A {@link PlayerBettingCard} object containing the camel’s ID and the betting slip’s value.
     */
    private PlayerBettingCard convertPlayerBettingCard(BettingSlip slip) {
        return PlayerBettingCard.builder()
            .withCamelId(slip.camel().getId())
            .withWorth(slip.value())
            .build();
    }
}
