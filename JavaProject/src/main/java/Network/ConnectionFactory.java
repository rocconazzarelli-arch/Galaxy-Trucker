package Network;

import Message.JoinGameMessage;
import Network.Rmi.*;
import Network.Socket.SocketClient;
import View.TUI.TUI;

import java.io.Serializable;

/**
 * Factory per creare la connessione Socket o RMI, restituendo un ClientConnection.
 */

public class ConnectionFactory implements Serializable {


    public static ClientConnection createConnection (int connectionType, String username, String address, int port, View.View view) throws Exception {
        // handler comune per entrambe le connessioni
        GameClientHandlerImpl handler = new GameClientHandlerImpl(view);

        if (connectionType == 0) {

            //  SOCKET CONNECTION
            SocketClient socketClient = new SocketClient(address, port, handler, username);
            socketClient.sendMessageToServer(new JoinGameMessage(socketClient.getNickname(), username));

            return socketClient;  // socketClient implementa ClientConnection

        }
        //
        else
        {

            //  RMI CONNECTION
            GameServerInterface server = (GameServerInterface) java.rmi.Naming.lookup("//" + address + ":" + port + "/GameServer");
            GameClientImpl clientStub = new GameClientImpl(handler, username, view); //modifica per Gui
            RmiClientConnection connection = new RmiClientConnection(clientStub, username,  server);
            TUI myTUI = ((TUI) view);
            myTUI.setConnection(connection);
            connection.setMyServer( server);
            server.registerClient(username, connection);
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
}
