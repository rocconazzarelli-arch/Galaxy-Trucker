package RMI;
import java.util.ArrayList;

import Controller.Controller;
import Message.JoinGameMessage;
import Message.ReEnterGameMessage;
import Message.UserInfoForLoginMessage;
import Model.*;
import RMI.GameClientImpl;
import RMI.GameServerInterface;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.Map;

public class ClientMain {
    public static void main(String[] args) {

        List<Rocket> rockets = new ArrayList<>();
        Deck deck = new Deck();

        Game game = new Game(0, deck, null);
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

            Registry registry = LocateRegistry.getRegistry("172.20.10.8", 1099);
            GameServerInterface server = (GameServerInterface) registry.lookup("GameServer");

            GameClientHandler handler1 = new GameClientHandlerImpl();
            GameClientImpl client1 = new GameClientImpl(handler1, "Rocky");
            server.registerClient("Rocky", client1);
            UserInfoForLoginMessage msg1 = new UserInfoForLoginMessage("Rocky", "Rocky");
            server.sendMessage(msg1);

            /**

            GameClientHandler handler2 = new GameClientHandlerImpl();
            GameClientImpl client2 = new GameClientImpl(handler2, "Nick");
            server.registerClient("Nick", client2);
            UserInfoForLoginMessage msg2 = new UserInfoForLoginMessage("Nick", "Nick");
            server.sendMessage(msg2);

            GameClientHandler handler3 = new GameClientHandlerImpl();
            GameClientImpl client3 = new GameClientImpl(handler3, "Anita");
            server.registerClient("Anita", client3);
            UserInfoForLoginMessage msg3 = new UserInfoForLoginMessage("Anita", "Anita");
            server.sendMessage(msg3);
             **/

            // STAMPA: i client connessi
            // Devi creare un metodo nell'interfaccia GameServerInterface tipo:
            // Map<String, GameClientInterface> getConnectedClients() throws RemoteException;

            System.out.println(server.getController().getConnectedClients());

            System.out.println("[CLIENT] Registered successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }



        // STAMPA: i client connessi
        // Devi creare un metodo nell'interfaccia GameServerInterface tipo:
        // Map<String, GameClientInterface> getConnectedClients() throws RemoteException;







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



    }
}
