package Model;
import Controller.*;
import Message.*;
import Model.*;
import junit.framework.TestCase;

import java.util.*;

public class PlayerBoardTestTest extends TestCase {


    /**
     * Test che verifica l'aggiunta di una tessera (Tile) alla plancia del giocatore (PlayerBoard).
     * Crea un giocatore con un razzo, una plancia 9x11 e una tessera Pipe,
     * poi tenta di aggiungere la tessera nella posizione (1,1) della plancia.
     */
    public void testAddTile() {
        Rocket rocket = new Rocket(null, 5, 0);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        PlayerBoard playerBoard = new PlayerBoard(player);
        Tile tile = new Pipe(new int[4], 9, 4, playerBoard);

        player.setMyBoard(playerBoard);

        playerBoard.addTile(tile, 1, 1);
    }

    /**
     * Test that ...
     */
    public void testCountOpenConnectors() {
        Rocket rocket = new Rocket(null, 5, 0);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        PlayerBoard playerBoard = new PlayerBoard(player);
        player.setMyBoard(playerBoard);

        Tile tile = new CentralHousingUnit(new int[]{3, 3, 3, 3}, -1, -1, playerBoard, 2);
        playerBoard.addTile(tile, 7, 7);
        Tile tile1= new HousingUnit(new int[]{1, 2, 3, 0}, -1, -1, playerBoard, null, 2, false, 0 );
        playerBoard.addTile(tile1, 7, 8);
        Tile tile2= new HousingUnit(new int[]{1, 2, 3, 2}, -1, -1, playerBoard, null, 2, false, 0 );
        playerBoard.addTile(tile2, 7, 6);

        int n= playerBoard.countOpenConnectors();
        System.out.println("open connectors: "+ n);
    }
    /**
     * Test that ...
     */
    public void testCheckBoardConnections() {
        Rocket rocket = new Rocket(null, 5, 0);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        PlayerBoard playerBoard = new PlayerBoard(player);
        player.setMyBoard(playerBoard);

        Tile tile = new CentralHousingUnit(new int[]{3, 3, 3, 3}, -1, -1, playerBoard, 2);
        playerBoard.addTile(tile, 7, 7);
        Tile tile1= new HousingUnit(new int[]{1, 2, 3, 1}, -1, -1, playerBoard, null, 2, false, 0 );
        playerBoard.addTile(tile1, 7, 8);
        Tile tile2= new HousingUnit(new int[]{1, 2, 3, 2}, -1, -1, playerBoard, null, 2, false, 0 );
        playerBoard.addTile(tile2, 5, 6);
        Tile tile3= new Drill(new int[]{3, 3, 3, 3}, -1,-1, playerBoard, 1, 1, new int[]{0, 1, 0, 0});
        playerBoard.addTile(tile3, 8, 8);


        playerBoard.checkBoardConnections();
    }
    /**
     * Test that verifies the correct count of cabin directly connected
     */
    public void testCheckCabinConnection() {
        Rocket rocket = new Rocket(null, 5, 0);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        PlayerBoard playerBoard = new PlayerBoard(player);
        player.setMyBoard(playerBoard);

        Tile tile = new CentralHousingUnit(new int[]{3, 3, 3, 3}, -1, -1, playerBoard, 2);
        playerBoard.addTile(tile, 7, 7);
        Tile tile1= new HousingUnit(new int[]{1, 2, 3, 2}, -1, -1, playerBoard, null, 2, false, 0 );
        playerBoard.addTile(tile1, 7, 8);
        Tile tile2= new HousingUnit(new int[]{1, 2, 3, 2}, -1, -1, playerBoard, null, 2, false, 0 );
        playerBoard.addTile(tile2, 8, 5);
        Tile tile3= new HousingUnit(new int[]{1, 2, 3, 2}, -1, -1, playerBoard, null, 2, false, 0 );
        playerBoard.addTile(tile3, 8, 4);

        List<Tile> connectedCabins= playerBoard.checkCabinConnection();
        System.out.println(connectedCabins);
    }
    /**
     * Test that verifies the addition of cargo to the playerboard
     * 1: The storages are empty and there is a red one
     */
    public void testCheckStorage1(){
        Rocket rocket = new Rocket(null, 5, 0);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        PlayerBoard playerBoard = new PlayerBoard(player);
        player.setMyBoard(playerBoard);

        Tile tile = new CentralHousingUnit(new int[]{3, 3, 3, 3}, -1, -1, playerBoard, 2);
        playerBoard.addTile(tile, 7, 7);
        Tile tile1= new Storage(new int[]{1, 2, 3, 2}, -1, -1, playerBoard, 2, false, new ArrayList<>() );
        playerBoard.addTile(tile1, 7, 8);
        Tile tile2= new Storage(new int[]{0, 3, 3, 0}, -1, -1, playerBoard, 1,  true, new ArrayList<>() );
        playerBoard.addTile(tile2, 8, 7);

        List<Integer> load = new ArrayList<>(Arrays.asList(4, 3, 1));

        playerBoard.addStorage(load,new Controller());
    }
    /**
     * Test that verifies the addition of cargo to the playerboard
     * 2: The storages are empty but there isn't a red storage
     * It checks if, since it cannot add the red cargo anywhere,
     * it deletes it form the list of cargo to add
     */
    public void testCheckStorage2(){
        Rocket rocket = new Rocket(null, 5, 0);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        PlayerBoard playerBoard = new PlayerBoard(player);
        player.setMyBoard(playerBoard);

        List<Integer> load = new ArrayList<>(Arrays.asList(4, 3, 1));

        Tile tile3= new Storage(new int[]{1, 2, 3, 2}, -1, -1, playerBoard, 2,  false, new ArrayList<>() );
        playerBoard.addTile(tile3, 7, 8);

        playerBoard.addStorage(load, new Controller());
    }
    /**
     * Test that verifies the addition of cargo to the playerboard
     * 3: The storages are full, so it checks if the less valuable
     * cargo do get deleted in favor of the new more valuable ones
     */
    public void testCheckStorage3(){
        Rocket rocket = new Rocket(null, 5, 0);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        PlayerBoard playerBoard = new PlayerBoard(player);
        player.setMyBoard(playerBoard);

        List<Integer> load = new ArrayList<>(Arrays.asList(4, 3, 1));

        Tile tile4= new Storage(new int[]{1, 2, 3, 2}, -1, -1, playerBoard, 2,  false, new ArrayList<>() );
        playerBoard.addTile(tile4, 7, 8);
        Tile tile5= new Storage(new int[]{0, 3, 3, 0}, -1, -1, playerBoard, 1,  true, new ArrayList<>() );
        playerBoard.addTile(tile5, 8, 7);

        List<Integer> load1 = new ArrayList<>(Arrays.asList(1,1,1));
        playerBoard.addStorage(load1, new Controller() );
        playerBoard.addStorage(load, new Controller());
    }
    /**
     * This test verifies that the tile hit is actually removed, unless it is protected by a shield
     */
    public void testShoot(){
        Rocket rocket = new Rocket(null, 5, 0);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        PlayerBoard playerBoard = new PlayerBoard(player);
        player.setMyBoard(playerBoard);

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
        Tile tile = new CentralHousingUnit(new int[]{3, 3, 3, 3}, -1, -1, playerBoard, 2);
        playerBoard.addTile(tile, 7, 7);
        Tile tile1= new Drill (new int[]{3, 3, 3, 3}, -1,-1, playerBoard, 1, 1, new int[]{0, 1, 0, 0});
        playerBoard.addTile(tile1, 7, 8);
        Tile tile2= new Shield (new int[]{3, 3, 3, 3}, -1,-1, playerBoard, new int[]{1, 1, 0, 0}); //scudo attivo sx e up
        playerBoard.addTile(tile2, 7, 6);

        playerBoard.shoot(shootsMap, new Controller());
    }

