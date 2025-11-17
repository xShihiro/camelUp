package cameldown.camelup.server.game.mapper;

import cameldown.camelup.interfacedefinition.game.v3.GameState;
import cameldown.camelup.server.game.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class GameStateMapperTest {

    private GameStateMapper gameStateMapper;
    private Game mockGame;

    @BeforeEach
    void setUp() {
        gameStateMapper = new GameStateMapper();
        mockGame = Mockito.mock(Game.class);
    }

    @Test
    void map_shouldMapGameToGameState() {
        // Setup mock game object with necessary data
        Mockito.when(mockGame.getGamePhase()).thenReturn(GamePhase.PLAYING);
        Mockito.when(mockGame.getFields()).thenReturn(Collections.emptyList());
        Mockito.when(mockGame.getForwardCamels()).thenReturn(Collections.emptyList());
        Mockito.when(mockGame.getConfig()).thenReturn(new GameConfiguration(10, 5, 3, 3, 60, IllegalMovePenalty.FORFEIT_GAME, 5, 30, 4, 4));
        Mockito.when(mockGame.getTurns()).thenReturn(3);
        Mockito.when(mockGame.getCamelActions()).thenReturn(new ArrayList<>());

        GameState gameState = gameStateMapper.map(mockGame);

        assertNotNull(gameState);
        assertEquals(GameState.GamePhase.PLAYING, gameState.getGamePhase());
        assertTrue(gameState.getBoardSpaces().isEmpty());
        assertTrue(gameState.getBettingCards().isEmpty());
        assertNotNull(gameState.getGameConfig());
        assertEquals(3, gameState.getTurns());
        assertTrue(gameState.getRolledDice().isEmpty());
    }

    @Test
    void map_shouldMapGameToGameStatePlaying() {
        Mockito.when(mockGame.getGamePhase()).thenReturn(GamePhase.VISUALIZING);

        Camel camel1 = new Camel(1, "grün", Direction.FORWARD);
        Camel camel2 = new Camel(2, "gelb", Direction.FORWARD);
        Camel camel3 = new Camel(3, "blau", Direction.FORWARD);
        Camel camelB1 = new Camel(-1, "weiß", Direction.BACKWARD);
        Camel camelB2 = new Camel(-2, "schwarz", Direction.BACKWARD);

        List<Camel> camelList1 = new ArrayList<>();
        List<Camel> camelList2 = new ArrayList<>();
        List<Camel> camelList3 = new ArrayList<>();

        camelList1.add(camel1);
        camelList1.add(camel2);
        camelList2.add(camel3);
        camelList2.add(camelB1);
        camelList3.add(camelB2);

        CamelStack camelStack1 = new CamelStack(camelList1);
        CamelStack camelStack2 = new CamelStack(camelList2);
        CamelStack camelStack3 = new CamelStack(camelList3);

        Field field1 = new Field(1);
        Field field2 = new Field(2);
        Field field3 = new Field(3);

        field1.getCamelStack().putOnTop(camelStack1);
        field2.getCamelStack().putOnTop(camelStack2);
        field3.getCamelStack().putOnTop(camelStack3);

        List<Field> fieldListe = new ArrayList<Field>();
        fieldListe.add(field1);
        fieldListe.add(field2);
        fieldListe.add(field3);
        Mockito.when(mockGame.getFields()).thenReturn(fieldListe);

        Map<Integer, Camel> forwardListe = new HashMap<>();
        forwardListe.put(1, camel1);
        forwardListe.put(2, camel2);
        forwardListe.put(3, camel3);
        Mockito.when(mockGame.getForwardCamels()).thenReturn(Collections.unmodifiableCollection(forwardListe.values()));

        Map<Integer, Camel> allCamels = new HashMap();
        allCamels.put(1, camel1);
        allCamels.put(2, camel2);
        allCamels.put(3, camel3);
        allCamels.put(4, camelB2);
        allCamels.put(5, camelB1);
        Mockito.when(mockGame.getCamels()).thenReturn(Collections.unmodifiableCollection(allCamels.values()));

        Player player1 = new Player(1, "a");
        Player player2 = new Player(2, "b");
        Player player3 = new Player(3, "c");

        List<Player> playerQueue = new ArrayList<>();
        playerQueue.add(player1);
        playerQueue.add(player1);
        playerQueue.add(player1);
        Mockito.when(mockGame.getPlayers()).thenReturn(playerQueue);

        Mockito.when(mockGame.getForwardCamels()).thenReturn(Collections.emptyList());
        Mockito.when(mockGame.getForwardCamels()).thenReturn(Collections.emptyList());
        Mockito.when(mockGame.getConfig()).thenReturn(new GameConfiguration(10, 5, 3, 3, 60, IllegalMovePenalty.FORFEIT_GAME, 5, 30, 4, 4));
        Mockito.when(mockGame.getTurns()).thenReturn(3);
        Mockito.when(mockGame.getCamelActions()).thenReturn(new ArrayList<>());
    }
}
