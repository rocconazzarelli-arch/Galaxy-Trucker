package Model;


import Controller.Controller;
import Message.FinishedBuildingMessage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

public class GameboardTest {
    @Test
    public void testMovePlayer() throws Exception {
        Game game = new Game(2, null, null);
        Controller controller = new Controller(game);
        controller.setLearningFlight(false);
        game.setController(controller);
        game.setGameState(GameState.LOGIN);
        game.newPlayer("Alice");
        Player Alice = game.getPlayerByNickname("Alice");
        game.newPlayer("Bob");
        Player Bob = game.getPlayerByNickname("Bob");
        game.initializeGameBoard();
        game.initializeDeck();
        game.getBoard().setController(controller);

        controller.preparePlayerForGame(Alice);
        controller.preparePlayerForGame(Bob);


        // Moves the rocket by 3 steps
        game.getBoard().movePlayer(Alice.getMyRocket(), 3);
        // Checks that the position of the rocket changed correctly
        assertEquals(2, Alice.getMyRocket().getBoardLocation(), "The rocket should move 3 steps forward.");

        // Moves the rocket by -2 steps
        game.getBoard().movePlayer(Alice.getMyRocket(), -2);
        // Checks that the position of the rocket changed correctly
        assertEquals(0, Alice.getMyRocket().getBoardLocation(), "The rocket should move 3 steps forward.");

        // Moves the rocket by 2.5 steps (it must move only by 2)
        game.getBoard().movePlayer(Alice.getMyRocket(), 2.5);
        // Checks that the position of the rocket changed correctly
        assertEquals(2, Alice.getMyRocket().getBoardLocation(), "The rocket should move 3 steps forward.");

        // Moves the second rocket to the same cell as the first
        game.getBoard().movePlayer(Bob.getMyRocket(), 6);
        // Checks that the rocket did not "collide" with rocket 2 but overtook it
        assertEquals(3, Bob.getMyRocket().getBoardLocation(), "The rocket should skip the occupied tile.");
    }




    @Test
    public void testOrderPlayer() {
        // Creates RocketPlayer and Rocket for 3 players
        Rocket r1 = new Rocket(null);
        Player player1 = new Player("Alice", 0.0, "RED", null, r1);
        r1.setRocketPlayer(player1);
        Rocket r2 = new Rocket(null);
        Player player2 = new Player("Bob", 0.0, "BLUE", null, r2);
        r2.setRocketPlayer(player2);
        Rocket r3 = new Rocket(null);
        Player player3 = new Player("Charlie", 0.0, "YELLOW", null, r3);
        r3.setRocketPlayer(player3);

        // Sets numRounds and boardLocation for the players
        player1.getMyRocket().setNumRounds(3);
        player1.getMyRocket().setBoardLocation(5);

        player2.getMyRocket().setNumRounds(5);
        player2.getMyRocket().setBoardLocation(7);

        player3.getMyRocket().setNumRounds(5);
        player3.getMyRocket().setBoardLocation(6);

        // Creates a Gameboard and adds the rockets of the players
        Gameboard gameboard = new Gameboard(new ArrayList<>());
        gameboard.setController(new Controller());
        gameboard.getRocketArray().add(player1.getMyRocket());
        gameboard.getRocketArray().add(player2.getMyRocket());
        gameboard.getRocketArray().add(player3.getMyRocket());

        // Prints the order before sorting
        System.out.println("Before sorting:");
        for (Rocket rocket : gameboard.getRocketArray()) {
            System.out.println(rocket.getRocketPlayer().getNickname() + " => rounds: " + rocket.getNumRounds() + " loc: " + rocket.getBoardLocation());
        }

        // Sorts the players with orderPlayer
        gameboard.orderPlayer();

        // Prints the order after sorting
        System.out.println("After sorting:");
        for (Rocket rocket : gameboard.getRocketArray()) {
            System.out.println(rocket.getRocketPlayer().getNickname() + " => rounds: " + rocket.getNumRounds() + " loc: " + rocket.getBoardLocation());
        }

        // Checks that the players are sorted correctly
        assertEquals("Bob", gameboard.getRocketArray().get(0).getRocketPlayer().getNickname(), "First player should be Bob");
        assertEquals("Charlie", gameboard.getRocketArray().get(1).getRocketPlayer().getNickname(), "Second player should be Charlie");
        assertEquals("Alice", gameboard.getRocketArray().get(2).getRocketPlayer().getNickname(), "Third player should be Alice");
    }

