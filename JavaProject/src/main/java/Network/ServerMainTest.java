package Network;


import Network.RoomManager;
import Controller.Controller;
import Model.*;
import Network.Rmi.GameServerImpl;
import Network.Socket.SocketServerManager;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

/**
 * Server che supporta sia client RMI che Socket.
 * Deve essere eseguito sul computer che funge da host della partita.
 */
//
public class ServerMainTest {
//
    public static void main(String[] args) {
        try {

            // Configura l'indirizzo IP del server
            String serverIp = "172.20.10.12";
            String port = "1099";
            System.setProperty("java.rmi.server.hostname", serverIp);


            // Avvia RMI registry sulla porta 1099
            LocateRegistry.createRegistry(1099);


            // Creare una roomManager unica
            RoomManager roomManager;
            roomManager = new RoomManager();


            // Inizializza model e controller
            /*
              Game game = new Game(0, null, null);
              Controller controller = new Controller(game);
              game.setController(controller);
              game.setGameState(GameState.LOGIN);

             */

            // Avvia server RMI (binding al registry)
            GameServerImpl rmiServer = new GameServerImpl(null, null, roomManager);
            Naming.rebind("//" + serverIp + ":" + port + "/GameServer", rmiServer);
            System.out.println("[RMI] Server attivo su: " + serverIp + ":" + port + "/GameServer");

            // **AVVIA SERVER SOCKET**
            int socketPort = 2727; // stessa porta che usa il client socket
            SocketServerManager socketServer = new SocketServerManager(socketPort, roomManager);
            socketServer.start();  // avvia l'ascolto del server socket
            System.out.println("[Socket] Server attivo su porta: " + socketPort);


            // Ora il server rimane attivo per entrambe le connessioni


        } catch (Exception e) {
            System.err.println("Errore avvio server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
