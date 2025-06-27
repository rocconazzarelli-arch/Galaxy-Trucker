package Network;

import Message.JoinGameMessage;
import Network.Rmi.*;
import Network.Socket.SocketClient;
import View.GuiRunner.GUI.Gui;
import View.TUI.TUI;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.rmi.Naming;

/**
 * Factory per creare la connessione Socket o RMI, restituendo un ClientConnection.
 */

public class ConnectionFactory implements Serializable {

//
    public ConnectionFactory()
    {

    }
    public ClientConnection createConnection (int connectionType, String username, String address, int port, View.View view, String roomName) throws Exception {

        // Handler comune per entrambe le connessioni
        GameClientHandlerImpl handler;

        if (view instanceof TUI) {
            handler = new GameClientHandlerImpl((TUI) view);
        } else {
            handler = new GameClientHandlerImpl((Gui) view);
        }

        if (connectionType == 0) {

            // SOCKET CONNECTION
            SocketClient socketClient = new SocketClient(address, port, handler, username, roomName);
            //socketClient.sendMessageToServer(new JoinGameMessage(socketClient.getNickname(), roomName));
            return socketClient;  // socketClient implementa ClientConnection

        }
        else
        {

            System.setProperty("java.rmi.server.hostname", getLocalIPAddress());

            // RMI CONNECTION
            GameServerInterface server = (GameServerInterface) Naming.lookup("//" + address + ":" + port + "/GameServer");
            GameClientImpl clientStub = new GameClientImpl(handler, username, view, roomName);
            RmiClientConnection connection = new RmiClientConnection(clientStub, username, server, roomName); // 👈 nessun cast a GameServerImpl
            connection.setMyServer(server);
            return connection;
        }
    }



    public static int askInterfacePreference() {
        System.out.println("Choose your interface:");
        System.out.println("0 = Text User Interface (TUI)");
        System.out.println("1 = Graphical User Interface (GUI)");

        java.util.Scanner scanner = new java.util.Scanner(System.in);
        int choice = -1;

        while (choice != 0 && choice != 1) {
            System.out.print(">>> ");
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                if (choice != 0 && choice != 1) {
                    System.out.println("Invalid input. Please enter 0 for TUI or 1 for GUI.");
                }
            } else {
                scanner.next(); // discard invalid input
                System.out.println("Invalid input. Please enter a number.");
            }
        }

        return choice;
    }


    public static String getLocalIPAddress() {
        try {
            return java.net.InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            e.printStackTrace();
            return "127.0.0.1"; // fallback sicuro
        }
    }

}
