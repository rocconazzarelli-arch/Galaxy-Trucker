package Network;

import Network.rmi.RmiClientConnection;
import Network.socket.SocketClient;
import Network.rmi.GameServerInterface;
import Network.rmi.GameClientInterface;
import Network.rmi.GameClientImpl;

public class ConnectionFactory {

    public static ClientConnection createConnection(int connectionType, String username, String address, int port, View.View view) throws Exception {
        if (connectionType == 0) {
            SocketClient socketClient = new SocketClient(address, port, username, view);
            socketClient.start();
            return (ClientConnection) socketClient;
        } else {

            GameServerInterface server = (GameServerInterface) java.rmi.Naming.lookup("//" + address + ":" + port + "/GalaxyTruckerServer");
            GameClientInterface clientStub = new GameClientImpl(view);
            java.rmi.Naming.rebind("//" + address + ":" + port + "/Client_" + username, clientStub);
            return new RmiClientConnection(server, clientStub);

        }
    }
}