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
        GameClientHandlerImpl handler = new GameClientHandlerImpl((TUI) view);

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
}