    @Test
    public void testDeletePlayer() {
        // Creates RocketPlayer and Rocket for one player
        Rocket rocket = new Rocket(null);
        Player player = new Player("Alice", 0.0, "RED", null, rocket);
        rocket.setRocketPlayer(player);

        // Puts the rocket on the gameboard at a position
        Gameboard gameboard = new Gameboard(new ArrayList<>());
        gameboard.getRocketArray().add(rocket);
        gameboard.getPathArray()[5] = player.getColor(); // Links the colour to position 5

        // Checks that the rocket and the colour are there before the removal
        assertEquals(1, gameboard.getRocketArray().size(), "Rocket array should contain 1 rocket before deletion.");
        assertEquals("RED", gameboard.getPathArray()[5], "The color RED should be associated with position 5 before deletion.");

        // Calls deletePlayer to remove the player
        gameboard.deletePlayer(player);

        // Checks that the rocket was removed
        assertEquals(0, gameboard.getRocketArray().size(), "Rocket array should be empty after deletion.");
        // Checks that the colour was removed from its position on the board
        assertNull(gameboard.getPathArray()[5], "The color at position 5 should be null after deletion.");
    }

    @Test
    public void testStartFirstHourglass() throws InterruptedException {
        Controller controller = new Controller();
        Rocket rocket = new Rocket(null);
        Gameboard gameboard = new Gameboard(new ArrayList<>());
        gameboard.getRocketArray().add(rocket);
        // Simulates the call that starts the first hourglass
        gameboard.startFirstHourglass();

        // Checks that the timer is running
        assertTrue(gameboard.isTimerRunning(), "The timer should be running after starting the first hourglass.");
        assertEquals(1, gameboard.getHourglassFlip(), "Hourglass flip count should be 1 after first flip.");

        // Checks that a second hourglass cannot start while the first is still running
        gameboard.startFirstHourglass();
        assertTrue(gameboard.isTimerRunning(), "The timer should still be running after trying to start it again.");
    }

    /** Puts the board in a game that is being built, with an hourglass of one second. */
    private Controller startBuilding(Gameboard gameboard) {
        Game game = new Game(2, null, null);
        game.setGameState(GameState.BUILDING);
        Controller controller = new Controller(game) {
            @Override
            public void startFlightPhase() {
                game.setGameState(GameState.FLIGHT);
            }
        };
        game.setController(controller);
        gameboard.setController(controller);
        gameboard.setHourglassSeconds(1);
        return controller;
    }

    private void waitForTheHourglass(Gameboard gameboard) throws InterruptedException {
        for (int i = 0; i < 100 && gameboard.isTimerRunning(); i++) Thread.sleep(50);
        assertFalse(gameboard.isTimerRunning(), "Timer should have finished");
    }

    @Test
    public void testOptionalFlipByPlayer() throws InterruptedException {
        Rocket rocket = new Rocket(null);
        Player player = new Player("Bob", 0.0, "RED", null, rocket);
        rocket.setRocketPlayer(player);
        Gameboard gameboard = new Gameboard(new ArrayList<>());
        startBuilding(gameboard);

        // Simulates the first start of the hourglass
        gameboard.startFirstHourglass();
        gameboard.optionalFlipByPlayer(rocket); // Too early: the sand is still falling
        assertEquals(1, gameboard.getHourglassFlip(), "The hourglass cannot be flipped while it is running.");
        waitForTheHourglass(gameboard);

        // Anybody can flip it the second time
        gameboard.optionalFlipByPlayer(rocket);
        assertEquals(2, gameboard.getHourglassFlip(), "The hourglass flip count should increase after the player flips it.");
        waitForTheHourglass(gameboard);

        // The last flip is only for a player who has completed the assembly
        gameboard.optionalFlipByPlayer(rocket);
        assertEquals(2, gameboard.getHourglassFlip(), "The last flip needs a finished ship.");
        player.setHasCompletedAssembly(true);
        gameboard.optionalFlipByPlayer(rocket);
        assertEquals(3, gameboard.getHourglassFlip(), "With a finished ship the last flip is allowed.");
        waitForTheHourglass(gameboard);
    }




