package Controller;

import junit.framework.TestCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import Model.*;
import Message.*;
//import RMI.*;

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
        controller.setLearningFlight(false);
        game.setController(controller);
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
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); //crea il player, il rocket e la playerboard
        controller.startBuildPhase();

        //Metto una tile nel mucchio a faccia in giù
        game.addAllTilesToFaceDown(List.of(new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null, null)));

        // Simula il messaggio per pescare una tile (da quelle a faccia in giù)
        PickTileMessage msg = new PickTileMessage("Bob", false, -1, false, -1);
        controller.onMessageReceived(msg, null);

        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        assertNotNull(player.getTileInHand());
        System.out.println("✅ Tile was picked and assigned.");
    }
    public void testPickTileFromFaceUp() throws Exception {
        //setting the Build Phase
        Game game = new Game(4, null, null); // Esempio: 4 giocatori
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); //crea il player, il rocket e la playerboard
        controller.startBuildPhase();

        //Metto una tile nel mucchio a faccia in su
        game.addToFaceUp(new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null,null));
        System.out.println("FaceUpTiles: " + game.getFaceUpTiles());

        // Simula il messaggio per pescare la tile
        PickTileMessage msg = new PickTileMessage("Bob", true, 0, false, -1);
        controller.onMessageReceived(msg, null);

        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        assertNotNull(player.getTileInHand());
        System.out.println("✅ Tile was picked and assigned.");
    }
    public void testPickTileFromStock() throws Exception {
        //setting the Build Phase
        Game game = new Game(4, null, null); // Esempio: 4 giocatori
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); //crea il player, il rocket e la playerboard
        controller.startBuildPhase();

        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        //Metto una tile dallo Stock
        player.getMyBoard().addToStock(new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null,null));
        System.out.println("FaceUpTiles: " + game.getFaceUpTiles());

        // Simula il messaggio per pescare la tile
        PickTileMessage msg = new PickTileMessage("Bob", false, -1, true, 0);
        controller.onMessageReceived(msg, null);

        assertNotNull(player.getTileInHand());
        System.out.println("✅ Tile was picked and assigned.");
    }

    /**
     * Testing the decision
     */
    public void testTileDecision_Discard() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); //crea il player, il rocket e la playerboard
        controller.startBuildPhase();
        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        // Diamo una tile al giocatore
        Tile tile = new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null,null);
        player.setTileInHand(tile);

        // Manda la decisione di scartare
        TileDecisionResponseMessage msg = new TileDecisionResponseMessage("Bob", TileDecisionType.DISCARD, tile.toString());
        controller.onMessageReceived(msg, null);

        // Controlla che la tile sia stata messa tra le faceUp
        assertTrue(game.getFaceUpTiles().contains(tile));
        assertNull(player.getTileInHand());
        System.out.println("✅ Tile discarded successfully.");
    }

    public void testTileDecision_RESERVE() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); //crea il player, il rocket e la playerboard
        controller.startBuildPhase();
        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        // Diamo una tile al giocatore
        Tile tile = new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null,null);
        player.setTileInHand(tile);

        // Manda la decisione di scartare
        TileDecisionResponseMessage msg = new TileDecisionResponseMessage("Bob", TileDecisionType.RESERVE, tile.toString());
        controller.onMessageReceived(msg, null);

        // Controlla che la tile sia nello stock e non più in mano
        Tile[] stock = player.getMyBoard().getStockInitialArray();
        assertTrue(stock[0] == tile || stock[1] == tile);
        assertNull(player.getTileInHand());
        System.out.println("✅ Tile reserved successfully.");
    }
    public void testTileDecision_PLACE() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); //crea il player, il rocket e la playerboard
        controller.startBuildPhase();
        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        // Diamo una tile al giocatore
        Tile tile = new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null,null);
        player.setTileInHand(tile);

        // Manda la decisione di scartare
        TileDecisionResponseMessage msg = new TileDecisionResponseMessage("Bob", TileDecisionType.PLACE, tile.toString());
        controller.onMessageReceived(msg, null);

        // La tile dovrebbe essere ancora in mano (si aspetta solo che venga piazzata)
        assertEquals(tile, player.getTileInHand());
        System.out.println("✅ Tile placement initiated.");
    }

    public void testPlaceTileSuccessfully() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob");
        controller.startBuildPhase();
        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        // Assegna una tile al giocatore
        Tile tile = new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null,null);
        player.setTileInHand(tile);

        // Posizione non valida
        //int row = 0;
        //int col = 0;

        //Posizione valida
        int row = 8;
        int col = 8;

        // Invia messaggio di piazzamento
        TilePlacementResponseMessage placementMessage = new TilePlacementResponseMessage("Bob", row, col);
        controller.onMessageReceived(placementMessage, null);

        // Verifica che la tile sia stata piazzata nella matrice
        assertEquals(tile, player.getMyBoard().getMatrixBoard()[row][col]);
        assertNull(player.getTileInHand());
        System.out.println("✅ Tile placed successfully at (" + row + ", " + col + ")");
    }


    public void testRotateTileInHand() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob");
        controller.startBuildPhase();
        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        // Crea una tile con connettori noti
        int[] originalConnectors = {0, 1, 2, 3};
        Tile tile = new Pipe(originalConnectors.clone(), -1, -1, null,null);  // copia per confronto
        player.setTileInHand(tile);

        // Invia messaggio ROTATE_TILE
        Message rotateMessage = new Message("Bob", MessageType.ROTATE_TILE);
        controller.onMessageReceived(rotateMessage, null);

        // Connettori attesi dopo rotazione a destra: {3, 0, 1, 2}
        int[] expected = {3, 0, 1, 2};
        assertArrayEquals(expected, tile.getConnectors());
    }

    public void testOptionalFlipHourglass() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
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
        controller.onMessageReceived(new FinishedBuildingMessage("Bob"), null);
        //assertEquals(3, game.getBoard().getHourglassFlip());
        //Waiting
        Thread.sleep(10_000);
        assertEquals(GameState.FLIGHT, game.getGameState());
        System.out.println("✅ Flip 3 done, game transitioned to FLIGHT phase");
    }

    public void testStartFlightPhase_preparePlayerForGame() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Alice");
        game.newPlayer("Bob");
        controller.startBuildPhase();

        Thread.sleep(5_000);
        controller.onMessageReceived(new FinishedBuildingMessage("Bob"), null);
        Thread.sleep(5_000);

        game.getBoard().printPathArray();
        for(Rocket r: game.getBoard().getRocketArray()){
            System.out.println(r.getRocketPlayer().getNickname()+" is "+ r.getRocketPlayer().getColor());
        }
    }
    public void testDRAWCARD() throws Exception {
        Game game = new Game(2, null, null);
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Alice");
        game.newPlayer("Bob");
        controller.startBuildPhase();

        Thread.sleep(4_000);
        setShip(game, 0);//bob
        setShip(game, 1);//alice
        controller.onMessageReceived(new FinishedBuildingMessage("Bob"), null);
        Thread.sleep(4_000);

        controller.onMessageReceived(new DrawCardMessage("Bob"), null);
    }

    /**Test per il metodo checkPlayersToEliminate
// Questo test verifica che il metodo checkPlayersToEliminate elimini correttamente i giocatori che:
// 1. Non hanno astronauti nella loro CentralHousingUnit.
// 2. Sono doppiati rispetto al leader.
// Inoltre, verifica che il leader venga eliminato **solo** se non ha astronauti. */
//    public void testCheckPlayersToEliminate() throws Exception {
//        Game game = new Game(2, null, null);
//        Controller controller = new Controller(game);
//        controller.setLearningFlight(false);
//        game.setController(controller);
//        game.setGameState(GameState.LOGIN);
//        game.newPlayer("Alice");
//        Player Alice = game.getPlayerByNickname("Alice");
//        game.newPlayer("Bob");
//        Player Bob = game.getPlayerByNickname("Bob");
//        controller.startBuildPhase();
//
//        Thread.sleep(4_000);
//        setShip(game, 0);
//        setShip(game, 1);
//        controller.onMessageReceived(new FinishedBuildingMessage("Bob"), null);
//        Thread.sleep(4_000);
//
//        //Test doppiaggio
//        game.getBoard().movePlayer(Bob.getMyRocket(), 25);
//
//        controller.checkPlayersToEliminate();
//
//        assertTrue(game.getBoard().getRocketArray().stream().noneMatch(p -> Alice.equals(p.getRocketPlayer())));
//        assertTrue(game.getBoard().getRocketArray().stream().anyMatch(p -> Bob.equals(p.getRocketPlayer())));
//
//        // Test astronauti CHU
//        Tile [][] board = Bob.getMyBoard().getMatrixBoard();
//        CentralHousingUnit CHU = (CentralHousingUnit) board [7][7];
//        CHU.removeAstronauts();
//        CHU.removeAstronauts();
//
//        controller.checkPlayersToEliminate();
//
//        assertTrue(game.getBoard().getRocketArray().stream().noneMatch(p -> Bob.equals(p.getRocketPlayer())));
//    }



    public void setShip(Game game, int index){
        // Prendiamo la PlayerBoard di Bob
        PlayerBoard board = game.getPlayers().get(index).getRocketPlayer().getMyBoard();

        // Aggiungiamo due SHIELD (coprono i 4 lati)
        board.addTile(new Shield(new int[]{3,3,3,3}, 6, 8, board,null), 6, 8); // sopra
        board.addTile(new Shield(new int[]{3,3,3,3}, 8, 5, board,null), 8, 5); // sotto
        board.getMatrixBoard()[8][5].rotate();
        board.getMatrixBoard()[8][5].rotate();
        // Heater
        board.addTile(new Heater(new int[]{0,3,3,0}, 9, 4, board,null, 1), 9, 4);
        board.addTile(new Heater(new int[]{3,3,3,0}, 9, 5, board,null, 1), 9, 5);
        board.addTile(new Heater(new int[]{3,3,0,0}, 9, 6, board,null, 1), 9, 6);
        board.addTile(new Heater(new int[]{0,3,3,0}, 9, 8, board,null, 1), 9, 8);
        board.addTile(new Heater(new int[]{3,3,3,0}, 9, 9, board,null, 1), 9, 9);
        board.addTile(new Heater(new int[]{3,3,0,0}, 9, 10, board,null, 1), 9, 10);

        // Drill
        board.addTile(new Drill(new int[]{0,0,3,3}, 7, 4, board,null, 1), 7, 4);
        board.addTile(new Drill(new int[]{0,0,3,3}, 6, 5, board,null, 1), 6, 5);
        board.addTile(new Drill(new int[]{0,0,0,3}, 5, 6, board,null, 1), 5, 6);
        board.addTile(new Drill(new int[]{3,0,3,3}, 6, 7, board,null, 2), 6, 7);
        board.addTile(new Drill(new int[]{0,0,0,3}, 5, 8, board,null, 1), 5, 8);
        board.addTile(new Drill(new int[]{3,0,0,3}, 6, 9, board,null, 1), 6, 9);
        board.addTile(new Drill(new int[]{3,0,0,3}, 7, 10, board,null, 1), 7, 10);

        // Storage generali
        board.addTile(new Storage(new int[]{3,3,3,3}, 8, 9, board,null, 3, false), 8, 9);
        // Storage per rossi
        board.addTile(new Storage(new int[]{3,3,3,3}, 8, 8, board,null, 1, true), 8, 8);
        board.addTile(new Storage(new int[]{3,3,3,3}, 7, 5, board,null, 1, true), 7, 5);

        // HousingUnit con 2 astronauti
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 8, 7, board,null), 8, 7);
        ((HousingUnit)board.getMatrixBoard()[8][7]).addAstronauts();
        // Alien addon viola accanto alla housing
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 7, 9, board,null), 7, 9);
        board.addTile(new AlienAddOn(new int[]{3,3,3,3}, 7, 8, board,null, AlienColor.PURPLE), 7, 8);
        ((HousingUnit)board.getMatrixBoard()[7][9]).setAlienAddOnTrue();
        ((HousingUnit)board.getMatrixBoard()[7][9]).addAlien(AlienColor.PURPLE, new Controller());
        // Alien addon marrone accanto all’altra housing
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 6, 6, board,null), 6, 6);
        board.addTile(new AlienAddOn(new int[]{3,3,3,3}, 7, 6, board,null, AlienColor.BROWN), 7, 6);
        ((HousingUnit)board.getMatrixBoard()[6][6]).setAlienAddOnTrue();
        ((HousingUnit)board.getMatrixBoard()[6][6]).addAlien(AlienColor.BROWN, new Controller());

        // PowerCenter
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 4, board,null, 2), 8, 4);
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 6, board,null, 3), 8, 6);
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 10, board,null, 2), 8, 10);

        System.out.println(game.getPlayers().get(index).getRocketPlayer().getNickname() + ": 🚀 Nave completata!");
    }


    //TEST SULLE ELIMINAZIONI: ritiro, sorpasso, fine di un giocatore e gestione del gioco..
}
