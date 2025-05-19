package Network;

import Controller.Controller;
import Model.*;
import Network.Rmi.GameServerImpl;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

/**
 * Server che supporta sia client RMI che Socket.
 * Deve essere eseguito sul computer che funge da host della partita.
 */
public class ServerMainTest {

    public static void main(String[] args) {
        try {
            // Configura l'indirizzo IP del server
            String serverIp = "172.20.10.2";
            String port = "1099";
            System.setProperty("java.rmi.server.hostname", serverIp);

            // Avvia RMI registry sulla porta 1099
            LocateRegistry.createRegistry(1099);

//            // Inizializza model e controller
//            Deck deck = new Deck();
//            Gameboard board = new Gameboard(null, deck);
              Game game = new Game(0, null, null);
              Controller controller = new Controller(game);

            game.setGameState(GameState.LOGIN);

            // Avvia server RMI (binding al registry)
            GameServerImpl rmiServer = new GameServerImpl(game, controller);
            Naming.rebind("//" + serverIp + ":" + port + "/GameServer", rmiServer);
            System.out.println("[RMI] Server attivo su: " + serverIp + ":" + port + "/GameServer");

            // Il server resta attivo, in attesa di richieste RMI

        } catch (Exception e) {
            System.err.println("Errore avvio server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
