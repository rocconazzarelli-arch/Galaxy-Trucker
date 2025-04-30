package Model;

import junit.framework.TestCase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameboardTest extends TestCase {


    public void testAllGame()
    {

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
        Card carta8 = new OpenSpace(mainDeck, 0, 5, 2, null);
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



        List<Rocket> rocketArray = new ArrayList<>(4);

        //First player
        PlayerBoard playerBoard1 = new PlayerBoard(null);
        Rocket rocket1 = new Rocket(null);
        rocket1.setBoardLocation(1);
        Player player1 = new Player("Rocky", 0.0, "green", playerBoard1, rocket1);
        playerBoard1.setPlayer(player1);
        rocket1.setRocketPlayer(player1);
        rocketArray.add(rocket1);

        //Second player
        PlayerBoard playerBoard2 = new PlayerBoard(null);
        Rocket rocket2 = new Rocket(null);
        rocket2.setBoardLocation(1);
        Player player2 = new Player("David", 0.0, "yellow", playerBoard2, rocket2);
        playerBoard2.setPlayer(player2);
        rocket2.setRocketPlayer(player2);
        rocketArray.add(rocket2);

        //Third player
        PlayerBoard playerBoard3 = new PlayerBoard(null);
        Rocket rocket3 = new Rocket(null);
        rocket3.setBoardLocation(2);
        Player player3 = new Player("Nicolas", 0.0, "red", playerBoard3, rocket3);
        playerBoard3.setPlayer(player3);
        rocket3.setRocketPlayer(player3);
        rocketArray.add(rocket3);

        //Fourth player
        PlayerBoard playerBoard4 = new PlayerBoard(null);
        Rocket rocket4 = new Rocket(null);
        rocket4.setBoardLocation(3);
        Player player4 = new Player("Anita", 0.0, "blue", playerBoard4, rocket4);
        playerBoard4.setPlayer(player4);
        rocket4.setRocketPlayer(player4);
        rocketArray.add(rocket4);



        Gameboard gameboard = new Gameboard(rocketArray, mainDeck);

        // Initiliaziation of the player position
        gameboard.locatePlayersStart();











    }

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
        Card carta8 = new OpenSpace(mainDeck, 0, 5, 2, null);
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



        List<Rocket> rocketArray = new ArrayList<>(4);

        //First player
        PlayerBoard playerBoard1 = new PlayerBoard(null);
        Rocket rocket1 = new Rocket(null);
        rocket1.setBoardLocation(0);
        Player player1 = new Player("Rocky", 0.0, "green", playerBoard1, rocket1);
        playerBoard1.setPlayer(player1);
        rocket1.setRocketPlayer(player1);
        rocketArray.add(rocket1);

        //Second player
        PlayerBoard playerBoard2 = new PlayerBoard(null);
        Rocket rocket2 = new Rocket(null);
        rocket2.setBoardLocation(1);
        Player player2 = new Player("David", 0.0, "yellow", playerBoard2, rocket2);
        playerBoard2.setPlayer(player2);
        rocket2.setRocketPlayer(player2);
        rocketArray.add(rocket2);

        //Third player
        PlayerBoard playerBoard3 = new PlayerBoard(null);
        Rocket rocket3 = new Rocket(null);
        rocket3.setBoardLocation(2);
        Player player3 = new Player("Nicolas", 0.0, "red", playerBoard3, rocket3);
        playerBoard3.setPlayer(player3);
        rocket3.setRocketPlayer(player3);
        rocketArray.add(rocket3);

        //Fourth player
        PlayerBoard playerBoard4 = new PlayerBoard(null);
        Rocket rocket4 = new Rocket(null);
        rocket4.setBoardLocation(3);
        Player player4 = new Player("Anita", 0.0, "blue", playerBoard4, rocket4);
        playerBoard4.setPlayer(player4);
        rocket4.setRocketPlayer(player4);
        rocketArray.add(rocket4);



        Gameboard gameboard = new Gameboard( rocketArray, mainDeck);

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
        Card carta1 = new AbandonedShip(mainDeck, 3,-1,2, 2);
        Card carta2 = new Planets(mainDeck, 0 , 3, 1, null);
        Card carta3 = new Smugglers(mainDeck, 0, 1, 2, 8, null, 3);
        Card carta4 = new AbandonedStation(mainDeck, 0, 2, 2, 8, null);
        Card carta5 = new MeteorSwarm(mainDeck, 0, 3, 2, null);
        Card carta6 = new Slavers(mainDeck, 3, 2, 1, 5,  3);
        Card carta7 = new Stardust(mainDeck, 2, 4, 2);
        Card carta8 = new OpenSpace(mainDeck, 0, 5, 2, null);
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
        Rocket rocket1 = new Rocket(null);
        rocket1.setBoardLocation(0);
        Player player1 = new Player("Rocky", 0.0, "green", playerBoard1, rocket1);
        playerBoard1.setPlayer(player1);
        rocket1.setRocketPlayer(player1);
        rocketArray[0] = rocket1;

        //Second player
        PlayerBoard playerBoard2 = new PlayerBoard(null);
        Rocket rocket2 = new Rocket(null);
        rocket2.setBoardLocation(1);
        Player player2 = new Player("David", 0.0, "yellow", playerBoard2, rocket2);
        playerBoard2.setPlayer(player2);
        rocket2.setRocketPlayer(player2);
        rocketArray[1] = rocket2;

        //Third player
        PlayerBoard playerBoard3 = new PlayerBoard(null);
        Rocket rocket3 = new Rocket(null);
        rocket3.setBoardLocation(2);
        Player player3 = new Player("Nicolas", 0.0, "red", playerBoard3, rocket3);
        playerBoard3.setPlayer(player3);
        rocket3.setRocketPlayer(player3);
        rocketArray[2] = rocket3;

        //Fourth player
        PlayerBoard playerBoard4 = new PlayerBoard(null);
        Rocket rocket4 = new Rocket(null);
        rocket4.setBoardLocation(3);
        Player player4 = new Player("Anita", 0.0, "blue", playerBoard4, rocket4);
        playerBoard4.setPlayer(player4);
        rocket4.setRocketPlayer(player4);
        rocketArray[3] = rocket4;



        Gameboard gameboard = new Gameboard(List.of(rocketArray), mainDeck);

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
     * verifica il primo flip della clessidra quando il gioco è in stato di BUILDING
     *
     */
    public void testFirstHourglassStart() throws InterruptedException {

        Deck deck = new Deck();
        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(0);
        Player player = new Player("Nick", 0.0, "red", null, rocket);
        rocket.setRocketPlayer(player);
        //array che contiene un rocket per semplicità
        List<Rocket> rocketArray = new ArrayList<>();
        rocketArray.add(rocket);

        //credo gameboard con 1 rocket
        Gameboard gameboard = new Gameboard(rocketArray, deck) {

        };
        // avvio primo giro di clessidra
        gameboard.startFirstHourglass();
        Thread.sleep(2000);

        // verifiche
        Thread.sleep(350);
        assertTrue("La clessidra dovrebbe essere attiva", gameboard.isTimerRunning());
        assertEquals("La clessidra dovrebbe essere alla fase 1", 1, gameboard.getHourglassFlip());




    }

    /**
     * Simulo primo flip automatico
     * Attendo che finisca
     * Simulo secondo flip valido effettuato da un giocatore che ha completato assemblaggio
     * verifica che il numero di flip sia 2
     * e che il timer non sia piu attivo
     */

    public void testOptionalFlipValid() throws InterruptedException {
        Deck deck = new Deck();
        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(0);
        Player player = new Player("Nick", 0.0, "red", null, rocket);
        rocket.setRocketPlayer(player);
        player.setHasCompletedAssembly(true); // Consente il flip finale
        List<Rocket> rockets = new ArrayList<>();
        rockets.add(rocket);

        Gameboard gameboard = new Gameboard(rockets, deck);

        // Simula già 1 flip
        gameboard.startFirstHourglass();
        Thread.sleep(4000); // aspetta la fine del primo timer

        // Ora flip del giocatore
        gameboard.optionalFlipByPlayer(rocket);
        Thread.sleep(4000); // aspetta la fine del secondo timer

        // Verifica che ora siamo al secondo flip e il timer non è più attivo
        assertEquals(2, gameboard.getHourglassFlip());
        assertFalse("Timer should have finished", gameboard.isTimerRunning());
    }

    /**
     *
     * Simula flip finale da parte di giocatore che ha terminato assemblaggio nave
     */
    public void testFinalFlipByCompletedPlayer() throws InterruptedException {
        Deck deck = new Deck();
        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(0);
        Player player = new Player("Nick", 0.0, "red", null, rocket);
        rocket.setRocketPlayer(player);
        player.setHasCompletedAssembly(true); // finito la nave
        List<Rocket> rockets = List.of(rocket);

        Gameboard gameboard = new Gameboard(rockets, deck);

        gameboard.startFirstHourglass(); // Flip 1
        Thread.sleep(4000);

        gameboard.optionalFlipByPlayer(rocket); // Flip 2
        Thread.sleep(4000);

        // Ora simuliamo il click del giocatore che ha finito la nave
        gameboard.optionalFlipByPlayer(rocket); // Flip 3
        Thread.sleep(4000);

        assertEquals("Il gioco deve essere alla fase finale", 3, gameboard.getHourglassFlip());
        assertFalse("Il timer deve essere finito", gameboard.isTimerRunning());
    }





}