    /**
     * This test verifies that the tile hit is actually removed,
     * unless it is protected by a shield or bounces off ( for size 1)
     * or (for size 2) there is a drill in that direction
     */
    public void testMeteorShoot(){
        Rocket rocket = new Rocket(null, 5, 0);
        Player player = new Player("Rocky", 0.0, "green", null, rocket);
        PlayerBoard playerBoard = new PlayerBoard(player);
        player.setMyBoard(playerBoard);

        //shootsMap
        int size1= 1;
        int size2= 2;
        int direction= 2; //up
        int dice1= 6;
        int dice2= 7;
        int dice3= 8;
        //creo una PlayerBoard per testare
        Tile tile = new CentralHousingUnit(new int[]{3, 3, 3, 3}, -1, -1, playerBoard, 2);
        playerBoard.addTile(tile, 7, 7); //connettore esposto dall'alto
        Tile tile1= new Drill (new int[]{3, 0, 3, 3}, -1,-1, playerBoard, 1, 1, new int[]{0, 1, 0, 0});
        playerBoard.addTile(tile1, 7, 8);
        Tile tile2= new Shield (new int[]{0, 0, 3, 0}, -1,-1, playerBoard, new int[]{1, 1, 0, 0}); //scudo attivo sx e up
        playerBoard.addTile(tile2, 7, 6); // rimbalzo dall'alto

        playerBoard.meteorShoot(size1, direction, dice1, new Controller()); //small, bounces off
        playerBoard.meteorShoot(size1, direction, dice2, new Controller()); //small, protected with shield
        playerBoard.meteorShoot(size2, direction, dice3, new Controller()); //big, shot
        playerBoard.meteorShoot(size2, direction, dice1, new Controller()); //deletes tile
    }

