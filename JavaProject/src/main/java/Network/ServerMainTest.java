package Network;

import Controller.Controller;
import Model.Game;
import Model.GameState;
import Network.Rmi.GameServerImpl;
import Network.Rmi.GameServerInterface;
import Network.RoomManager;
import Network.Socket.SocketServerManager;

import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;
import java.util.Scanner;
import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class ServerMainTest {
    public static void main(String[] args) {
        try {
            // Configura l'indirizzo IP del server
            Scanner scanner = new Scanner(System.in);
            System.out.print("Inserisci l'indirizzo IP del server (es. 172.20.10.12): ");
            String serverIp = scanner.nextLine();
            String port = "1099";
            int socketPort = 2728;
            System.setProperty("java.rmi.server.hostname", serverIp);


            // Avvia RMI registry sulla porta 1099
            LocateRegistry.createRegistry(1099);

            // Crea RoomManager condiviso
            RoomManager roomManager = new RoomManager();


            // Crea il server RMI e lo registra nel registry
            GameServerImpl rmiServer = new GameServerImpl(roomManager);
            Naming.rebind("//" + serverIp + ":" + port + "/GameServer", rmiServer);
            System.out.println("[RMI] Server attivo su: " + serverIp + ":" + port + "/GameServer");

            // Avvia il server Socket
            SocketServerManager socketServer = new SocketServerManager(socketPort, roomManager);
            socketServer.start();
            System.out.println("[Socket] Server attivo su porta: " + socketPort);

        } catch (Exception e) {
            System.err.println("❌ Errore avvio server: " + e.getMessage());
            e.printStackTrace();
        }

    }

}