package Network;

import Controller.Controller;
import Message.FinishedBuildingMessage;
import Model.*;
import Network.Rmi.GameServerImpl;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
//
/**
 * Server che supporta sia client RMI che Socket.
 * Deve essere eseguito sul computer che funge da host della partita.
 */
//
public class ServerMainTest {

    public static void main(String[] args) {
        try {

            // Sostituisci con il tuo IP locale o pubblico
            String serverIp = "172.20.10.12";
            System.setProperty("java.rmi.server.hostname", serverIp);

            // Avvia RMI registry sulla porta 1099
            LocateRegistry.createRegistry(1099);


            // Inizializza model e controller
            Deck deck = new Deck();
            Gameboard board = new Gameboard(null, deck);
            Game game = new Game(0, deck, board);
            Controller controller = new Controller(game);

            game.setGameState(GameState.LOGIN);


            // Avvia server RMI
            GameServerImpl rmiServer = new GameServerImpl(game, controller);
            Naming.rebind("//" + serverIp + ":1099/GameServer", rmiServer);
            System.out.println("[RMI] Server attivo su: " + serverIp + ":1099/GameServer");


            /**
            Thread.sleep(5_0000);
            Player player1 = controller.getOnlinePlayers().get(0);
            controller.onMessageReceived(new FinishedBuildingMessage(player1.getNickname()), controller.getConnectedClients().get(player1.getNickname()));
            Thread.sleep(5_0000);
             **/


        } catch (Exception e) {
            System.err.println("Errore avvio server: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