    public static class GameboardTest extends TestCase {

        public void testGameBoardPlayerDoubled() {

            Map<Integer, List<Integer>> planetCargo = new HashMap<>();
            planetCargo.put(1, List.of(1, 2, 3));
            planetCargo.put(2, List.of(2, 5, 6));

            List<Integer> rewardLoad1 = new ArrayList<>();
            rewardLoad1.add(4);
            rewardLoad1.add(3);
            rewardLoad1.add(3);
            List<Integer> rewardLoad2 = new ArrayList<>();
            rewardLoad2.add(3);
            rewardLoad2.add(2);
            rewardLoad2.add(1);

            List<Pair> meteoriteMap = new ArrayList<>();
            meteoriteMap.add(new Pair(1, 2));
            meteoriteMap.add(new Pair(2, 3));

            List<Pair> shootsPower = new ArrayList<>();
            shootsPower.add(new Pair(1, 4));



            Deck mainDeck = new Deck();
            Card carta1 = new AbandonedShip(mainDeck, 3,-1,2, 2);
            Card carta2 = new Planets(mainDeck, 0 , 3, 1, null);
            Card carta3 = new Smugglers(mainDeck, 0, 1, 2, 8, null, 3);
            Card carta4 = new AbandonedStation(mainDeck, 0, 2, 2, 8, null);
            Card carta5 = new MeteorSwarm(mainDeck, 0, 3, 2, null);
            Card carta6 = new Slavers(mainDeck, 3, 2, 1, 5,  3);
            Card carta7 = new Stardust(mainDeck, 2, 4, 2);
            Card carta8 = new OpenSpace(mainDeck, 0, 5, 2);
            Card carta9 = new Sabotage(mainDeck, 2, 5, 2);
            Card carta10 = new Pirates(mainDeck, 3, 4, 2, 1, null);
            Card carta11 = new Slavers(mainDeck, 3, 4, 1, 5,  3);
            Card carta12 = new Stardust(mainDeck, 2, 5, 1);

            mainDeck.addToMainDeck(carta1);
            mainDeck.addToMainDeck(carta2);
            mainDeck.addToMainDeck(carta3);
            mainDeck.addToMainDeck(carta4);
            mainDeck.addToMainDeck(carta5);
            mainDeck.addToMainDeck(carta6);
            mainDeck.addToMainDeck(carta7);
            mainDeck.addToMainDeck(carta8);
            mainDeck.addToMainDeck(carta9);
            mainDeck.addToMainDeck(carta10);
            mainDeck.addToMainDeck(carta11);
            mainDeck.addToMainDeck(carta12);

            System.out.println("Lunghezza main deck: " + mainDeck.mainDeck.size());


            for (Card card : mainDeck.mainDeck)
            {
                System.out.println(card);
            }

            mainDeck.shuffleMainDeck();

            System.out.println("------");

            for (Card card : mainDeck.mainDeck)
            {
                System.out.println(card);
            }


            mainDeck.create4SubDecks();



            Rocket[] rocketArray = new Rocket[4];

            //First player
            PlayerBoard playerBoard1 = new PlayerBoard(null);
            Rocket rocket1 = new Rocket(null, 0, 0);
            Player player1 = new Player("Rocky", 0.0, "green", playerBoard1, rocket1);
            playerBoard1.setPlayer(player1);
            rocket1.setRocketPlayer(player1);
            rocketArray[0] = rocket1;

            //Second player
            PlayerBoard playerBoard2 = new PlayerBoard(null);
            Rocket rocket2 = new Rocket(null, 1, 0);
            Player player2 = new Player("David", 0.0, "yellow", playerBoard2, rocket2);
            playerBoard2.setPlayer(player2);
            rocket2.setRocketPlayer(player2);
            rocketArray[1] = rocket2;

            //Third player
            PlayerBoard playerBoard3 = new PlayerBoard(null);
            Rocket rocket3 = new Rocket(null, 2, 0);
            Player player3 = new Player("Nicolas", 0.0, "red", playerBoard3, rocket3);
            playerBoard3.setPlayer(player3);
            rocket3.setRocketPlayer(player3);
            rocketArray[2] = rocket3;

            //Fourth player
            PlayerBoard playerBoard4 = new PlayerBoard(null);
            Rocket rocket4 = new Rocket(null, 3, 0);
            Player player4 = new Player("Anita", 0.0, "blue", playerBoard4, rocket4);
            playerBoard4.setPlayer(player4);
            rocket4.setRocketPlayer(player4);
            rocketArray[3] = rocket4;



            Gameboard gameboard = new Gameboard(rocketArray, 60, 0, mainDeck);

            // Initiliaziation of the player position
            gameboard.locatePlayersStart();

            for ( int i = 0; i < gameboard.getPathArray().length; i++)
            {
                System.out.println(gameboard.getPathArray()[i]);
            }

            for ( Rocket ro : gameboard.getRocketArray())
            {
                System.out.println(ro.getBoardLocation());
            }

            gameboard.orderPlayer();

            // First movement
            gameboard.movePlayer(rocket3, 10);

            System.out.println("--------");

            gameboard.orderPlayer();

            for ( Rocket ro : gameboard.getRocketArray())
            {
                System.out.println(ro.getBoardLocation());
            }

            //Compute a double round

            gameboard.movePlayer(rocket3, 30);

            gameboard.orderPlayer();

            for ( int i = 0; i < gameboard.getPathArray().length; i++)
            {
                System.out.println(gameboard.getPathArray()[i]);
            }

            for ( Rocket ro : gameboard.getRocketArray())
            {
                if (ro!=null) {
                    System.out.println(ro.getBoardLocation());
                }
                else {
                    System.out.println("null");
                }
            }

        }

