package Model;
import Controller.*;
import Message.BooleanResponseMessage;
import Message.Message;
import Message.TileToDeleteFromResponse;

import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerBoardTest {

    /**Test for the method addTile
    // This test checks that a tile is added correctly in a valid position,
    // and that a tile is not added in a forbidden position or in one already taken.
     */
    @Test
    public void testAddTile() {
        // Creates a player and a board for the test
        Rocket rocket = new Rocket(null);
        Player player = new Player("TestPlayer", 0.0, "GREEN", null, rocket);
        Controller controller = new Controller();
        PlayerBoard playerBoard = new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);
        rocket.setRocketPlayer(player);

        // Creates a tile for the test
        Tile testTile = new Pipe(new int[]{1, 3, 3, 0}, -1, -1, null,null);

        // 1. Tests that a tile is added correctly in a valid position
        int validRow = 8;
        int validCol = 7;

        // Checks that the position is empty at first
        assertNull(playerBoard.getMatrixBoard()[validRow][validCol]);

        // Adds the tile and checks that it is there
        playerBoard.addTile(testTile, validRow, validCol);
        assertEquals(testTile, playerBoard.getMatrixBoard()[validRow][validCol]);

        // 2. Tests that a tile is not added in a forbidden position
        int invalidRow = 5;
        int invalidCol = 4;  // Position in the set of forbidden ones

        // Checks that the position is empty at first
        assertNull(playerBoard.getMatrixBoard()[invalidRow][invalidCol]);
        // Tries to add the tile in a forbidden position
        playerBoard.addTile(testTile, invalidRow, invalidCol);
        // Checks that the tile was not added
        assertNull(playerBoard.getMatrixBoard()[invalidRow][invalidCol]);

        // 3. Tests that a tile is not added in a position already taken

        // Adds a second tile
        playerBoard.addTile(testTile, validRow, validCol);

    }


    /**
     * Test that verifies that the method gets the right number
     */
    @Test
    public void testCountOpenConnectors() {
        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(5);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        Controller controller = new Controller();
        PlayerBoard playerBoard = new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);

        Tile tile = new CentralHousingUnit(new int[]{3, 3, 3, 3}, -1, -1, playerBoard,null);
        playerBoard.addTile(tile, 7, 7);
        Tile tile1= new HousingUnit(new int[]{1, 2, 3, 0}, -1, -1, playerBoard,null);
        ((HousingUnit)tile1).addAstronauts();
        playerBoard.addTile(tile1, 7, 8);
        Tile tile2= new HousingUnit(new int[]{1, 2, 3, 2}, -1, -1, playerBoard,null);
        ((HousingUnit)tile2).addAstronauts();
        playerBoard.addTile(tile2, 7, 6);

        int n= playerBoard.countOpenConnectors();
        System.out.println("open connectors: "+ n);
    }
    /**
     * Test that ...
     */
    @Test
    public void testCheckBoardConnections() {
        Controller controller = new Controller();
        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(5);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        PlayerBoard playerBoard = new PlayerBoard(player,controller);
        player.setMyBoard(playerBoard);

        Tile tile = new CentralHousingUnit(new int[]{3, 3, 3, 3}, -1, -1, playerBoard,null);
        playerBoard.addTile(tile, 7, 7);
        Tile tile1= new HousingUnit(new int[]{1, 2, 3, 1}, -1, -1, playerBoard,null);
        ((HousingUnit)tile1).addAstronauts();
        playerBoard.addTile(tile1, 7, 8);
        Tile tile2= new HousingUnit(new int[]{1, 2, 3, 2}, -1, -1, playerBoard,null);
        ((HousingUnit)tile2).addAstronauts();
        playerBoard.addTile(tile2, 5, 6);
        Tile tile3= new Drill(new int[]{3, 3, 3, 3}, -1,-1, playerBoard,null, 1);
        playerBoard.addTile(tile3, 8, 8);


        playerBoard.checkBoardConnections();
    }

    /**
     * Test that verifies the correct count of cabin directly connected
     */
    @Test
    public void testCheckCabinConnection() {
        Controller controller = new Controller();
        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(5);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        PlayerBoard playerBoard = new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);

        Tile tile = new CentralHousingUnit(new int[]{3, 3, 0, 3}, -1, -1, playerBoard,null);
        playerBoard.addTile(tile, 7, 7);
        Tile tile1= new HousingUnit(new int[]{1, 2, 3, 2}, -1, -1, playerBoard,null);
        ((HousingUnit)tile1).addAstronauts();
        playerBoard.addTile(tile1, 7, 8);
        Tile tile2= new HousingUnit(new int[]{1, 2, 3, 2}, -1, -1, playerBoard,null);
        ((HousingUnit)tile2).addAstronauts();
        playerBoard.addTile(tile2, 8, 5);
        Tile tile3= new HousingUnit(new int[]{1, 2, 3, 2}, -1, -1, playerBoard,null);
        ((HousingUnit)tile3).addAstronauts();
        playerBoard.addTile(tile3, 8, 4);

        List<Tile> connectedCabins= playerBoard.checkCabinConnection();
        System.out.println(connectedCabins);

        playerBoard.printGameBoard();


        playerBoard.checkBoardConnections();


        playerBoard.printGameBoard();
    }
    /**
     * A player who is not connected loses the crew at random, and no question is left waiting for an answer
     */
    @Test
    public void testDeletePassengerOffline() {
        Game game = new Game(2, null, null);
        List<String> questions = new ArrayList<>();
        Controller controller = new Controller(game) {
            @Override
            public CompletableFuture<TileToDeleteFromResponse> askTilePlacementAsync(String name, String action, Message message) {
                questions.add(action);
                return new CompletableFuture<>();
            }
        };
        game.setController(controller);
        Player player = game.newPlayer("Alice");
        controller.getOfflinePlayers().add(player);
        assertEquals(2, player.getMyBoard().checkPassengersPower());

        player.getMyBoard().modifyPassengerPower(1, controller);

        assertEquals(1, player.getMyBoard().checkPassengersPower());
        assertTrue(questions.isEmpty());
    }

    /**
     * Test that verifies the addition of cargo to the playerboard
     * 1: The storages are empty and there is a red one
     */
    @Test
    public void testCheckStorage1() throws Exception {
        Game game = new Game(2,null, null);
        Controller controller = new Controller(game);
        game.setController(controller);
        PlayerBoard playerBoard = game.newPlayer("Alice").getMyBoard(); // with its central cabin

        Tile tile1= new Storage(new int[]{3, 3, 3, 3}, -1, -1, playerBoard,null, 2, false);
        playerBoard.addTile(tile1, 7, 8);
        Tile tile2= new Storage(new int[]{3, 3, 3, 3}, -1, -1, playerBoard,null, 1,  true);
        playerBoard.addTile(tile2, 8, 8);

        List<Integer> load = new ArrayList<>(Arrays.asList(4, 3, 1));

        playerBoard.addStorage(load);
        controller.onMessageReceived(new BooleanResponseMessage("Alice", true), null);
        controller.onMessageReceived(new TileToDeleteFromResponse("Alice",8,8), null);
        controller.onMessageReceived(new BooleanResponseMessage("Alice", true), null);
        controller.onMessageReceived(new TileToDeleteFromResponse("Alice",8,8), null);
        controller.onMessageReceived(new BooleanResponseMessage("Alice", true), null);
        controller.onMessageReceived(new TileToDeleteFromResponse("Alice",7,8), null);


        int totcargo = playerBoard.countTotalCargo();

        System.out.println("Number of cargo: " + totcargo);
    }
    /**
     * Test that verifies the addition of cargo to the playerboard
     * 2: The storages are empty but there isn't a red storage
     * It checks if, since it cannot add the red cargo anywhere,
     * it deletes it form the list of cargo to add
     */
    @Test
    public void testCheckStorage2(){
        Controller controller = new Controller();
        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(5);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        PlayerBoard playerBoard = new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);

        List<Integer> load = new ArrayList<>(Arrays.asList(4, 3, 1));

        Tile tile3= new Storage(new int[]{1, 2, 3, 2}, -1, -1, playerBoard,null, 2,  false );
        playerBoard.addTile(tile3, 7, 8);

        playerBoard.addStorage(load);
    }
    /**
     * Test that verifies the addition of cargo to the playerboard
     * 3: The storages are full, so it checks if the less valuable
     * cargo do get deleted in favor of the new more valuable ones
     */
    @Test
    public void testCheckStorage3(){
        Controller controller = new Controller();
        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(5);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        PlayerBoard playerBoard = new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);

        List<Integer> load = new ArrayList<>(Arrays.asList(4, 3, 1));

        Tile tile4= new Storage(new int[]{1, 2, 3, 2}, -1, -1, playerBoard,null, 2,  false);
        playerBoard.addTile(tile4, 7, 8);
        Tile tile5= new Storage(new int[]{0, 3, 3, 0}, -1, -1, playerBoard,null, 1,  true);
        playerBoard.addTile(tile5, 8, 7);

        List<Integer> load1 = new ArrayList<>(Arrays.asList(1,1,1));
        playerBoard.addStorage(load1 );
        playerBoard.addStorage(load);
    }
    /**
     * This test verifies that the tile hit is actually removed, unless it is protected by a shield
     */
    @Test
    public void testShoot(){
        Controller controller = new Controller();
        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(5);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        PlayerBoard board = new PlayerBoard(player, controller);
        player.setMyBoard(board);

        //shootsMap
        List<Pair> shootsMap = new ArrayList<>(Arrays.asList(
                new Pair(1, 1),
                new Pair(1, 2),
                new Pair(1, 3),
                new Pair(1, 4),
                new Pair(2, 1),
                new Pair(2, 2),
                new Pair(2, 3),
                new Pair(2, 4)
        ));

        //creates a PlayerBoard for the tests
        board.addTile(new CentralHousingUnit(new int[]{3,3,3,3}, 7, 7, board,null), 7, 7);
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
        ((HousingUnit)board.getMatrixBoard()[7][9]).addAlien(AlienColor.PURPLE,controller);
        // Brown alien add-on next to the other housing unit
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 6, 6, board,null), 6, 6);
        board.addTile(new AlienAddOn(new int[]{3,3,3,3}, 7, 6, board,null, AlienColor.BROWN), 7, 6);
        ((HousingUnit)board.getMatrixBoard()[6][6]).setAlienAddOnTrue();
        ((HousingUnit)board.getMatrixBoard()[6][6]).addAlien(AlienColor.BROWN, controller);

        // PowerCenter
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 4, board,null, 2), 8, 4);
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 6, board,null, 3), 8, 6);
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 10, board,null, 2), 8, 10);
        board.setNumberBatteries();

        //board.shoot(shootsMap, new Controller());
    }

    /**
     * This test verifies that the tile hit is actually removed,
     * unless it is protected by a shield or bounces off ( for size 1)
     * or (for size 2) there is a drill in that direction
     */


    @Test
    public void testMeteorShoot(){
        Controller controller = new Controller();
        //shootsMap
        int size1= 1;
        int size2= 2;
        int direction= 2; //up
        int dice1= 6;
        int dice2= 7;
        int dice3= 8;

        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(5);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        PlayerBoard playerBoard = new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);
        Tile tile1 = new Pipe(new int[]{1, 1, 1, 1}, 9, 10, playerBoard,null);
        Tile tile2 = new Pipe(new int[]{3, 3, 3, 3}, 9, 9, playerBoard,null);
        Tile centralHouseUnit = new CentralHousingUnit(new int[]{2, 1, 3, 1}, 7, 7, playerBoard,null);
        Tile shield1 = new Shield(new int[]{2, 2, 1, 1}, 7, 8, playerBoard,null);
        Tile shield2 = new Shield(new int[]{3, 3, 3, 3}, 7, 6, playerBoard,null);



        playerBoard.addTile(centralHouseUnit, 7,7);
        playerBoard.addTile(tile1, 8, 8);
        playerBoard.addTile(tile2, 7, 9);
        playerBoard.addTile(shield1, 7, 8);
        playerBoard.addTile(shield2, 7, 6);
        playerBoard.addTile(shield2, 9, 7);

        boolean connectionsOK = playerBoard.checkBoardConnections();

        System.out.println("BOARDCONNECTIONS: " + connectionsOK );

        playerBoard.printGameBoard();

        int connections = playerBoard.countOpenConnectors();

        System.out.println("OpenConnectors:" + connections);


        playerBoard.meteorShoot(size1, direction, dice1, new Controller()); //small, bounces off
        playerBoard.meteorShoot(size1, direction, dice2, new Controller()); //small, protected with shield
        playerBoard.meteorShoot(size2, direction, dice3, new Controller()); //big, shot
        playerBoard.meteorShoot(size2, direction, dice1, new Controller()); //deletes tile
    }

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
}