    @Test
    public void testAllGame() {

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
        Card carta1 = new AbandonedShip(mainDeck, 3,-1,2,0, 2);
        Card carta2 = new Planets(mainDeck, 0 , 3, 1, 0, null);
        Card carta3 = new Smugglers(mainDeck, 0, 1, 2, 0,8, null, 3);
        Card carta4 = new AbandonedStation(mainDeck, 0, 2, 2, 0,8, null);
        Card carta5 = new MeteorSwarm(mainDeck, 0, 3, 2, 0,null);
        Card carta6 = new Slavers(mainDeck, 3, 2, 1, 0,5,  3);
        Card carta7 = new Stardust(mainDeck, 2, 4, 2,0);
        Card carta8 = new OpenSpace(mainDeck, 0, 5, 2, 0,null);
        Card carta10 = new Pirates(mainDeck, 3, 4, 2, 0,1, null);
        Card carta11 = new Slavers(mainDeck, 3, 4, 1, 0,5,  3);
        Card carta12 = new Stardust(mainDeck, 2, 5, 1,0);

        mainDeck.addToMainDeck(carta1);
        mainDeck.addToMainDeck(carta2);
        mainDeck.addToMainDeck(carta3);
        mainDeck.addToMainDeck(carta4);
        mainDeck.addToMainDeck(carta5);
        mainDeck.addToMainDeck(carta6);
        mainDeck.addToMainDeck(carta7);
        mainDeck.addToMainDeck(carta8);
        mainDeck.addToMainDeck(carta10);
        mainDeck.addToMainDeck(carta11);
        mainDeck.addToMainDeck(carta12);


        System.out.println("Length of the main deck: " + mainDeck.mainDeck.size());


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



        List<Rocket> rocketArray = new ArrayList<>(4);

        //First player
        Controller controller = new Controller();
        PlayerBoard playerBoard1 = new PlayerBoard(null, controller);
        Rocket rocket1 = new Rocket(null);
        rocket1.setBoardLocation(1);
        Player player1 = new Player("Rocky", 0.0, "green", playerBoard1, rocket1);
        playerBoard1.setPlayer(player1);
        rocket1.setRocketPlayer(player1);
        rocketArray.add(rocket1);

        //Second player
        PlayerBoard playerBoard2 = new PlayerBoard(null, controller);
        Rocket rocket2 = new Rocket(null);
        rocket2.setBoardLocation(1);
        Player player2 = new Player("David", 0.0, "yellow", playerBoard2, rocket2);
        playerBoard2.setPlayer(player2);
        rocket2.setRocketPlayer(player2);
        rocketArray.add(rocket2);

        //Third player

        PlayerBoard playerBoard3 = new PlayerBoard(null, controller);
        Rocket rocket3 = new Rocket(null);
        rocket3.setBoardLocation(2);
        Player player3 = new Player("Nicolas", 0.0, "red", playerBoard3, rocket3);
        playerBoard3.setPlayer(player3);
        rocket3.setRocketPlayer(player3);
        rocketArray.add(rocket3);

        //Fourth player
        PlayerBoard playerBoard4 = new PlayerBoard(null, controller);
        Rocket rocket4 = new Rocket(null);
        rocket4.setBoardLocation(3);
        Player player4 = new Player("Anita", 0.0, "blue", playerBoard4, rocket4);
        playerBoard4.setPlayer(player4);
        rocket4.setRocketPlayer(player4);
        rocketArray.add(rocket4);



        Gameboard gameboard = new Gameboard(rocketArray);
        gameboard.setDeck(mainDeck);

        // Initiliaziation of the player position
        gameboard.locatePlayersStart();











    }

    @Test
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
        Card carta1 = new AbandonedShip(mainDeck, 3,-1,2,0 ,2);
        Card carta2 = new Planets(mainDeck, 0 , 3, 1, 0,null);
        Card carta3 = new Smugglers(mainDeck, 0, 1, 2, 0,8, null, 3);
        Card carta4 = new AbandonedStation(mainDeck, 0, 2, 2, 0,8, null);
        Card carta5 = new MeteorSwarm(mainDeck, 0, 3, 2, 0,null);
        Card carta6 = new Slavers(mainDeck, 3, 2, 1, 0,5,  3);
        Card carta7 = new Stardust(mainDeck, 2, 4, 2,0);
        Card carta8 = new OpenSpace(mainDeck, 0, 5, 2, 0,null);
        Card carta10 = new Pirates(mainDeck, 3, 4, 2, 0,1, null);
        Card carta11 = new Slavers(mainDeck, 3, 4, 1, 0,5,  3);
        Card carta12 = new Stardust(mainDeck, 2, 5, 1,0);


        mainDeck.addToMainDeck(carta1);
        mainDeck.addToMainDeck(carta2);
        mainDeck.addToMainDeck(carta3);
        mainDeck.addToMainDeck(carta4);
        mainDeck.addToMainDeck(carta5);
        mainDeck.addToMainDeck(carta6);
        mainDeck.addToMainDeck(carta7);
        mainDeck.addToMainDeck(carta8);
        mainDeck.addToMainDeck(carta10);
        mainDeck.addToMainDeck(carta11);
        mainDeck.addToMainDeck(carta12);

