package Model;
import Controller.*;
import Message.BooleanResponseMessage;
import Message.TileToDeleteFromResponse;
import junit.framework.TestCase;

import java.util.*;

public class PlayerBoardTest extends TestCase {

    /**Test per il metodo addTile
    // Questo test verifica che una tessera venga aggiunta correttamente in una posizione valida,
    // che una tessera non venga aggiunta in una posizione vietata e che la posizione sia già occupata.
     */
    public void testAddTile() {
        // Crea un giocatore e una plancia per il test
        Rocket rocket = new Rocket(null);
        Player player = new Player("TestPlayer", 0.0, "GREEN", null, rocket);
        Controller controller = new Controller();
        PlayerBoard playerBoard = new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);
        rocket.setRocketPlayer(player);

        // Crea una tessera per il test
        Tile testTile = new Pipe(new int[]{1, 3, 3, 0}, -1, -1, null,null);

        // 1. Testa che una tessera venga aggiunta correttamente in una posizione valida
        int validRow = 8;
        int validCol = 7;

        // Verifica che la posizione sia inizialmente vuota
        assertNull(playerBoard.getMatrixBoard()[validRow][validCol]);

        // Aggiungi la tessera e verifica che sia presente
        playerBoard.addTile(testTile, validRow, validCol);
        assertEquals(testTile, playerBoard.getMatrixBoard()[validRow][validCol]);

        // 2. Testa che una tessera non venga aggiunta in una posizione vietata
        int invalidRow = 5;
        int invalidCol = 4;  // Posizione vietata secondo il set di posizioni vietate

        // Verifica che la posizione sia inizialmente vuota
        assertNull(playerBoard.getMatrixBoard()[invalidRow][invalidCol]);
        // Tentativo di aggiungere la tessera in una posizione vietata
        playerBoard.addTile(testTile, invalidRow, invalidCol);
        // Verifica che la tessera non sia stata aggiunta
        assertNull(playerBoard.getMatrixBoard()[invalidRow][invalidCol]);

        // 3. Testa che una tessera non venga aggiunta in una posizione già occupata

        // Aggiungi una seconda tessera
        playerBoard.addTile(testTile, validRow, validCol);

    }


    /**
     * Test that verifies that the method gets the right number
     */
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
     * Test that verifies the addition of cargo to the playerboard
     * 1: The storages are empty and there is a red one
     */
    public void testCheckStorage1() throws Exception {
        Controller controller = new Controller(new Game(2,null, null));
        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(5);
        Player player = new Player("Alice", 0.0, "green", null, rocket);
        PlayerBoard playerBoard = new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);

        Tile tile = new CentralHousingUnit(new int[]{3, 3, 3, 3}, -1, -1, playerBoard,null);
        playerBoard.addTile(tile, 7, 7);
        Tile tile1= new Storage(new int[]{3, 3, 3, 3}, -1, -1, playerBoard,null, 2, false);
        playerBoard.addTile(tile1, 7, 8);
        Tile tile2= new Storage(new int[]{3, 3, 3, 3}, -1, -1, playerBoard,null, 1,  true);
        playerBoard.addTile(tile2, 8, 8);

        List<Integer> load = new ArrayList<>(Arrays.asList(4, 3, 1));

        playerBoard.addStorage(load,new Controller());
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

        playerBoard.addStorage(load, new Controller());
    }
    /**
     * Test that verifies the addition of cargo to the playerboard
     * 3: The storages are full, so it checks if the less valuable
     * cargo do get deleted in favor of the new more valuable ones
     */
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
        playerBoard.addStorage(load1, new Controller() );
        playerBoard.addStorage(load, new Controller());
    }
    /**
     * This test verifies that the tile hit is actually removed, unless it is protected by a shield
     */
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

        //creo una PlayerBoard per testare
        board.addTile(new CentralHousingUnit(new int[]{3,3,3,3}, 7, 7, board,null), 7, 7);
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
        ((HousingUnit)board.getMatrixBoard()[7][9]).addAlien(AlienColor.PURPLE);
        // Alien addon marrone accanto all’altra housing
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 6, 6, board,null), 6, 6);
        board.addTile(new AlienAddOn(new int[]{3,3,3,3}, 7, 6, board,null, AlienColor.BROWN), 7, 6);
        ((HousingUnit)board.getMatrixBoard()[6][6]).setAlienAddOnTrue();
        ((HousingUnit)board.getMatrixBoard()[6][6]).addAlien(AlienColor.BROWN);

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
        ((HousingUnit)board.getMatrixBoard()[7][9]).addAlien(AlienColor.PURPLE);
        // Alien addon marrone accanto all’altra housing
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 6, 6, board,null), 6, 6);
        board.addTile(new AlienAddOn(new int[]{3,3,3,3}, 7, 6, board,null, AlienColor.BROWN), 7, 6);
        ((HousingUnit)board.getMatrixBoard()[6][6]).setAlienAddOnTrue();
        ((HousingUnit)board.getMatrixBoard()[6][6]).addAlien(AlienColor.BROWN);

        // PowerCenter
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 4, board,null, 2), 8, 4);
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 6, board,null, 3), 8, 6);
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 10, board,null, 2), 8, 10);

        System.out.println(game.getPlayers().get(index).getRocketPlayer().getNickname() + ": 🚀 Nave completata!");
    }
}