package Network;

import Controller.Controller;
import Model.Deck;
import Model.Game;
import Model.Gameboard;
import Network.rmi.GameServerImpl;
import Network.socket.SocketServerManager;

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
            String serverIp = "192.168.1.100";
            System.setProperty("java.rmi.server.hostname", serverIp);

            // Avvia RMI registry sulla porta 1099
            LocateRegistry.createRegistry(1099);

            // Inizializza model e controller
            Deck deck = new Deck();
            Gameboard board = new Gameboard(null, deck);
            Game game = new Game(0, deck, board);
            Controller controller = new Controller(game, null);

            // Avvia server RMI
            GameServerImpl rmiServer = new GameServerImpl(game, controller);
            Naming.rebind("//" + serverIp + ":1099/GameServer", rmiServer);
            System.out.println("[RMI] Server attivo su: " + serverIp + ":1099/GameServer");

            // Avvia server Socket sulla porta 2727
            SocketServerManager socketServer = new SocketServerManager(2727, controller);
            socketServer.start();
            System.out.println("[Socket] Server in ascolto su porta 2727");

        } catch (Exception e) {
            System.err.println("Errore avvio server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
