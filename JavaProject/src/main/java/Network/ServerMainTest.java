package Network;

import Controller.Controller;
import Model.Game;
import Model.GameState;
import Network.Rmi.GameServerImpl;
import Network.Rmi.GameServerInterface;
import Network.RoomManager;
import Network.Socket.SocketServerManager;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class ServerMainTest {
    public static void main(String[] args) {
        try {
            // Configura l'indirizzo IP del server
            String serverIp = "10.173.216.98";
            String port = "1099";
            System.setProperty("java.rmi.server.hostname", serverIp);

            // Avvia RMI registry sulla porta 1099
            LocateRegistry.createRegistry(1099);

            // Crea RoomManager condiviso
            RoomManager roomManager = new RoomManager();

            // Inizializza Game e Controller
//            Game game = new Game(0, null, null);
//            Controller controller = new Controller(game);
//            game.setController(controller);
//            game.setGameState(GameState.LOGIN);

            // Crea il server RMI e lo registra nel registry
            GameServerImpl rmiServer = new GameServerImpl(null, null, roomManager);
            Naming.rebind("//" + serverIp + ":" + port + "/GameServer", rmiServer);
            System.out.println("[RMI] Server attivo su: " + serverIp + ":" + port + "/GameServer");

            // Avvia il server Socket
            int socketPort = 2728;
            SocketServerManager socketServer = new SocketServerManager(socketPort, roomManager);
            socketServer.start();
            System.out.println("[Socket] Server attivo su porta: " + socketPort);

        } catch (Exception e) {
            System.err.println("❌ Errore avvio server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}