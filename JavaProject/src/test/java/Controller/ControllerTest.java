package Controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import Model.*;
import Message.*;
//import RMI.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ControllerTest {
    /**
     * Test that set the game and simulate a LOGIN
     */
    @Test
    public void testStartBuildPhase() {
        // Prepares an empty Game for each test
        Game game = new Game(4, null, null); // Example: 4 players
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN); // when the players enter they send a joinGameMessage

        game.newPlayer("Alice"); // creates the player, the rocket and the playerboard
        game.newPlayer("Bob");
        game.newPlayer("Charlie");
        game.newPlayer("Dana");


        // Calls the method
        controller.startBuildPhase();

        // Checks the state of the game by hand
        if (game.getGameState() == GameState.BUILDING) {
            System.out.println("Test Passed: Game is in BUILDING state.");
        } else {
            System.out.println("Test Failed: Game is NOT in BUILDING state.");
        }
    }


    /**
     * Testing the pick tile case
     */
    @Test
    public void testPickTileFromFaceDown() throws Exception {
        //setting the Build Phase
        Game game = new Game(4, null, null); // Example: 4 players
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); // creates the player, the rocket and the playerboard
        controller.startBuildPhase();

        //Puts a tile in the face-down pile
        game.addAllTilesToFaceDown(List.of(new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null, null)));

        // Simulates the message that draws a tile (from the face-down ones)
        PickTileMessage msg = new PickTileMessage("Bob", false, -1, false, -1);
        controller.onMessageReceived(msg, null);

        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        assertNotNull(player.getTileInHand());
        System.out.println("✅ Tile was picked and assigned.");
    }
    @Test
    public void testPickTileFromFaceUp() throws Exception {
        //setting the Build Phase
        Game game = new Game(4, null, null); // Example: 4 players
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); // creates the player, the rocket and the playerboard
        controller.startBuildPhase();

        //Puts a tile in the face-up pile
        game.addToFaceUp(new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null,null));
        System.out.println("FaceUpTiles: " + game.getFaceUpTiles());

        // Simulates the message that draws the tile
        PickTileMessage msg = new PickTileMessage("Bob", true, 0, false, -1);
        controller.onMessageReceived(msg, null);

        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        assertNotNull(player.getTileInHand());
        System.out.println("✅ Tile was picked and assigned.");
    }
    @Test
    public void testPickTileFromStock() throws Exception {
        //setting the Build Phase
        Game game = new Game(4, null, null); // Example: 4 players
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); // creates the player, the rocket and the playerboard
        controller.startBuildPhase();

        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        //Puts a tile from the Stock
        player.getMyBoard().addToStock(new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null,null));
        System.out.println("FaceUpTiles: " + game.getFaceUpTiles());

        // Simulates the message that draws the tile
        PickTileMessage msg = new PickTileMessage("Bob", false, -1, true, 0);
        controller.onMessageReceived(msg, null);

        assertNotNull(player.getTileInHand());
        System.out.println("✅ Tile was picked and assigned.");
    }

    /**
     * Testing the decision
     */
    @Test
    public void testTileDecision_Discard() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); // creates the player, the rocket and the playerboard
        controller.startBuildPhase();
        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        // Gives a tile to the player
        Tile tile = new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null,null);
        player.setTileInHand(tile);

        // Sends the decision to discard it
        TileDecisionResponseMessage msg = new TileDecisionResponseMessage("Bob", TileDecisionType.DISCARD, tile.toString());
        controller.onMessageReceived(msg, null);

        // Checks that the tile is now among the faceUp ones
        assertTrue(game.getFaceUpTiles().contains(tile));
        assertNull(player.getTileInHand());
        System.out.println("✅ Tile discarded successfully.");
    }

    @Test
    public void testTileDecision_RESERVE() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); // creates the player, the rocket and the playerboard
        controller.startBuildPhase();
        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        // Gives a tile to the player
        Tile tile = new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null,null);
        player.setTileInHand(tile);

        // Sends the decision to discard it
        TileDecisionResponseMessage msg = new TileDecisionResponseMessage("Bob", TileDecisionType.RESERVE, tile.toString());
        controller.onMessageReceived(msg, null);

        // Checks that the tile is in the stock and no longer in hand
        Tile[] stock = player.getMyBoard().getStockInitialArray();
        assertTrue(stock[0] == tile || stock[1] == tile);
        assertNull(player.getTileInHand());
        System.out.println("✅ Tile reserved successfully.");
    }
    @Test
    public void testTileDecision_PLACE() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob"); // creates the player, the rocket and the playerboard
        controller.startBuildPhase();
        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        // Gives a tile to the player
        Tile tile = new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null,null);
        player.setTileInHand(tile);

        // Sends the decision to discard it
        TileDecisionResponseMessage msg = new TileDecisionResponseMessage("Bob", TileDecisionType.PLACE, tile.toString());
        controller.onMessageReceived(msg, null);

        // The tile should still be in hand (it is only waiting to be placed)
        assertEquals(tile, player.getTileInHand());
        System.out.println("✅ Tile placement initiated.");
    }

    @Test
    public void testPlaceTileSuccessfully() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob");
        controller.startBuildPhase();
        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        // Gives a tile to the player
        Tile tile = new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null,null);
        player.setTileInHand(tile);

        // Invalid position
        //int row = 0;
        //int col = 0;

        //Valid position
        int row = 8;
        int col = 7;

        // Sends the placement message
        TilePlacementResponseMessage placementMessage = new TilePlacementResponseMessage("Bob", row, col);
        controller.onMessageReceived(placementMessage, null);

        // Checks that the tile was placed in the matrix
        assertEquals(tile, player.getMyBoard().getMatrixBoard()[row][col]);
        assertNull(player.getTileInHand());
        System.out.println("✅ Tile placed successfully at (" + row + ", " + col + ")");
    }


    @Test
    public void testPlaceTileAtTheEdgeOfTheBoard() throws Exception {
        for (int[] cell : new int[][]{{9, 5}, {9, 10}, {7, 10}}) {
            Game game = new Game(4, null, null);
            Controller controller = new Controller(game);
            game.setController(controller);
            PlayerBoard board = game.newPlayer("Bob").getMyBoard();
            Player player = game.getPlayerByNickname("Bob");

            // With nothing around, the tile is refused and goes to the face-up pile
            Tile tile = new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null,null);
            player.setTileInHand(tile);
            controller.onMessageReceived(new TilePlacementResponseMessage("Bob", cell[0], cell[1]), null);
            assertNull(board.getMatrixTile(cell[0], cell[1]));
            assertTrue(game.getFaceUpTiles().contains(tile));

            // With a tile on its left it can be placed
            board.addTile(new Pipe(new int[]{3, 3, 3, 3}, -1, -1, null,null), cell[0], cell[1] - 1);
            player.setTileInHand(tile);
            controller.onMessageReceived(new TilePlacementResponseMessage("Bob", cell[0], cell[1]), null);
            assertEquals(tile, board.getMatrixTile(cell[0], cell[1]));
        }
    }

    @Test
    public void testRotateTileInHand() throws Exception {
        Game game = new Game(4, null, null);
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Bob");
        controller.startBuildPhase();
        Player player = game.getBoard().getRocketArray().get(0).getRocketPlayer();

        // Creates a tile with known connectors
        int[] originalConnectors = {0, 1, 2, 3};
        Tile tile = new Pipe(originalConnectors.clone(), -1, -1, null,null);  // copy for the comparison
        player.setTileInHand(tile);

        // Sends the ROTATE_TILE message
        Message rotateMessage = new Message("Bob", MessageType.ROTATE_TILE);
        controller.onMessageReceived(rotateMessage, null);

        // Expected connectors after a rotation to the right: {3, 0, 1, 2}
        int[] expected = {3, 0, 1, 2};
        assertArrayEquals(expected, tile.getConnectors());
    }

    @Test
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
//        // ✅ TEST FIRST OPTIONAL FLIP
//        // Optional flip (it will be the second one)
//        controller.onMessageReceived(new FlipHourglassMessage("Bob"));
//        assertEquals(2, game.getBoard().getHourglassFlip());
//        assertEquals(GameState.BUILDING, game.getGameState());
//        System.out.println("✅ Flip 2 done, game still in BUILDING phase");

        //Waiting
        Thread.sleep(10_000);

        // ✅ TEST PLAYER FINISHES → reaches the 3rd flip → flight phase
        controller.onMessageReceived(new FinishedBuildingMessage("Bob"), null);
        //assertEquals(3, game.getBoard().getHourglassFlip());
        //Waiting
        Thread.sleep(10_000);
        assertEquals(GameState.FLIGHT, game.getGameState());
        System.out.println("✅ Flip 3 done, game transitioned to FLIGHT phase");
    }

    @Test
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
    @Test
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

    /**Test for the method checkPlayersToEliminate
// This test checks that checkPlayersToEliminate correctly removes the players who:
// 1. Have no astronauts in their CentralHousingUnit.
// 2. Have been lapped by the leader.
// It also checks that the leader is removed **only** when they have no astronauts. */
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
//        //Lapping test
//        game.getBoard().movePlayer(Bob.getMyRocket(), 25);
//
//        controller.checkPlayersToEliminate();
//
//        assertTrue(game.getBoard().getRocketArray().stream().noneMatch(p -> Alice.equals(p.getRocketPlayer())));
//        assertTrue(game.getBoard().getRocketArray().stream().anyMatch(p -> Bob.equals(p.getRocketPlayer())));
//
//        // Test of the astronauts in the CHU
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
        // Takes Bob's PlayerBoard
        PlayerBoard board = game.getPlayers().get(index).getRocketPlayer().getMyBoard();

        // Adds two SHIELDs (they cover all 4 sides)
        board.addTile(new Shield(new int[]{3,3,3,3}, 6, 8, board,null), 6, 8); // above
        board.addTile(new Shield(new int[]{3,3,3,3}, 8, 5, board,null), 8, 5); // below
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

        // General storage units
        board.addTile(new Storage(new int[]{3,3,3,3}, 8, 9, board,null, 3, false), 8, 9);
        // Storage for the red ones
        board.addTile(new Storage(new int[]{3,3,3,3}, 8, 8, board,null, 1, true), 8, 8);
        board.addTile(new Storage(new int[]{3,3,3,3}, 7, 5, board,null, 1, true), 7, 5);

        // HousingUnit with 2 astronauts
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 8, 7, board,null), 8, 7);
        ((HousingUnit)board.getMatrixBoard()[8][7]).addAstronauts();
        // Purple alien add-on next to the housing unit
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 7, 9, board,null), 7, 9);
        board.addTile(new AlienAddOn(new int[]{3,3,3,3}, 7, 8, board,null, AlienColor.PURPLE), 7, 8);
        ((HousingUnit)board.getMatrixBoard()[7][9]).setAlienAddOnTrue();
        ((HousingUnit)board.getMatrixBoard()[7][9]).addAlien(AlienColor.PURPLE, new Controller());
        // Brown alien add-on next to the other housing unit
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 6, 6, board,null), 6, 6);
        board.addTile(new AlienAddOn(new int[]{3,3,3,3}, 7, 6, board,null, AlienColor.BROWN), 7, 6);
        ((HousingUnit)board.getMatrixBoard()[6][6]).setAlienAddOnTrue();
        ((HousingUnit)board.getMatrixBoard()[6][6]).addAlien(AlienColor.BROWN, new Controller());

        // PowerCenter
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 4, board,null, 2), 8, 4);
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 6, board,null, 3), 8, 6);
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 10, board,null, 2), 8, 10);

        System.out.println(game.getPlayers().get(index).getRocketPlayer().getNickname() + ": 🚀 Ship completed!");
    }


    //TESTS ON ELIMINATION: withdrawal, overtaking, end of a player and game handling
}
