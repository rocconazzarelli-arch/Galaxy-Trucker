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


        // Muove il razzo di 3 passi
        game.getBoard().movePlayer(Alice.getMyRocket(), 3);
        // Verifica che la posizione del razzo sia cambiata correttamente
        assertEquals(2, Alice.getMyRocket().getBoardLocation(), "The rocket should move 3 steps forward.");

        // Muove il razzo di -2 passi
        game.getBoard().movePlayer(Alice.getMyRocket(), -2);
        // Verifica che la posizione del razzo sia cambiata correttamente
        assertEquals(0, Alice.getMyRocket().getBoardLocation(), "The rocket should move 3 steps forward.");

        // Muove il razzo di 2.5 passi (si deve spostare solo di 2)
        game.getBoard().movePlayer(Alice.getMyRocket(), 2.5);
        // Verifica che la posizione del razzo sia cambiata correttamente
        assertEquals(2, Alice.getMyRocket().getBoardLocation(), "The rocket should move 3 steps forward.");

        // Muove il secondo rocket nella stessa casella del primo
        game.getBoard().movePlayer(Bob.getMyRocket(), 6);
        // Verifica che la posizione del razzo non abbia fatto "collisione" con il razzo 2 ma lo sorpassi
        assertEquals(3, Bob.getMyRocket().getBoardLocation(), "The rocket should skip the occupied tile.");
    }




    @Test
    public void testOrderPlayer() {
        // Crea RocketPlayer e Rocket per 3 giocatori
        Rocket r1 = new Rocket(null);
        Player player1 = new Player("Alice", 0.0, "RED", null, r1);
        r1.setRocketPlayer(player1);
        Rocket r2 = new Rocket(null);
        Player player2 = new Player("Bob", 0.0, "BLUE", null, r2);
        r2.setRocketPlayer(player2);
        Rocket r3 = new Rocket(null);
        Player player3 = new Player("Charlie", 0.0, "YELLOW", null, r3);
        r3.setRocketPlayer(player3);

        // Imposta numRounds e boardLocation per i giocatori
        player1.getMyRocket().setNumRounds(3);
        player1.getMyRocket().setBoardLocation(5);

        player2.getMyRocket().setNumRounds(5);
        player2.getMyRocket().setBoardLocation(7);

        player3.getMyRocket().setNumRounds(5);
        player3.getMyRocket().setBoardLocation(6);

        // Crea un Gameboard e aggiungi i razzi dei giocatori
        Gameboard gameboard = new Gameboard(new ArrayList<>());
        gameboard.getRocketArray().add(player1.getMyRocket());
        gameboard.getRocketArray().add(player2.getMyRocket());
        gameboard.getRocketArray().add(player3.getMyRocket());

        // Stampa l'ordine prima del sorting
        System.out.println("Before sorting:");
        for (Rocket rocket : gameboard.getRocketArray()) {
            System.out.println(rocket.getRocketPlayer().getNickname() + " => rounds: " + rocket.getNumRounds() + " loc: " + rocket.getBoardLocation());
        }

        // Ordina i giocatori con orderPlayer
        gameboard.orderPlayer();

        // Stampa l'ordine dopo il sorting
        System.out.println("After sorting:");
        for (Rocket rocket : gameboard.getRocketArray()) {
            System.out.println(rocket.getRocketPlayer().getNickname() + " => rounds: " + rocket.getNumRounds() + " loc: " + rocket.getBoardLocation());
        }

        // Verifica che i giocatori siano ordinati correttamente
        assertEquals("Bob", gameboard.getRocketArray().get(0).getRocketPlayer().getNickname(), "First player should be Bob");
        assertEquals("Charlie", gameboard.getRocketArray().get(1).getRocketPlayer().getNickname(), "Second player should be Charlie");
        assertEquals("Alice", gameboard.getRocketArray().get(2).getRocketPlayer().getNickname(), "Third player should be Alice");
    }

    @Test
    public void testDeletePlayer() {
        // Crea RocketPlayer e Rocket per un giocatore
        Rocket rocket = new Rocket(null);
        Player player = new Player("Alice", 0.0, "RED", null, rocket);
        rocket.setRocketPlayer(player);

        // Imposta il razzo nella gameboard e una posizione
        Gameboard gameboard = new Gameboard(new ArrayList<>());
        gameboard.getRocketArray().add(rocket);
        gameboard.getPathArray()[5] = player.getColor(); // Associa il colore alla posizione 5

        // Verifica che prima della rimozione, il razzo e il colore siano presenti
        assertEquals(1, gameboard.getRocketArray().size(), "Rocket array should contain 1 rocket before deletion.");
        assertEquals("RED", gameboard.getPathArray()[5], "The color RED should be associated with position 5 before deletion.");

        // Chiama deletePlayer per rimuovere il giocatore
        gameboard.deletePlayer(player);

        // Verifica che il razzo sia stato rimosso
        assertEquals(0, gameboard.getRocketArray().size(), "Rocket array should be empty after deletion.");
        // Verifica che il colore sia stato rimosso dalla posizione sulla board
        assertNull(gameboard.getPathArray()[5], "The color at position 5 should be null after deletion.");
    }

    @Test
    public void testStartFirstHourglass() throws InterruptedException {
        Controller controller = new Controller();
        Rocket rocket = new Rocket(null);
        Gameboard gameboard = new Gameboard(new ArrayList<>());
        gameboard.getRocketArray().add(rocket);
        // Simula la chiamata per iniziare la prima clessidra
        gameboard.startFirstHourglass();

        // Verifica che il timer sia in esecuzione
        assertTrue(gameboard.isTimerRunning(), "The timer should be running after starting the first hourglass.");
        assertEquals(1, gameboard.getHourglassFlip(), "Hourglass flip count should be 1 after first flip.");

        // Verifica che non possiamo avviare una seconda clessidra mentre la prima è ancora in esecuzione
        gameboard.startFirstHourglass();
        assertTrue(gameboard.isTimerRunning(), "The timer should still be running after trying to start it again.");
    }

    @Test
    public void testOptionalFlipByPlayer() throws InterruptedException {
        Controller controller = new Controller();
        Rocket rocket = new Rocket(null);
        Player player = new Player("Bob", 0.0, "RED", null, rocket);
        rocket.setRocketPlayer(player);
        Gameboard gameboard = new Gameboard(new ArrayList<>());
        // Simula il primo avvio della clessidra
        gameboard.startFirstHourglass();
        Thread.sleep(4_000);

        // Test per verificare che la clessidra possa essere girata solo se il giocatore ha completato l'assemblaggio
        gameboard.optionalFlipByPlayer(rocket);  // Dovrebbe fallire perché non ha completato l'assemblaggio

        // Impostiamo il giocatore come "ha completato l'assemblaggio" per il secondo tentativo
        rocket.getRocketPlayer().setHasCompletedAssembly(true);

        // Ora, prova a girare la clessidra
        gameboard.optionalFlipByPlayer(rocket);
        assertEquals(2, gameboard.getHourglassFlip(), "The hourglass flip count should increase after the player flips it.");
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



        Gameboard gameboard = new Gameboard(List.of(rocketArray));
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
     * verifica il primo flip della clessidra quando il gioco è in stato di BUILDING
     *
     */
    @Test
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
        Gameboard gameboard = new Gameboard(rocketArray);
        gameboard.setDeck(deck);

        // avvio primo giro di clessidra
        gameboard.startFirstHourglass();
        Thread.sleep(2000);

        // verifiche
        Thread.sleep(350);
        assertEquals(true, gameboard.isTimerRunning(), "La clessidra dovrebbe essere attiva");
        assertEquals( 1, gameboard.getHourglassFlip(),"La clessidra dovrebbe essere alla fase 1");
    }

    /**
     * Simulo primo flip automatico
     * Attendo che finisca
     * Simulo secondo flip valido effettuato da un giocatore che ha completato assemblaggio
     * verifica che il numero di flip sia 2
     * e che il timer non sia piu attivo
     */

    @Test
    public void testOptionalFlipValid() throws InterruptedException {
        Deck deck = new Deck();
        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(0);
        Player player = new Player("Nick", 0.0, "red", null, rocket);
        rocket.setRocketPlayer(player);
        player.setHasCompletedAssembly(true); // Consente il flip finale
        List<Rocket> rockets = new ArrayList<>();
        rockets.add(rocket);

        Gameboard gameboard = new Gameboard(rockets);
        gameboard.setDeck(deck);

        // Simula già 1 flip
        gameboard.startFirstHourglass();
        Thread.sleep(4000); // aspetta la fine del primo timer

        // Ora flip del giocatore
        gameboard.optionalFlipByPlayer(rocket);
        Thread.sleep(4000); // aspetta la fine del secondo timer

        // Verifica che ora siamo al secondo flip e il timer non è più attivo
        assertEquals(2, gameboard.getHourglassFlip());
        assertEquals(false, gameboard.isTimerRunning(), "Timer should have finished");
    }

    /**
     *
     * Simula flip finale da parte di giocatore che ha terminato assemblaggio nave
     */
    @Test
    public void testFinalFlipByCompletedPlayer() throws InterruptedException {
        Deck deck = new Deck();
        Rocket rocket = new Rocket(null);
        rocket.setBoardLocation(0);
        Player player = new Player("Nick", 0.0, "red", null, rocket);
        rocket.setRocketPlayer(player);
        player.setHasCompletedAssembly(true); // finito la nave
        List<Rocket> rockets = List.of(rocket);

        Gameboard gameboard = new Gameboard(rockets);
        gameboard.setDeck(deck);

        gameboard.startFirstHourglass(); // Flip 1
        Thread.sleep(4000);

        gameboard.optionalFlipByPlayer(rocket); // Flip 2
        Thread.sleep(4000);

        // Ora simuliamo il click del giocatore che ha finito la nave
        gameboard.optionalFlipByPlayer(rocket); // Flip 3
        Thread.sleep(4000);

        assertEquals( 3, gameboard.getHourglassFlip(), "Il gioco deve essere alla fase finale");
        assertEquals(false, gameboard.isTimerRunning(),"Il timer deve essere finito");
    }





}