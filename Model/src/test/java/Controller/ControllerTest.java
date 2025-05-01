package Controller;

import junit.framework.TestCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import Model.*;
import Message.*;
import RMI.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ControllerTest extends TestCase {
    /**
     * Test that set the game and simulate a LOGIN
     */
    public void testStartBuildPhase() {
        // Preparo un Game vuoto per ogni test
        Game game = new Game(4, null, null); // Esempio: 4 giocatori
        Controller controller = new Controller(game);
        game.setGameState(GameState.LOGIN); //quando i player entrano mandano un joinGameMessage

        game.newPlayer("Alice"); //crea il player, il rocket e la playerboard
        game.newPlayer("Bob");
        game.newPlayer("Charlie");
        game.newPlayer("Dana");


        // Chiamo il metodo
        controller.startBuildPhase();

        // Verifico lo stato del gioco a mano
        if (game.getGameState() == GameState.BUILDING) {
            System.out.println("Test Passed: Game is in BUILDING state.");
        } else {
            System.out.println("Test Failed: Game is NOT in BUILDING state.");
        }
    }


    /**
     * Testing the pick tile case
     */
    public void testPickTileFromFaceDown() throws Exception {
        //setting the Build Phase
        Game game = new Game(4, null, null); // Esempio: 4 giocatori
        Controller controller = new Controller(game);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); //crea il player, il rocket e la playerboard
        controller.startBuildPhase();

        //Metto una tile nel mucchio a faccia in giù
        game.addAllTilesToFaceDown(List.of(new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null)));

        // Simula il messaggio per pescare una tile (da quelle a faccia in giù)
        PickTileMessage msg = new PickTileMessage("Bob", false, -1, false, -1);
        controller.onMessageReceived(msg);

        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        assertNotNull(player.getTileInHand());
        System.out.println("✅ Tile was picked and assigned.");
    }
    public void testPickTileFromFaceUp() throws Exception {
        //setting the Build Phase
        Game game = new Game(4, null, null); // Esempio: 4 giocatori
        Controller controller = new Controller(game);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); //crea il player, il rocket e la playerboard
        controller.startBuildPhase();

        //Metto una tile nel mucchio a faccia in su
        game.addToFaceUp(new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null));
        System.out.println("FaceUpTiles: " + game.getFaceUpTiles());

        // Simula il messaggio per pescare la tile
        PickTileMessage msg = new PickTileMessage("Bob", true, 0, false, -1);
        controller.onMessageReceived(msg);

        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        assertNotNull(player.getTileInHand());
        System.out.println("✅ Tile was picked and assigned.");
    }
    public void testPickTileFromStock() throws Exception {
        //setting the Build Phase
        Game game = new Game(4, null, null); // Esempio: 4 giocatori
        Controller controller = new Controller(game);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); //crea il player, il rocket e la playerboard
        controller.startBuildPhase();

        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        //Metto una tile dallo Stock
        player.getMyBoard().addToStock(new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null));
        System.out.println("FaceUpTiles: " + game.getFaceUpTiles());

        // Simula il messaggio per pescare la tile
        PickTileMessage msg = new PickTileMessage("Bob", false, -1, true, 0);
        controller.onMessageReceived(msg);

        assertNotNull(player.getTileInHand());
        System.out.println("✅ Tile was picked and assigned.");
    }

    /**
     * Testing the decision
     */
    public void testTileDecision_Discard() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); //crea il player, il rocket e la playerboard
        controller.startBuildPhase();
        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        // Diamo una tile al giocatore
        Tile tile = new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null);
        player.setTileInHand(tile);

        // Manda la decisione di scartare
        TileDecisionResponseMessage msg = new TileDecisionResponseMessage("Bob", TileDecisionType.DISCARD, tile);
        controller.onMessageReceived(msg);

        // Controlla che la tile sia stata messa tra le faceUp
        assertTrue(game.getFaceUpTiles().contains(tile));
        assertNull(player.getTileInHand());
        System.out.println("✅ Tile discarded successfully.");
    }
    public void testTileDecision_RESERVE() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); //crea il player, il rocket e la playerboard
        controller.startBuildPhase();
        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        // Diamo una tile al giocatore
        Tile tile = new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null);
        player.setTileInHand(tile);

        // Manda la decisione di scartare
        TileDecisionResponseMessage msg = new TileDecisionResponseMessage("Bob", TileDecisionType.RESERVE, tile);
        controller.onMessageReceived(msg);

        // Controlla che la tile sia nello stock e non più in mano
        Tile[] stock = player.getMyBoard().getStockInitialArray();
        assertTrue(stock[0] == tile || stock[1] == tile);
        assertNull(player.getTileInHand());
        System.out.println("✅ Tile reserved successfully.");
    }
    public void testTileDecision_PLACE() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); //crea il player, il rocket e la playerboard
        controller.startBuildPhase();
        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        // Diamo una tile al giocatore
        Tile tile = new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null);
        player.setTileInHand(tile);

        // Manda la decisione di scartare
        TileDecisionResponseMessage msg = new TileDecisionResponseMessage("Bob", TileDecisionType.PLACE, tile);
        controller.onMessageReceived(msg);

        // La tile dovrebbe essere ancora in mano (si aspetta solo che venga piazzata)
        assertEquals(tile, player.getTileInHand());
        System.out.println("✅ Tile placement initiated.");
    }

    public void testPlaceTileSuccessfully() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob");
        controller.startBuildPhase();
        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        // Assegna una tile al giocatore
        Tile tile = new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null);
        player.setTileInHand(tile);

        // Posizione non valida
        //int row = 0;
        //int col = 0;

        //Posizione valida
        int row = 8;
        int col = 8;

        // Invia messaggio di piazzamento
        TilePlacementResponseMessage placementMessage = new TilePlacementResponseMessage("Bob", row, col);
        controller.onMessageReceived(placementMessage);

        // Verifica che la tile sia stata piazzata nella matrice
        assertEquals(tile, player.getMyBoard().getMatrixBoard()[row][col]);
        assertNull(player.getTileInHand());
        System.out.println("✅ Tile placed successfully at (" + row + ", " + col + ")");
    }


    public void testRotateTileInHand() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob");
        controller.startBuildPhase();
        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        // Crea una tile con connettori noti
        int[] originalConnectors = {0, 1, 2, 3};
        Tile tile = new Pipe(originalConnectors.clone(), -1, -1, null);  // copia per confronto
        player.setTileInHand(tile);

        // Invia messaggio ROTATE_TILE
        Message rotateMessage = new Message("Bob", MessageType.ROTATE_TILE);
        controller.onMessageReceived(rotateMessage);

        // Connettori attesi dopo rotazione a destra: {3, 0, 1, 2}
        int[] expected = {3, 0, 1, 2};
        assertArrayEquals(expected, tile.getConnectors());
    }

    public void testOptionalFlipHourglass() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob");
        controller.startBuildPhase();