        public void testGameBoardSorpassi() {

            Map<Integer, List<Integer>> planetCargo = new HashMap<>();
            planetCargo.put(1, List.of(1, 2, 3));
            planetCargo.put(2, List.of(2, 5, 6));

            List<Integer> rewardLoad1 = new ArrayList<>();
            rewardLoad1.add(4);
            rewardLoad1.add(3);
            rewardLoad1.add(3);
            List<Integer> rewardLoad2 = new ArrayList<>();
            rewardLoad2.add(3);
            rewardLoad2.add(2);
            rewardLoad2.add(1);

            List<Pair> meteoriteMap = new ArrayList<>();
            meteoriteMap.add(new Pair(1, 2));
            meteoriteMap.add(new Pair(2, 3));

            List<Pair> shootsPower = new ArrayList<>();
            shootsPower.add(new Pair(1, 4));



            Deck mainDeck = new Deck();
            Card carta1 = new AbandonedShip(mainDeck, 3,-1,2, 2);
            Card carta2 = new Planets(mainDeck, 0 , 3, 1, null);
            Card carta3 = new Smugglers(mainDeck, 0, 1, 2, 8, null, 3);
            Card carta4 = new AbandonedStation(mainDeck, 0, 2, 2, 8, null);
            Card carta5 = new MeteorSwarm(mainDeck, 0, 3, 2, null);
            Card carta6 = new Slavers(mainDeck, 3, 2, 1, 5,  3);
            Card carta7 = new Stardust(mainDeck, 2, 4, 2);
            Card carta8 = new OpenSpace(mainDeck, 0, 5, 2);
            Card carta9 = new Sabotage(mainDeck, 2, 5, 2);
            Card carta10 = new Pirates(mainDeck, 3, 4, 2, 1, null);
            Card carta11 = new Slavers(mainDeck, 3, 4, 1, 5,  3);
            Card carta12 = new Stardust(mainDeck, 2, 5, 1);

            mainDeck.addToMainDeck(carta1);
            mainDeck.addToMainDeck(carta2);
            mainDeck.addToMainDeck(carta3);
            mainDeck.addToMainDeck(carta4);
            mainDeck.addToMainDeck(carta5);
            mainDeck.addToMainDeck(carta6);
            mainDeck.addToMainDeck(carta7);
            mainDeck.addToMainDeck(carta8);
            mainDeck.addToMainDeck(carta9);
            mainDeck.addToMainDeck(carta10);
            mainDeck.addToMainDeck(carta11);
            mainDeck.addToMainDeck(carta12);

            System.out.println("Lunghezza main deck: " + mainDeck.mainDeck.size());


            for (Card card : mainDeck.mainDeck)
            {
                System.out.println(card);
            }

            mainDeck.shuffleMainDeck();

            System.out.println("------");

            for (Card card : mainDeck.mainDeck)
            {
                System.out.println(card);
            }


            mainDeck.create4SubDecks();



            Rocket[] rocketArray = new Rocket[4];

            //First player
            PlayerBoard playerBoard1 = new PlayerBoard(null);
            Rocket rocket1 = new Rocket(null, 0, 0);
            Player player1 = new Player("Rocky", 0.0, "green", playerBoard1, rocket1);
            playerBoard1.setPlayer(player1);
            rocket1.setRocketPlayer(player1);
            rocketArray[0] = rocket1;

            //Second player
            PlayerBoard playerBoard2 = new PlayerBoard(null);
            Rocket rocket2 = new Rocket(null, 1, 0);
            Player player2 = new Player("David", 0.0, "yellow", playerBoard2, rocket2);
            playerBoard2.setPlayer(player2);
            rocket2.setRocketPlayer(player2);
            rocketArray[1] = rocket2;

            //Third player
            PlayerBoard playerBoard3 = new PlayerBoard(null);
            Rocket rocket3 = new Rocket(null, 2, 0);
            Player player3 = new Player("Nicolas", 0.0, "red", playerBoard3, rocket3);
            playerBoard3.setPlayer(player3);
            rocket3.setRocketPlayer(player3);
            rocketArray[2] = rocket3;

            //Fourth player
            PlayerBoard playerBoard4 = new PlayerBoard(null);
            Rocket rocket4 = new Rocket(null, 3, 0);
            Player player4 = new Player("Anita", 0.0, "blue", playerBoard4, rocket4);
            playerBoard4.setPlayer(player4);
            rocket4.setRocketPlayer(player4);
            rocketArray[3] = rocket4;



            Gameboard gameboard = new Gameboard(rocketArray, 60, 0, mainDeck);

            // Initiliaziation of the player position
            gameboard.locatePlayersStart();

            for ( int i = 0; i < gameboard.getPathArray().length; i++)
            {
                System.out.println(gameboard.getPathArray()[i]);
            }

            for ( Rocket ro : gameboard.getRocketArray())
            {
                System.out.println(ro.getBoardLocation());
            }

            gameboard.orderPlayer();

            // First movement
            gameboard.movePlayer(rocket3, 10);

            System.out.println("--------");

            gameboard.orderPlayer();

            for ( Rocket ro : gameboard.getRocketArray())
            {
                System.out.println(ro.getBoardLocation());
            }

            //Compute a double round

            gameboard.movePlayer(rocket2, 20);

            gameboard.orderPlayer();

            for ( int i = 0; i < gameboard.getPathArray().length; i++)
            {
                System.out.println(gameboard.getPathArray()[i]);
            }

            for ( Rocket ro : gameboard.getRocketArray())
            {
                if (ro!=null) {
                    System.out.println(ro.getBoardLocation());
                }
                else {
                    System.out.println("null");
                }
            }

        }
    }
}