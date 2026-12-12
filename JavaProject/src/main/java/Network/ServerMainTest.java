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
            // Sets the IP address of the server
            Scanner scanner = new Scanner(System.in);
            System.out.print("Enter the IP address of the server (e.g. 172.20.10.2): ");
            String serverIp = scanner.nextLine();
            String port = "1098";
            int socketPort = 2727;
            System.setProperty("java.rmi.server.hostname", serverIp);


            // Starts the RMI registry on port 1099
            LocateRegistry.createRegistry(1098);

            // Creates the shared RoomManager
            RoomManager roomManager = new RoomManager();

            // Creates the RMI server and registers it in the registry
            GameServerImpl rmiServer = new GameServerImpl(roomManager);
            Naming.rebind("//" + serverIp + ":" + port + "/GameServer", rmiServer);
            System.out.println("[RMI] Server running on: " + serverIp + ":" + port + "/GameServer");

            // Starts the Socket server
            SocketServerManager socketServer = new SocketServerManager(socketPort, roomManager);
            socketServer.start();
            System.out.println("[Socket] Server running on port: " + socketPort);

        } catch (Exception e) {
            System.err.println("❌ Error while starting the server: " + e.getMessage());
            e.printStackTrace();
        }

    }

}