//        //Waiting
//        Thread.sleep(10_000);
//
//        // ✅ TEST PRIMO OPTIONAL FLIP
//        // Flip opzionale (sarà il secondo flip)
//        controller.onMessageReceived(new FlipHourglassMessage("Bob"));
//        assertEquals(2, game.getBoard().getHourglassFlip());
//        assertEquals(GameState.BUILDING, game.getGameState());
//        System.out.println("✅ Flip 2 done, game still in BUILDING phase");

        //Waiting
        Thread.sleep(10_000);

        // ✅ TEST PLAYER FINISCE → raggiunge il 3° flip → fase di volo
        controller.onMessageReceived(new FinishedBuildingMessage("Bob"));
        //assertEquals(3, game.getBoard().getHourglassFlip());
        //Waiting
        Thread.sleep(10_000);
        assertEquals(GameState.FLIGHT, game.getGameState());
        System.out.println("✅ Flip 3 done, game transitioned to FLIGHT phase");
    }

    public void testStartFlightPhase_preparePlayerForGame() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Alice");
        game.newPlayer("Bob");
        controller.startBuildPhase();

        Thread.sleep(5_000);
        controller.onMessageReceived(new FinishedBuildingMessage("Bob"));
        Thread.sleep(5_000);

        game.getBoard().printPathArray();
        for(Rocket r: game.getBoard().getRocketArray()){
            System.out.println(r.getRocketPlayer().getNickname()+" is "+ r.getRocketPlayer().getColor());
        }
    }
    public void testDRAWCARD() throws Exception {
        Game game = new Game(2, null, null);
        Controller controller = new Controller(game);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Alice");
        game.newPlayer("Bob");
        controller.startBuildPhase();

        Thread.sleep(4_000);
        controller.onMessageReceived(new FinishedBuildingMessage("Bob"));
        Thread.sleep(4_000);

        controller.onMessageReceived(new DrawCardMessage("Bob"));
        controller.onMessageReceived(new BooleanResponseMessage("Bob", true));
        controller.onMessageReceived(new WhichPlanetResponseMessage("Bob", 1));

    }


}
