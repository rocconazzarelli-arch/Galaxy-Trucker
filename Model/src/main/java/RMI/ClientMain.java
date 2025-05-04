package RMI;
import java.util.ArrayList;

import Controller.Controller;
import Message.JoinGameMessage;
import Message.MaxPlayersMessage;
import Message.ReEnterGameMessage;
import Message.UserInfoForLoginMessage;
import Model.*;
import RMI.GameClientImpl;
import RMI.GameServerInterface;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.Map;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;
import RMI.*;
import Message.*;

public class ClientMain {
    public static void main(String[] args) {
        try {

            System.setProperty("java.rmi.server.hostname", "172.20.10.9");
            Scanner scanner = new Scanner(System.in);

            System.out.print("Enter your nickname: ");
            String nickname = scanner.nextLine();

            System.out.println("[DEBUG] Tentativo di connessione al registry RMI...");
            Registry registry = LocateRegistry.getRegistry("172.20.10.3", 1099);

            System.out.println("[DEBUG] Lookup del GameServerInterface...");
            GameServerInterface server = (GameServerInterface) registry.lookup("GameServer");

            GameClientHandler handler = new GameClientHandlerImpl();
            GameClientImpl clientStub = new GameClientImpl(handler, nickname);

            System.out.println("[DEBUG] Registrazione client al server...");
            server.registerClient(nickname, clientStub);
            System.out.println("[CLIENT " + nickname + "] Registered to server");

            System.out.println("Type 'max' if you are the first player to set max players, or 'wait' to skip:");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("max")) {
                System.out.print("Enter max number of players: ");
                int maxPlayers = Integer.parseInt(scanner.nextLine());
                server.sendMessage(new MaxPlayersMessage(nickname, maxPlayers));
                System.out.println("[CLIENT " + nickname + "] Sent MaxPlayersMessage: " + maxPlayers);
                server.sendMessage(new JoinGameMessage(nickname, nickname));
            } else if (input.equalsIgnoreCase("wait")) {
                server.sendMessage(new JoinGameMessage(nickname, nickname));
                System.out.println("Waiting for other players...");
            } else {
                System.out.println("Invalid input, please restart the client and enter 'max' or 'wait'.");
            }






        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}






/**
        List<Rocket> rockets = new ArrayList<>();
        Deck deck = new Deck();

        Game game = new Game(0, null, null);
        Gameboard gameboard = new Gameboard(rockets, null);
        game.setDeck(deck);
        game.setGameBoard(gameboard);


        Controller controller = new Controller(game);
        controller.getGame().setGameState(GameState.LOGIN);


        Rocket rocket1 = new Rocket(null);
        rocket1.setBoardLocation(5);
        Player player1 = new Player("Nick", 0.0, "blu", null, rocket1);
        PlayerBoard playerBoard1 = new PlayerBoard(player1);
        rocket1.setRocketPlayer(player1);
        player1.setMyBoard(playerBoard1);
        rockets.add(rocket1);

        Rocket rocket2 = new Rocket(null);
        rocket2.setBoardLocation(6);
        Player player2 = new Player("Rocky", 0.0, "green", null, rocket2);
        PlayerBoard playerBoard2 = new PlayerBoard(player2);
        rocket2.setRocketPlayer(player2);
        player2.setMyBoard(playerBoard2);
        rockets.add(rocket2);

        Rocket rocket3 = new Rocket(null);
        rocket3.setBoardLocation(7);
        Player player3 = new Player("Anita", 0.0, "green", null, rocket3);
        PlayerBoard playerBoard3 = new PlayerBoard(player3);
        rocket3.setRocketPlayer(player3);
        player3.setMyBoard(playerBoard3);
        rockets.add(rocket3);



        try {

            Registry registry = LocateRegistry.getRegistry("127.0.0.1", 1099);
            GameServerInterface server = (GameServerInterface) registry.lookup("GameServer");


            GameClientHandler handler = new GameClientHandlerImpl();
            GameClientImpl clientstub = new GameClientImpl(handler, "Alice");
            server.registerClient("Alice", clientstub);
            System.out.println("[CLIENT] Registrato come Alice");

            // Manda il messaggio per entrare in gioco
            server.sendMessage(new JoinGameMessage("Alice", "Alice"));
            System.out.println("[CLIENT] JoinGameMessage inviato");

            // Attendi il messaggio di richiesta maxPlayers → Simuliamo risposta dopo 3 sec
            Thread.sleep(3000);
            server.sendMessage(new MaxPlayersMessage("Alice", 3)); // vuole una partita da 3 giocatori
            System.out.println("[CLIENT] MaxPlayersMessage inviato: 3");

            UserInfoForLoginMessage msg1 = new UserInfoForLoginMessage("Rocky", "Rocky");
            server.sendMessage(msg1);

            System.out.println("[CLIENT] Registered successfully.");


            System.out.println("Connected clients: " + server.getController().getConnectedClients());



        } catch (Exception e) {
            e.printStackTrace();
        }}}




/**
        JoinGameMessage joinGameMessage1 = new JoinGameMessage("Rocky", "Rocky");

        try {
            controller.onMessageReceived(joinGameMessage1);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        JoinGameMessage joinGameMessage2 = new JoinGameMessage("Nick", "Nick");

        try {
            controller.onMessageReceived(joinGameMessage2);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        JoinGameMessage joinGameMessage3 = new JoinGameMessage("Anita", "Anita");

        try {
            controller.onMessageReceived(joinGameMessage3);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
 **/