        System.out.println("Length of the main deck: " + mainDeck.mainDeck.size());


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



        List<Rocket> rocketArray = new ArrayList<>(4);

        //First player
        Controller controller = new Controller();
        PlayerBoard playerBoard1 = new PlayerBoard(null, controller);
        Rocket rocket1 = new Rocket(null);
        rocket1.setBoardLocation(0);
        Player player1 = new Player("Rocky", 0.0, "green", playerBoard1, rocket1);
        playerBoard1.setPlayer(player1);
        rocket1.setRocketPlayer(player1);
        rocketArray.add(rocket1);

        //Second player
        PlayerBoard playerBoard2 = new PlayerBoard(null, controller);
        Rocket rocket2 = new Rocket(null);
        rocket2.setBoardLocation(1);
        Player player2 = new Player("David", 0.0, "yellow", playerBoard2, rocket2);
        playerBoard2.setPlayer(player2);
        rocket2.setRocketPlayer(player2);
        rocketArray.add(rocket2);

        //Third player
        PlayerBoard playerBoard3 = new PlayerBoard(null, controller);
        Rocket rocket3 = new Rocket(null);
        rocket3.setBoardLocation(2);
        Player player3 = new Player("Nicolas", 0.0, "red", playerBoard3, rocket3);
        playerBoard3.setPlayer(player3);
        rocket3.setRocketPlayer(player3);
        rocketArray.add(rocket3);

        //Fourth player
        PlayerBoard playerBoard4 = new PlayerBoard(null, controller);
        Rocket rocket4 = new Rocket(null);
        rocket4.setBoardLocation(3);
        Player player4 = new Player("Anita", 0.0, "blue", playerBoard4, rocket4);
        playerBoard4.setPlayer(player4);
        rocket4.setRocketPlayer(player4);
        rocketArray.add(rocket4);



        Gameboard gameboard = new Gameboard( rocketArray);
        gameboard.setController(controller);
        gameboard.setDeck(mainDeck);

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

