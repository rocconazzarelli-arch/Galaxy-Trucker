package Network;

import Message.JoinGameMessage;
import Network.Rmi.*;
import Network.Socket.SocketClient;
//import View.GuiRunner.GUI.Gui;
import View.TUI.TUI;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.rmi.Naming;
//
/**
 * class that creates a {@link ClientConnection} based on the desired connection type (Socket or RMI).
 */
//
public class ConnectionFactory implements Serializable {

    /**
     * Default constructor.
     */
    public ConnectionFactory()
    {

    }

    /**
     * Creates a client-server connection using either sockets or RMI.
     *
     * @param connectionType 0 for Socket, 1 for RMI
     * @param username       the nickname of the client
     * @param address        IP address or hostname of the server
     * @param port           port number to connect to
     * @param view           the client view (TUI or GUI)
     * @param roomName       the name of the room to join
     * @return a {@link ClientConnection} instance (either socket or RMI)
     * @throws Exception if the connection fails
     */
    public ClientConnection createConnection (int connectionType, String username, String address, int port, View.View view, String roomName) throws Exception {

        GameClientHandlerImpl handler = new GameClientHandlerImpl( view);

        if (connectionType == 0) {

            // SOCKET CONNECTION
            SocketClient socketClient = new SocketClient(address, port, handler, username, roomName);
            return socketClient;

        }
        else
        {

            System.setProperty("java.rmi.server.hostname", getLocalIPAddress());

            // RMI CONNECTION
            GameServerInterface server = (GameServerInterface) Naming.lookup("//" + address + ":" + port + "/GameServer");
            GameClientImpl clientStub = new GameClientImpl(handler, username, view, roomName);
            RmiClientConnection connection = new RmiClientConnection(clientStub, username, server, roomName);
            connection.setMyServer(server);
            return connection;
        }
    }

    /**
     * Returns the IP address of using router.
     *
     * @return the IP address as a string
     */
    public static String getLocalIPAddress() {
        try {
            return java.net.InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            e.printStackTrace();
            return "127.0.0.1"; // fallback sicuro
        }
    }

}
