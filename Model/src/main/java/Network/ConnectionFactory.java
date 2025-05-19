package Network;

import Network.Rmi.*;
import Network.Socket.SocketClient;
import View.TUI.TUI;

import java.io.Serializable;

import java.rmi.Naming;

/**
 * Factory per creare la connessione Socket o RMI, restituendo un ClientConnection.
 */

public class ConnectionFactory implements Serializable {


    public static ClientConnection createConnection (int connectionType, String username, String address, int port, View.View view) throws Exception {
        // handler comune per entrambe le connessioni
        GameClientHandlerImpl handler = new GameClientHandlerImpl((TUI)view);

        if (connectionType == 0) {

            //  SOCKET CONNECTION
            SocketClient socketClient = new SocketClient(address, port, handler, username);
            return socketClient;  // socketClient implementa ClientConnection

        }
        else
        {

            //  RMI CONNECTION
            GameServerInterface server = (GameServerInterface) Naming.lookup("//" + address + ":" + port + "/GameServer");
            if (!(view instanceof TUI)) {
                throw new IllegalArgumentException("View must be of type TUI for RMI connection");
            }
            TUI myTUI = (TUI) view;
            GameClientImpl clientStub = new GameClientImpl(handler, username, myTUI);
            RmiClientConnection connection = new RmiClientConnection(server);

            // Registra il client sul server
            server.registerClient(username, clientStub);

            return connection;

        }
    }
}