    @Test
    public void testGameBoardSoprassi() {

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
        Card carta1 = new AbandonedShip(mainDeck, 3,-1,2,0, 2);
        Card carta2 = new Planets(mainDeck, 0 , 3, 1,0, null);
        Card carta3 = new Smugglers(mainDeck, 0, 1, 2,0, 8, null, 3);
        Card carta4 = new AbandonedStation(mainDeck, 0, 2, 2,0, 8, null);
        Card carta5 = new MeteorSwarm(mainDeck, 0, 3, 2,0, null);
        Card carta6 = new Slavers(mainDeck, 3, 2, 1,0, 5,  3);
        Card carta7 = new Stardust(mainDeck, 2, 4, 2,0);
        Card carta8 = new OpenSpace(mainDeck, 0, 5, 2,0, null);
        Card carta10 = new Pirates(mainDeck, 3, 4, 2,0, 1, null);
        Card carta11 = new Slavers(mainDeck, 3, 4, 1,0, 5,  3);
        Card carta12 = new Stardust(mainDeck, 2, 5, 1,0);

        mainDeck.addToMainDeck(carta1);
        mainDeck.addToMainDeck(carta2);
        mainDeck.addToMainDeck(carta3);
        mainDeck.addToMainDeck(carta4);
        mainDeck.addToMainDeck(carta5);
        mainDeck.addToMainDeck(carta6);
        mainDeck.addToMainDeck(carta7);
        mainDeck.addToMainDeck(carta8);
        mainDeck.addToMainDeck(carta10);
        mainDeck.addToMainDeck(carta11);
        mainDeck.addToMainDeck(carta12);

        System.out.println("Length of the main deck: " + mainDeck.mainDeck.size());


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
        Controller controller = new Controller();
        PlayerBoard playerBoard1 = new PlayerBoard(null, controller);
        Rocket rocket1 = new Rocket(null);
        rocket1.setBoardLocation(0);
        Player player1 = new Player("Rocky", 0.0, "green", playerBoard1, rocket1);
        playerBoard1.setPlayer(player1);
        rocket1.setRocketPlayer(player1);
        rocketArray[0] = rocket1;

        //Second player
        PlayerBoard playerBoard2 = new PlayerBoard(null, controller);
        Rocket rocket2 = new Rocket(null);
        rocket2.setBoardLocation(1);
        Player player2 = new Player("David", 0.0, "yellow", playerBoard2, rocket2);
        playerBoard2.setPlayer(player2);
        rocket2.setRocketPlayer(player2);
        rocketArray[1] = rocket2;

        //Third player
        PlayerBoard playerBoard3 = new PlayerBoard(null, controller);
        Rocket rocket3 = new Rocket(null);
        rocket3.setBoardLocation(2);
        Player player3 = new Player("Nicolas", 0.0, "red", playerBoard3, rocket3);
        playerBoard3.setPlayer(player3);
        rocket3.setRocketPlayer(player3);
        rocketArray[2] = rocket3;

        //Fourth player
        PlayerBoard playerBoard4 = new PlayerBoard(null, controller);
        Rocket rocket4 = new Rocket(null);
        rocket4.setBoardLocation(3);
        Player player4 = new Player("Anita", 0.0, "blue", playerBoard4, rocket4);
        playerBoard4.setPlayer(player4);
        rocket4.setRocketPlayer(player4);
        rocketArray[3] = rocket4;



        Gameboard gameboard = new Gameboard(new ArrayList<>(List.of(rocketArray)));
        gameboard.setController(controller);
        gameboard.setDeck(mainDeck);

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

    /**
     * checks the first flip of the hourglass when the game is in the BUILDING state
     *
     */
    @Test
    public void testFirstHourglassStart() throws InterruptedException {

        Deck deck = new Deck();
        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(0);
        Player player = new Player("Nick", 0.0, "red", null, rocket);
        rocket.setRocketPlayer(player);
        //array with a single rocket, for simplicity
        List<Rocket> rocketArray = new ArrayList<>();
        rocketArray.add(rocket);

        //gameboard with 1 rocket
        Gameboard gameboard = new Gameboard(rocketArray);
        gameboard.setDeck(deck);

        // starts the first run of the hourglass
        gameboard.startFirstHourglass();
        Thread.sleep(2000);

        // checks
        Thread.sleep(350);
        assertEquals(true, gameboard.isTimerRunning(), "The hourglass should be running");
        assertEquals( 1, gameboard.getHourglassFlip(),"The hourglass should be at phase 1");
    }

    /**
     * Simulates the first automatic flip
     * Waits for it to finish
     * Simulates a second, valid flip made by a player who has completed the assembly
     * checks that the number of flips is 2
     * and that the timer is no longer running
     */

    @Test
    public void testOptionalFlipValid() throws InterruptedException {
        Deck deck = new Deck();
        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(0);
        Player player = new Player("Nick", 0.0, "red", null, rocket);
        rocket.setRocketPlayer(player);
        player.setHasCompletedAssembly(true); // Allows the final flip
        List<Rocket> rockets = new ArrayList<>();
        rockets.add(rocket);

        Gameboard gameboard = new Gameboard(rockets);
        startBuilding(gameboard);
        gameboard.setDeck(deck);

        // Simulates 1 flip already done
        gameboard.startFirstHourglass();
        waitForTheHourglass(gameboard); // waits for the end of the first timer

        // Now the player's flip
        gameboard.optionalFlipByPlayer(rocket);
        waitForTheHourglass(gameboard); // waits for the end of the second timer

        // Checks that this is the second flip and the timer is no longer running
        assertEquals(2, gameboard.getHourglassFlip());
        assertEquals(false, gameboard.isTimerRunning(), "Timer should have finished");
    }

    /**
     *
     * Simulates the final flip by a player who has finished the ship
     */
    @Test
    public void testFinalFlipByCompletedPlayer() throws InterruptedException {
        Deck deck = new Deck();
        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(0);
        Player player = new Player("Nick", 0.0, "red", null, rocket);
        rocket.setRocketPlayer(player);
        player.setHasCompletedAssembly(true); // ship finished
        List<Rocket> rockets = new ArrayList<>(List.of(rocket));

        Gameboard gameboard = new Gameboard(rockets);
        Controller controller = startBuilding(gameboard);
        gameboard.setDeck(deck);

        gameboard.startFirstHourglass(); // Flip 1
        waitForTheHourglass(gameboard);

        gameboard.optionalFlipByPlayer(rocket); // Flip 2
        waitForTheHourglass(gameboard);

        // Now simulates the click of the player who has finished the ship
        gameboard.optionalFlipByPlayer(rocket); // Flip 3
        waitForTheHourglass(gameboard);

        assertEquals( 3, gameboard.getHourglassFlip(), "The game must be at the final phase");
        assertEquals(false, gameboard.isTimerRunning(),"The timer must be finished");
        for (int i = 0; i < 100 && controller.getGame().getGameState() == GameState.BUILDING; i++) Thread.sleep(50);
        assertEquals(GameState.FLIGHT, controller.getGame().getGameState(), "The flight must start by itself");
    }





}